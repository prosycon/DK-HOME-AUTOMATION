DK Home Automation - Android Studio project
Open in Android Studio > Sync > Build > Build App Bundle(s) / APK(s) > Build APK(s)
APK appears in: app/build/outputs/apk/debug/app-debug.apk

3x ESP8266, 2 relays each, same WiFi.
App sends: GET http://<ESP-IP>/relay?id=ESP1&relay=0&state=1
Green ON, Gray OFF. Voice: Relay 1 on / Bagha on / Bagha off.
Edit IPs in app or in MainActivity.kt defaults 192.168.1.101/.102/.103
Flash esp8266/ESP8266_Relay.ino on each board, change DEVICE_ID to ESP1/ESP2/ESP3.
