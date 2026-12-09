# Roaming Wi-Fi pour Android

Application qui lit le Wi-Fi du telephone (borne, canal, signal en dBm, debits) chaque seconde
et l'affiche : courbe du signal, changements de borne, coupures, allers-retours.

## Compiler

Prerequis : Node 22 ou plus, Android Studio recent (JDK 21 inclus).

    npm install
    npx cap sync android

Puis ouvrir le dossier `android/` dans Android Studio et lancer sur le telephone
(debogage USB active), ou menu Build > Build APK(s).

## Utiliser

1. Au premier lancement, accepter la localisation precise. Android l'exige pour reveler
   la borne (BSSID) et le SSID.
2. La localisation du telephone doit etre activee (interrupteur dans les reglages rapides).
3. Marcher avec le telephone entre deux bornes. Chaque changement de BSSID apparait dans le journal.
4. "Copier le CSV" met la session dans le presse-papiers. "Pause" et "Effacer" controlent la mesure.

## Limites

- Android seulement. iOS ne donne pas le niveau de signal aux applications.
- Un meme point d'acces a un BSSID par SSID et par radio : nommez chaque BSSID dans la page.
- Si Android ne fournit pas le debit Rx/Tx, la page affiche le debit de liaison.
- La mesure s'arrete quand l'ecran s'eteint ou que l'application passe en arriere-plan.
  L'ecran reste allume tant que l'application est ouverte.

## Fichiers modifies par rapport a un projet Capacitor vide

- `www/index.html` : l'interface
- `android/app/src/main/java/fr/jycoma/wifiroaming/WifiInfoPlugin.java` : lecture du Wi-Fi
- `android/app/src/main/java/fr/jycoma/wifiroaming/MainActivity.java` : enregistre le plugin
- `android/app/src/main/AndroidManifest.xml` : permissions
