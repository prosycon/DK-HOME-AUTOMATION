package com.dk.homeautomation
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.dk.homeautomation.databinding.ActivityMainBinding
import okhttp3.*
import java.io.IOException
import java.util.Locale
data class EspDevice(val id:String, val name:String, var ip:String, val relayNames:List<String>)
data class Relay(val espIndex:Int, val relayIndex:Int, val label:String)
class MainActivity: AppCompatActivity() {
 private lateinit var b: ActivityMainBinding
 private val client = OkHttpClient()
 private val prefs by lazy { getSharedPreferences("dk_home", MODE_PRIVATE) }
 private val esps = mutableListOf(
  EspDevice("ESP1","ESP 1", prefs.getString("ESP1","192.168.1.101")!!, listOf("Relay 1","Relay 2")),
  EspDevice("ESP2","ESP 2", prefs.getString("ESP2","192.168.1.102")!!, listOf("Relay 3","Relay 4")),
  EspDevice("ESP3","ESP 3", prefs.getString("ESP3","192.168.1.103")!!, listOf("Relay 5","Relay 6"))
 )
 private val relays = listOf(Relay(0,0,"Light 1"), Relay(0,1,"Fan 1"), Relay(1,0,"Light 2"), Relay(1,1,"Fan 2"), Relay(2,0,"Light 3"), Relay(2,1,"Fan 3"))
 private val states = BooleanArray(6){false}
 private var recognizer: SpeechRecognizer? = null
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState); b = ActivityMainBinding.inflate(layoutInflater); setContentView(b.root)
  b.tvEsp1.text = "${esps[0].id} - ${esps[0].ip}"; b.tvEsp2.text = "${esps[1].id} - ${esps[1].ip}"; b.tvEsp3.text = "${esps[2].id} - ${esps[2].ip}"
  val buttons = listOf(b.btn1,b.btn2,b.btn3,b.btn4,b.btn5,b.btn6)
  val labels = listOf(b.lbl1,b.lbl2,b.lbl3,b.lbl4,b.lbl5,b.lbl6)
  relays.forEachIndexed { i, r -> labels[i].text = "${esps[r.espIndex].id} - ${r.label}"; buttons[i].setOnClickListener { toggle(i, !states[i]) }; paint(i) }
  b.btnAllOn.setOnClickListener { (0..5).forEach{ toggle(it,true) } }
  b.btnAllOff.setOnClickListener { (0..5).forEach{ toggle(it,false) } }
  b.btnSaveIp.setOnClickListener {
   esps[0].ip=b.etIp1.text.toString().trim(); esps[1].ip=b.etIp2.text.toString().trim(); esps[2].ip=b.etIp3.text.toString().trim()
   prefs.edit().putString("ESP1",esps[0].ip).putString("ESP2",esps[1].ip).putString("ESP3",esps[2].ip).apply()
   b.tvEsp1.text="${esps[0].id} - ${esps[0].ip}"; b.tvEsp2.text="${esps[1].id} - ${esps[1].ip}"; b.tvEsp3.text="${esps[2].id} - ${esps[2].ip}"
   Toast.makeText(this,"Saved ESP IPs",Toast.LENGTH_SHORT).show()
  }
  b.btnVoice.setOnClickListener { startVoice() }
  b.btnBaghaOn.setOnClickListener { voiceCommand("bagha on") }
  b.btnBaghaOff.setOnClickListener { voiceCommand("bagha off") }
 }
 private fun paint(i:Int){
  val buttons=listOf(b.btn1,b.btn2,b.btn3,b.btn4,b.btn5,b.btn6)
  buttons[i].text = if(states[i]) "ON" else "OFF"
  buttons[i].setBackgroundColor(if(states[i]) 0xFF2ECC71.toInt() else 0xFF9E9E9E.toInt())
 }
 private fun toggle(i:Int, on:Boolean){
  states[i]=on; paint(i)
  val r=relays[i]; val esp=esps[r.espIndex]
  val url="http://${esp.ip}/relay?id=${esp.id}&relay=${r.relayIndex}&state=${if(on) 1 else 0}"
  val req=Request.Builder().url(url).build()
  client.newCall(req).enqueue(object:Callback{
   override fun onFailure(call:Call,e:IOException){ runOnUiThread{ Toast.makeText(this@MainActivity,"${esp.id} unreachable",Toast.LENGTH_SHORT).show() } }
   override fun onResponse(call:Call,resp:Response){ resp.close() }
  })
 }
 private fun startVoice(){
  if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){ ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),100); return }
  if(!SpeechRecognizer.isRecognitionAvailable(this)){ Toast.makeText(this,"Voice not available",Toast.LENGTH_SHORT).show(); return }
  recognizer=SpeechRecognizer.createSpeechRecognizer(this)
  val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{ putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault()) }
  recognizer?.setRecognitionListener(object:RecognitionListener{
   override fun onResults(r:Bundle?){ val list=r?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); if(!list.isNullOrEmpty()) voiceCommand(list[0]) }
   override fun onError(e:Int){ Toast.makeText(this@MainActivity,"Could not hear, try again",Toast.LENGTH_SHORT).show() }
   override fun onReadyForSpeech(p:Bundle?){}; override fun onBeginningOfSpeech(){}; override fun onRmsChanged(p:Float){}; override fun onBufferReceived(p:ByteArray?){}; override fun onEndOfSpeech(){}; override fun onPartialResults(p:Bundle?){}; override fun onEvent(a:Int,p:Bundle?){}
  })
  recognizer?.startListening(intent); Toast.makeText(this,"Listening...",Toast.LENGTH_SHORT).show()
 }
 private fun voiceCommand(raw:String){
  val s=raw.lowercase(Locale.getDefault()); b.tvHeard.text="Heard: \"$raw\""
  when{
   s.contains("bagha on") || s.contains("all on") -> { (0..5).forEach{toggle(it,true)}; return }
   s.contains("bagha off") || s.contains("all off") -> { (0..5).forEach{toggle(it,false)}; return }
  }
  val num = Regex("(relay|light|fan|bulb)[^0-9]*([1-6])").find(s)?.groupValues?.get(2)?.toIntOrNull()
  val on = when{ s.contains(" on") -> true; s.contains(" off") -> false; else -> null }
  if(num!=null && on!=null){ toggle(num-1,on); Toast.makeText(this,"Relay $num ${if(on)"ON" else "OFF"}",Toast.LENGTH_SHORT).show() } else Toast.makeText(this,"Say: Relay 1 on / Bagha off",Toast.LENGTH_LONG).show()
 }
 override fun onDestroy(){ recognizer?.destroy(); super.onDestroy() }
}
