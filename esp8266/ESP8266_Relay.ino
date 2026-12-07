// Flash SAME code on all 3 ESP8266, change DEVICE_ID + WiFi per board.
// ESP1: DEVICE_ID="ESP1", ESP2: "ESP2", ESP3: "ESP3"
#include <ESP8266WiFi.h>
#include <ESP8266WebServer.h>
const char* ssid="YOUR_WIFI"; const char* pass="YOUR_PASSWORD";
const String DEVICE_ID="ESP1";
const int relayPins[2]={D1,D2}; bool state[2]={false,false};
ESP8266WebServer server(80);
void setup(){ Serial.begin(115200); WiFi.begin(ssid,pass); while(WiFi.status()!=WL_CONNECTED) delay(500);
 for(int i=0;i<2;i++){ pinMode(relayPins[i],OUTPUT); digitalWrite(relayPins[i],HIGH); }
 server.on("/relay",[](){
   String id=server.arg("id"); if(id!=DEVICE_ID){ server.send(403,"text/plain","Wrong ID"); return; }
   int r=server.arg("relay").toInt(); int s=server.arg("state").toInt();
   if(r<0||r>1){ server.send(400,"text/plain","Bad relay"); return; }
   state[r]=(s==1); digitalWrite(relayPins[r], state[r]?LOW:HIGH);
   server.send(200,"text/plain", DEVICE_ID+" relay "+String(r)+"=" + String(state[r]));
 });
 server.on("/status",[]{ server.send(200,"application/json","{\"id\":\""+DEVICE_ID+"\",\"relay0\":"+String(state[0])+",\"relay1\":"+String(state[1])+"}"); });
 server.begin(); Serial.println(WiFi.localIP()); }
void loop(){ server.handleClient(); }
