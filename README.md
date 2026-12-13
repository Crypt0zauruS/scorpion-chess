# Scorpion Chess

Un jeu d'échecs pour Android, avec un scorpion qui commente en se moquant.

Étudiants : Maxence ANO (DA 2409107), Magalie ABADA (DA 2419794)

Cours : 420-P56, Cégep Gérald-Godin, automne 2026

## Lancer le projet

- Ouvrir le projet dans Android Studio et attendre la synchronisation (il faut Internet : chesslib vient de JitPack).
- Lancer sur un émulateur API 34, tenu debout pour les tests d'interface.
- Pour prendre une vraie photo, régler la caméra arrière de l'émulateur sur la webcam (Webcam0).
- L'onglet Problème charge le problème du jour de Lichess. Si Lichess ne répond pas, il prend un problème de secours rangé dans l'appli (un fichier JSON).

## Diagrammes

- [Contexte](docs/diagrammes/1-contexte.png)
- [Cas d'utilisation](docs/diagrammes/2-cas-utilisation.png)
- [Classes](docs/diagrammes/3-classes.png)
- [États d'une partie](docs/diagrammes/4-etats-partie.png)
- [Séquence d'un coup](docs/diagrammes/5-sequence-coup.png)

## Crédits

Les pièces du plateau viennent du jeu « cburnett » de Colin M.L. Burnett (Wikimedia Commons, licence BSD).
Les règles des échecs sont vérifiées par la bibliothèque chesslib.
Le problème du jour vient de Lichess (lichess.org).
