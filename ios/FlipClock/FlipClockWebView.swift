import SwiftUI
import UIKit
import UserNotifications
import WebKit

private final class BundleURLSchemeHandler: NSObject, WKURLSchemeHandler {
    private let bundleRoot: URL?

    override init() {
        self.bundleRoot = Bundle.main.url(forResource: "WebBundle", withExtension: nil)
        super.init()
    }

    func webView(_ webView: WKWebView, start urlSchemeTask: WKURLSchemeTask) {
        guard let root = bundleRoot, let url = urlSchemeTask.request.url else {
            urlSchemeTask.didFailWithError(NSError(domain: "FlipClockBundle", code: 404))
            return
        }

        var relPath = url.path
        while relPath.hasPrefix("/") {
            relPath.removeFirst()
        }
        if relPath.isEmpty {
            relPath = "index.html"
        }

        let targetURL = root.appendingPathComponent(relPath).standardizedFileURL
        let standardizedRoot = root.standardizedFileURL.path
        guard targetURL.path.hasPrefix(standardizedRoot),
              let data = try? Data(contentsOf: targetURL)
        else {
            // Fallback to index.html for root/SPA requests
            let fallbackURL = root.appendingPathComponent("index.html")
            if let fallbackData = try? Data(contentsOf: fallbackURL) {
                respond(task: urlSchemeTask, url: url, data: fallbackData, ext: "html")
            } else {
                urlSchemeTask.didFailWithError(NSError(domain: "FlipClockBundle", code: 404))
            }
            return
        }

        respond(task: urlSchemeTask, url: url, data: data, ext: targetURL.pathExtension.lowercased())
    }

    func webView(_ webView: WKWebView, stop urlSchemeTask: WKURLSchemeTask) {}

    private func respond(task: WKURLSchemeTask, url: URL, data: Data, ext: String) {
        let mime = mimeType(for: ext)
        let response = HTTPURLResponse(
            url: url,
            statusCode: 200,
            httpVersion: "HTTP/1.1",
            headerFields: [
                "Content-Type": mime,
                "Content-Length": "\(data.count)",
                "Access-Control-Allow-Origin": "*",
            ]
        )!
        task.didReceive(response)
        task.didReceive(data)
        task.didFinish()
    }

    private func mimeType(for ext: String) -> String {
        switch ext {
        case "html": return "text/html; charset=utf-8"
        case "js", "mjs": return "application/javascript; charset=utf-8"
        case "css": return "text/css; charset=utf-8"
        case "svg": return "image/svg+xml"
        case "png": return "image/png"
        case "jpg", "jpeg": return "image/jpeg"
        case "json", "webmanifest": return "application/json; charset=utf-8"
        case "woff2": return "font/woff2"
        case "woff": return "font/woff"
        case "ttf": return "font/ttf"
        default: return "application/octet-stream"
        }
    }
}

struct FlipClockContainerView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> FlipClockWebViewController {
        FlipClockWebViewController()
    }

    func updateUIViewController(_ uiViewController: FlipClockWebViewController, context: Context) {}
}

final class FlipClockWebViewController: UIViewController, WKScriptMessageHandler, WKNavigationDelegate, WKUIDelegate {
    private var webView: WKWebView!
    private let schemeHandler = BundleURLSchemeHandler()

    override var prefersStatusBarHidden: Bool { true }
    override var prefersHomeIndicatorAutoHidden: Bool { true }

    override func loadView() {
        let contentController = WKUserContentController()
        contentController.add(self, name: "iosBridge")

        let config = WKWebViewConfiguration()
        config.userContentController = contentController
        config.allowsInlineMediaPlayback = true
        config.mediaTypesRequiringUserActionForPlayback = []
        config.setURLSchemeHandler(schemeHandler, forURLScheme: "app")

        let wv = WKWebView(frame: .zero, configuration: config)
        wv.isOpaque = false
        wv.backgroundColor = .black
        wv.scrollView.backgroundColor = .black
        wv.scrollView.contentInsetAdjustmentBehavior = .never
        wv.scrollView.bounces = false
        wv.scrollView.showsVerticalScrollIndicator = false
        wv.scrollView.showsHorizontalScrollIndicator = false
        wv.navigationDelegate = self
        wv.uiDelegate = self
        self.webView = wv
        self.view = wv
        self.view.backgroundColor = .black
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        UIApplication.shared.isIdleTimerDisabled = true
        if let startURL = URL(string: "app://localhost/index.html") {
            webView.load(URLRequest(url: startURL))
        }
    }

    func webView(
        _ webView: WKWebView,
        decidePolicyFor navigationAction: WKNavigationAction,
        decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
    ) {
        if let url = navigationAction.request.url,
           let scheme = url.scheme?.lowercased(),
           scheme == "http" || scheme == "https",
           navigationAction.navigationType == .linkActivated
        {
            UIApplication.shared.open(url)
            decisionHandler(.cancel)
            return
        }
        decisionHandler(.allow)
    }

    func webView(
        _ webView: WKWebView,
        createWebViewWith configuration: WKWebViewConfiguration,
        for navigationAction: WKNavigationAction,
        windowFeatures: WKWindowFeatures
    ) -> WKWebView? {
        if let url = navigationAction.request.url {
            UIApplication.shared.open(url)
        }
        return nil
    }

    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard let body = message.body as? [String: Any],
              let action = body["action"] as? String
        else { return }

        switch action {
        case "keepScreenOn":
            let enabled = body["enabled"] as? Bool ?? true
            DispatchQueue.main.async {
                UIApplication.shared.isIdleTimerDisabled = enabled
            }

        case "orientation":
            let mode = body["mode"] as? String ?? "auto"
            applyOrientation(mode: mode)

        case "syncReminders":
            if let items = body["reminders"] as? [[String: Any]] {
                scheduleLocalNotifications(items: items)
            }

        default:
            break
        }
    }

    private func applyOrientation(mode: String) {
        let mask: UIInterfaceOrientationMask
        switch mode {
        case "portrait":
            mask = .portrait
        case "landscape":
            mask = .landscape
        default:
            mask = .allButUpsideDown
        }
        AppDelegate.orientationLock = mask

        DispatchQueue.main.async {
            if #available(iOS 16.0, *) {
                self.setNeedsUpdateOfSupportedInterfaceOrientations()
                if let scene = self.view.window?.windowScene {
                    let prefs = UIWindowScene.GeometryPreferences.iOS(interfaceOrientations: mask)
                    scene.requestGeometryUpdate(prefs) { _ in }
                }
            } else {
                UIViewController.attemptRotationToDeviceOrientation()
            }
        }
    }

    private func scheduleLocalNotifications(items: [[String: Any]]) {
        let center = UNUserNotificationCenter.current()
        let activeItems = items.filter {
            ($0["enabled"] as? Bool ?? false) && (($0["triggerAtMs"] as? Double ?? 0) > Date().timeIntervalSince1970 * 1000)
        }

        if !activeItems.isEmpty {
            center.requestAuthorization(options: [.alert, .sound, .badge]) { _, _ in }
        }

        center.getPendingNotificationRequests { requests in
            let existingIds = requests
                .map(\.identifier)
                .filter { $0.hasPrefix("flipclock-reminder-") }
            center.removePendingNotificationRequests(withIdentifiers: existingIds)

            for item in activeItems {
                guard let id = item["id"] as? String,
                      let triggerMs = item["triggerAtMs"] as? Double
                else { continue }

                let title = (item["title"] as? String)?.trimmingCharacters(in: .whitespacesAndNewlines)
                let content = UNMutableNotificationContent()
                content.title = "Flip Clock Reminder"
                content.body = (title?.isEmpty == false) ? title! : "Scheduled reminder"
                content.sound = .default

                let fireDate = Date(timeIntervalSince1970: triggerMs / 1000.0)
                let comps = Calendar.current.dateComponents([.year, .month, .day, .hour, .minute, .second], from: fireDate)
                let trigger = UNCalendarNotificationTrigger(dateMatching: comps, repeats: false)
                let req = UNNotificationRequest(
                    identifier: "flipclock-reminder-\(id)",
                    content: content,
                    trigger: trigger
                )
                center.add(req, withCompletionHandler: nil)
            }
        }
    }
}
