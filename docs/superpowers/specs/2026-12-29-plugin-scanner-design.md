# Plugin Scanner : conception

- **But :** voir en jeu les plugins visibles du serveur rejoint. Mod Fabric client, Minecraft 26.2.
- **Commande :** `/plugins-scan` affiche le logiciel du serveur, les plugins « sûr » ou « probable » avec leur indice, et un bouton de copie.
- **Sûr :** une commande `plugin:commande` nomme le plugin. **Probable :** déduit d'une commande connue.
- **Non-buts :** aucun paquet envoyé au serveur, aucun contournement des plugins cachés.
- **Exclusions :** espaces de noms du serveur (minecraft, bukkit, paper...), commandes des mods du joueur.

## Approches
1. Lire l'arbre de commandes déjà reçu (retenue) : passive, mais liste parfois incomplète.
2. Interroger la complétion de `/version` ou `/plugins` : plus complète, mais envoie des requêtes au serveur. Écartée.
