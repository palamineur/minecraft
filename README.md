# Noctalis (NeoForge, Minecraft 1.21.1)

Code source du mod. Il n'a PAS encore ete compile : fais-le sur ton ordinateur.

## Compiler
1. Installe Java 21.
2. Dans ce dossier : `./gradlew build` (Windows : `gradlew.bat build`).
3. Le mod est dans `build/libs/noctalis-1.0.0.jar`.
4. Pour tester : `./gradlew runClient`.
Si Gradle dit que NeoForge 21.1.172 n'existe pas, mets une version 21.1.x recente dans `build.gradle`.

## Compiler sans rien installer (GitHub)
1. Cree un depot GitHub et envoie-y tout le contenu de ce dossier (y compris `.github`).
2. Va dans l'onglet Actions, ouvre le dernier "Build Noctalis" : le fichier `noctalis-jar` contient le .jar.
3. Pour un lien de telechargement public : cree un tag `v1.0.0`, le .jar apparait dans Releases.
Si la compilation echoue, le journal indique la ligne en cause.

## Installer
Installe NeoForge 1.21.1, puis copie le .jar dans le dossier `mods`.

## Contenu de cette version
- 4 minerais (Noctium, Lumine, Cendrite, Givrite) et leurs objets
- Epee et pioche de Noctium
- Dimension Noctalis avec 4 biomes (foret, desert de cendres, plaines d'aurore, marais de cristal)
- Eclat de Lune : clic droit pour aller dans Noctalis et revenir (recette : 2 eclats d'amethyste, 1 perle de l'Ender, 1 diamant)
- Gardien Eclipse : boss en 3 phases (oeuf d apparition dans l onglet creatif, ou `/summon noctalis:eclipse_guardian`)
- Cristal d'Echo : accroupi + clic droit = enregistrer 20 s de blocs casses ; clic droit sur un bloc = poser un double qui rejoue

## Pas encore fait (annonce sur le site mais absent du code)
Armures, ensemble Cendrite, Pioche Veine, Hache Racine, Pelle Dune, Lame de Lune, portail en obsidienne,
sentinelles du boss, Echo qui rejoue aussi les deplacements, les attaques et les plantations.
La surface des biomes utilise les regles de l'Overworld (pas de couleurs de sol propres a chaque biome).
