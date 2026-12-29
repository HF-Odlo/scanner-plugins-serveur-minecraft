# Plugin Scanner : plan

Spec : `docs/superpowers/specs/2026-12-29-plugin-scanner-design.md`

- [x] `PluginDetector.detect(Collection<String>) -> List<DetectedPlugin>` : logique pure, testée par `PluginDetectorTest`.
- [x] `ClientPacketListenerAccessor` : lit le champ `commands` du jeu.
- [x] `PluginScannerClient` : commande `/plugins-scan` et affichage.
- [ ] Compiler sur GitHub Actions, puis essayer en jeu sur un serveur Paper.
