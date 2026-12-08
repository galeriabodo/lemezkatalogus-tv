# Lemezkatalógus TV

Google TV-s alkalmazás, amely teljes képernyőn megnyitja a Lemezkatalógus oldalt.
A meghajtók listája indul, a távirányító nyilaival lehet lépkedni, az OK megnyit, a Vissza egy szinttel feljebb lép.
A katalógust továbbra is a számítógépről vagy a telefonról kell feltölteni az oldalra, a tévé mindig a legutóbbi feltöltést mutatja.

## Az APK

Minden módosítás után a GitHub magától megépíti az APK-t, és kiteszi a **Releases** részbe „Lemezkatalógus TV” néven.
Közvetlen letöltési cím (a tévén a Downloader alkalmazásba írható):

    https://github.com/<felhasználónév>/<tároló>/releases/latest/download/lemezkatalogus-tv.apk

## Első indítás a tévén

Az alkalmazás a claude.ai oldalát nyitja meg, ezért első alkalommal be kell jelentkezni a saját fiókkal.
A Google-fiókos belépés alkalmazáson belül általában nem működik, az e-mailes kóddal viszont igen.

## Megjegyzés

Az aláíró kulcs (`app/lemezkatalogus-tv.keystore`) szándékosan van a tárolóban: így minden új build a régi helyére telepíthető.
Csak ehhez az alkalmazáshoz használatos.
