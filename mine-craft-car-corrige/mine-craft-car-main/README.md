# RX-7 FC Sakura — mod Fabric pour Minecraft

Mod Java/Fabric qui ajoute un véhicule conduisible inspiré de la Mazda RX-7 FC, avec une carrosserie blanche décorée de sakura.

> **À savoir :** le modèle est réalisé avec les formes cubiques du modèle Minecraft. Il s’agit d’un véhicule stylisé, pas d’une reproduction identique ou photoréaliste de la vraie Mazda RX-7 FC. Mod indépendant, non affilié à Mazda.

## Compatibilité

- Minecraft Java **1.20.1**
- Fabric Loader **0.15.11 ou plus récent**
- Fabric API **0.92.2+1.20.1**
- Java **17**
- Fabric Loom **1.6-SNAPSHOT** (configuration actuelle du projet)

## Compilation et installation

1. Installe Java 17 et Gradle.
2. Depuis le dossier `mine-craft-car-corrige/mine-craft-car-main`, lance `gradle build`.
3. Le mod compilé doit apparaître dans `build/libs/` sous la forme `rx7-sakura-1.0.0.jar`.
4. Installe Fabric Loader pour Minecraft 1.20.1, puis copie le JAR et Fabric API dans le dossier `mods` de ton instance.

Le dépôt ne contient pas de Gradle Wrapper (`gradlew`). Il faut donc avoir Gradle installé. La compilation n’a pas été exécutée dans le cadre de cette vérification ; utilise les étapes ci-dessus pour confirmer le build dans ton environnement.

## Obtenir et conduire la voiture

La recette de la voiture donne son œuf d’apparition. Tu peux aussi prendre l’œuf **RX-7 FC Sakura** dans l’onglet Outils en mode créatif.

| Action | Commande par défaut |
| --- | --- |
| Monter dans la voiture | Clic droit |
| Accélérer | `W` |
| Freiner / reculer | `S` |
| Tourner | `A` / `D` |
| Déclencher un drift | Maintenir `Ctrl gauche` (sprint) en tournant à vitesse suffisante |
| Descendre | Touche de sprint/sneak de Minecraft (généralement `Maj gauche`) |
| Afficher la vitesse | Automatique en conduisant, en km/h |

La vitesse affichée est calculée à partir du déplacement du véhicule. Les collisions avec les blocs ralentissent la voiture.

## Équipements

Les raccourcis sont configurables dans **Options → Contrôles**, catégorie **RX-7 Sakura**.

- **V** : activer ou couper les essuie-glaces animés.
- **H** : klaxon.
- **K** : ouvrir ou fermer le capot à pied, près de la voiture. Le capot ouvert révèle un compartiment moteur stylisé avec un ventilateur animé lorsque le véhicule est occupé ou roule.
- **Maj + clic droit** sur la voiture : allumer ou éteindre les phares.

Les états des phares, essuie-glaces et capot sont suivis par l’entité et enregistrés dans le monde. Minecraft vanilla n’éclaire pas les blocs voisins avec les phares : leur effet est visuel.

## Sons et attribution

Le son moteur OGG est déclaré dans `src/main/resources/assets/rx7sakura/sounds.json` et stocké dans `assets/rx7sakura/sounds/engine/`. Il est joué à proximité de la voiture et varie selon sa vitesse. Les sons du klaxon et des essuie-glaces utilisent actuellement des événements sonores intégrés de Minecraft ; aucun fichier audio tiers pour ces deux fonctions n’est inclus dans le projet.

Consulte [`ASSET_ATTRIBUTION.md`](ASSET_ATTRIBUTION.md) pour les crédits et les informations de licence des ressources sonores. Vérifie les conditions de licence de l’asset avant toute redistribution du mod.

## Structure utile

- `src/main/java/dev/c4chr79/rx7sakura/` : enregistrement du mod, entité, conduite et rendu client.
- `src/main/resources/assets/rx7sakura/` : traductions, modèle d’œuf et sons.
- `src/main/resources/data/rx7sakura/recipes/rx7.json` : recette de l’œuf d’apparition.
- `build.gradle`, `gradle.properties` : configuration Gradle, versions et génération de texture.

## État de vérification

Le contenu du dossier a été inspecté : la structure Fabric, les ressources de langue, la recette, le son OGG et son entrée dans `sounds.json` sont présents. Cependant, aucun résultat de build CI n’est disponible dans le dépôt et le build n’a pas été lancé ici. La compilation et le test en jeu restent à confirmer localement, en particulier le comportement de l’œuf d’apparition qui est construit à partir d’une entité véhicule personnalisée plutôt que d’un `MobEntity`.
