# Plugin Scanner (Fabric, Minecraft 26.2)

Tape `/plugins-scan` sur un serveur pour voir ses plugins visibles.

## Fabriquer le .jar avec GitHub
1. Crée un dépôt vide sur github.com.
2. Décompresse le projet et envoie tout son contenu dans le dépôt, y compris le dossier `.github`.
3. Ouvre l'onglet **Actions**, attends la coche verte, ouvre le build et télécharge **Artifacts**.
4. Dans ce zip, prends `plugin-scanner-1.0.0.jar` (pas le fichier `-sources`).

## Ou sur ton PC
Installe Java 25, puis lance `gradlew.bat build` (Windows) ou `sh gradlew build` (Mac, Linux). Le `.jar` est dans `build/libs`.

## Installer
Mets le `.jar` et Fabric API pour 26.2 dans `.minecraft/mods`, puis lance le profil Fabric 26.2.

## Limites
- Les plugins sans commande visible, ou cachés par l'admin, n'apparaissent pas.
- « Probable » est une déduction : un autre plugin peut utiliser la même commande.
