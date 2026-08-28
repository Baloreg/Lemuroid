ICONA CIGNOROID — pacchetto per Android Studio
================================================
Basata esattamente sull'SVG fornito (cigno + controller in un unico
segno), non ridisegnata: i path vettoriali sono estratti 1:1 dal file
caricato (ho tolto solo la cornice quadrata arrotondata e l'ombra che
erano parte del mockup di anteprima, non dell'icona vera e propria).

CONTENUTO
- res/mipmap-anydpi-v26/ic_launcher.xml + ic_launcher_round.xml
    Icona adattiva (Android 8+): sfondo tinta unita (#83C5BE, lo stesso
    verde-acqua dell'SVG originale) + primo piano vettoriale
    + variante "monochrome" per le icone a tema di Android 13+.
- res/drawable/ic_launcher_foreground.xml
    Il disegno del cigno/controller come Vector Drawable (path identici
    all'SVG originale), scalabile senza perdita di qualità.
- res/values/ic_launcher_colors.xml
    Colore di sfondo usato dall'icona adattiva.
- res/mipmap-mdpi|hdpi|xhdpi|xxhdpi|xxxhdpi/ic_launcher.png e ic_launcher_round.png
    Fallback PNG "flat" per Android < 8 (48/72/96/144/192 px).
- res/playstore-icon-512.png
    Icona 512×512 da caricare nel Play Console (Store listing).

COME INSTALLARLA
1. Copia l'intera cartella "res" dentro app/src/main/, sovrascrivendo i
   file ic_launcher esistenti quando richiesto.
2. Verifica che AndroidManifest.xml punti già a
   android:icon="@mipmap/ic_launcher"
   android:roundIcon="@mipmap/ic_launcher_round"
3. Rebuild del progetto.
4. Per il Play Store, carica manualmente res/playstore-icon-512.png.
