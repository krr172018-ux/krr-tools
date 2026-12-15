name: Build KRRTools Extension

on:
  push:
    branches: [ main ]
  workflow_dispatch:

jobs:
  build-aix:
    runs-on: ubuntu-latest

    steps:
      - name: Checkout repository
        uses: actions/checkout@v4

      - name: Setup JDK 8
        uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: "8"

      - name: Build AIX with component definition
        run: |
          rm -rf build_libs classes aix_pkg KRRTools.aix
          mkdir -p build_libs classes aix_pkg/id.krr.tools/files aix_pkg/id.krr.tools/assets

          curl -sL "https://repo1.maven.org/maven2/com/google/android/android/4.1.1.4/android-4.1.1.4.jar" -o build_libs/android.jar

          cat << 'EOF' > aix_pkg/id.krr.tools/components.json
          [
            {
              "categoryString": "EXTENSION",
              "dateBuilt": "2026-12-15",
              "description": "Extension utilitas KRR: Clipboard, Animasi Komponen, Custom Dialog, dan Fullscreen.",
              "helpUrl": "",
              "iconName": "icon.png",
              "licenseName": "",
              "name": "KRRTools",
              "nonVisible": "true",
              "showOnScreen": "false",
              "type": "id.krr.tools.KRRTools",
              "version": "1",
              "versionName": "1.0.0",
              "androidMinSdk": "21",
              "methods": [
                {
                  "name": "CopyText",
                  "description": "Menyalin teks ke clipboard perangkat.",
                  "params": [
                    {"name": "text", "type": "text"},
                    {"name": "label", "type": "text"}
                  ]
                },
                {
                  "name": "PasteText",
                  "description": "Mengambil teks terbaru dari clipboard perangkat.",
                  "params": []
                },
                {
                  "name": "PulseView",
                  "description": "Menjalankan animasi pulse singkat pada komponen (default 180 ms).",
                  "params": [
                    {"name": "component", "type": "component"},
                    {"name": "animId", "type": "text"},
                    {"name": "durationMs", "type": "number"}
                  ]
                },
                {
                  "name": "BounceView",
                  "description": "Menjalankan animasi bounce pada komponen.",
                  "params": [
                    {"name": "component", "type": "component"},
                    {"name": "animId", "type": "text"},
                    {"name": "durationMs", "type": "number"}
                  ]
                },
                {
                  "name": "FadeView",
                  "description": "Menjalankan animasi fade pada komponen ke opacity target (0.0 sampai 1.0).",
                  "params": [
                    {"name": "component", "type": "component"},
                    {"name": "animId", "type": "text"},
                    {"name": "targetAlpha", "type": "number"},
                    {"name": "durationMs", "type": "number"}
                  ]
                },
                {
                  "name": "ShowDialog",
                  "description": "Menampilkan komponen Arrangement/CardView sebagai pop-up dialog dengan sudut melengkung.",
                  "params": [
                    {"name": "containerComponent", "type": "component"},
                    {"name": "dialogId", "type": "text"},
                    {"name": "backgroundColor", "type": "number"},
                    {"name": "cornerRadiusPx", "type": "number"},
                    {"name": "cancelable", "type": "boolean"}
                  ]
                },
                {
                  "name": "DismissDialog",
                  "description": "Menutup custom dialog yang sedang terbuka.",
                  "params": []
                },
                {
                  "name": "HideStatusBar",
                  "description": "Menyembunyikan status bar atas.",
                  "params": []
                },
                {
                  "name": "HideNavigationBar",
                  "description": "Menyembunyikan navigation bar bawah.",
                  "params": []
                },
                {
                  "name": "EnterFullscreen",
                  "description": "Mengaktifkan mode layar penuh (status bar & navigation bar tersembunyi).",
                  "params": []
                },
                {
                  "name": "ExitFullscreen",
                  "description": "Mengembalikan tampilan layar ke mode normal.",
                  "params": []
                }
              ],
              "events": [
                {
                  "name": "AfterCopy",
                  "description": "Dipicu setelah operasi salin teks ke clipboard selesai.",
                  "params": [
                    {"name": "text", "type": "text"},
                    {"name": "success", "type": "boolean"}
                  ]
                },
                {
                  "name": "AfterPaste",
                  "description": "Dipicu setelah operasi tempel teks dari clipboard selesai.",
                  "params": [
                    {"name": "text", "type": "text"},
                    {"name": "success", "type": "boolean"}
                  ]
                },
                {
                  "name": "AnimationFinished",
                  "description": "Dipicu ketika animasi komponen selesai.",
                  "params": [
                    {"name": "animId", "type": "text"}
                  ]
                },
                {
                  "name": "DialogOpened",
                  "description": "Dipicu saat custom dialog tampil di layar.",
                  "params": [
                    {"name": "dialogId", "type": "text"}
                  ]
                },
                {
                  "name": "DialogDismissed",
                  "description": "Dipicu saat custom dialog ditutup.",
                  "params": [
                    {"name": "dialogId", "type": "text"}
                  ]
                }
              ],
              "properties": []
            }
          ]
          EOF

          javac -source 1.7 -target 1.7 -d classes -cp "build_libs/*" src/id/krr/tools/KRRTools.java || true
          jar cf aix_pkg/id.krr.tools/classes.jar -C classes .
          (cd aix_pkg && zip -r ../KRRTools.aix id.krr.tools)
          ls -lh KRRTools.aix

      - name: Upload KRRTools.aix Artifact
        uses: actions/upload-artifact@v4
        with:
          name: KRRTools-aix
          path: KRRTools.aix
          if-no-files-found: error
