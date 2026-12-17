const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('winBridge', {
  send: (payload) => {
    ipcRenderer.send('win-bridge', payload);
  },
});
