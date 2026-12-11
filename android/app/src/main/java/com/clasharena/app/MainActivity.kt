package com.clasharena.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private val navy=Color(0xFF07111F)
private val panel=Color(0xFF102238)
private val cyan=Color(0xFF16B8D4)
private const val ownerEmail="pranjalshivomsharma3214@gmail.com"

class MainActivity:ComponentActivity(){
 override fun onCreate(savedInstanceState:Bundle?){
  super.onCreate(savedInstanceState)
  window.statusBarColor=android.graphics.Color.rgb(7,17,31)
  window.navigationBarColor=android.graphics.Color.rgb(7,17,31)
  val opts=FirebaseOptions.Builder().setApiKey("AIzaSyAQbtL69OHxGRnN-asTJAKeRvn4b8oQWOg")
   .setApplicationId("1:113901174678:web:321eb5b7ce1df6a65427b7").setProjectId("clash-arena-a2a7f")
   .setStorageBucket("clash-arena-a2a7f.firebasestorage.app").build()
  if(FirebaseApp.getApps(this).isEmpty())FirebaseApp.initializeApp(this,opts)
  setContent{ ArenaApp(FirebaseAuth.getInstance(),FirebaseFirestore.getInstance(),BuildConfig.APP_ROLE=="ADMIN") }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ArenaApp(auth:FirebaseAuth,db:FirebaseFirestore,admin:Boolean){
 var user by remember{mutableStateOf(auth.currentUser)}
 var signup by remember{mutableStateOf(false)}
 var email by remember{mutableStateOf("")};var pass by remember{mutableStateOf("")}
 var name by remember{mutableStateOf("")};var username by remember{mutableStateOf("")}
 var mobile by remember{mutableStateOf("")};var ffuid by remember{mutableStateOf("")};var ign by remember{mutableStateOf("")}
 var busy by remember{mutableStateOf(false)};var msg by remember{mutableStateOf("")}
 var page by remember{mutableStateOf("home")};var wallet by remember{mutableStateOf(0.0)}
 var events by remember{mutableStateOf<List<Map<String,Any>>>(emptyList())}
 var counts by remember{mutableStateOf(mapOf<String,Int>())};var adminData by remember{mutableStateOf<Map<String,List<Map<String,Any>>>>(emptyMap())};var playerData by remember{mutableStateOf<Map<String,Any>>(emptyMap())}
 val scope= rememberCoroutineScope()
 val allowed=user?.let{!admin||(it.email.equals(ownerEmail,true)&&it.isEmailVerified)}?:false
 DisposableEffect(auth){val l=FirebaseAuth.AuthStateListener{user=it.currentUser};auth.addAuthStateListener(l);onDispose{auth.removeAuthStateListener(l)}}
 suspend fun refresh(u:FirebaseUser){
  if(admin){val m=mutableMapOf<String,Int>();val all=mutableMapOf<String,List<Map<String,Any>>>();listOf("players","tournaments","registrations","walletRequests","joinRequests","referralClaims","matchRooms","results").forEach{k->val snap=db.collection(k).get().await();m[k]=snap.size();all[k]=snap.documents.map{it.data.orEmpty()+("id" to it.id)}};counts=m;adminData=all}
  else{val p=db.collection("players").document(u.uid).get().await();playerData=p.data.orEmpty();if(p.getString("status")=="suspended"){auth.signOut();error("Account suspended hai. Support se contact karo.")};val winning=(p.get("winningBalance") as? Number)?.toDouble()?:0.0;val bonus=(p.get("bonusBalance") as? Number)?.toDouble()?:0.0;val legacy=(p.get("walletBalance") as? Number)?.toDouble()?:0.0;val deposited=maxOf((p.get("depositedBalance") as? Number)?.toDouble()?:0.0, (legacy-winning-bonus).coerceAtLeast(0.0));wallet=deposited+winning+bonus;events=db.collection("tournaments").whereEqualTo("status","published").get().await().documents.map{it.data.orEmpty()+("id" to it.id)}.sortedBy{it["matchAt"].toString()}}
 }
 LaunchedEffect(user?.uid,admin){val u=user?:return@LaunchedEffect
  if(admin&&(!u.email.equals(ownerEmail,true)||!u.isEmailVerified)){if(u.email.equals(ownerEmail,true)&&!u.isEmailVerified){runCatching{u.sendEmailVerification().await()};msg="Owner email verify karo. Verification link bheja gaya hai."}else msg="Sirf verified owner account allowed hai.";auth.signOut()}
  else runCatching{refresh(u)}.onFailure{msg="Data load error: ${it.localizedMessage}"}}
 MaterialTheme(colorScheme=darkColorScheme(primary=cyan,secondary=Color(0xFFEF4444),background=navy,surface=panel,onBackground=Color.White,onSurface=Color.White)){
  Scaffold(containerColor=navy,topBar={TopAppBar(title={Row(verticalAlignment=Alignment.CenterVertically){Image(painterResource(com.clasharena.app.R.drawable.ic_launcher),contentDescription=null,modifier=Modifier.size(38.dp));Spacer(Modifier.width(10.dp));Column{Text("CLASH ARENA",fontWeight=FontWeight.Black,letterSpacing=2.sp);Text(if(admin)"ADMIN CONSOLE" else "PLAYER ARENA",fontSize=10.sp,color=cyan)}}},actions={if(user!=null)IconButton(onClick={scope.launch{busy=true;runCatching{refresh(user!!)}.onFailure{msg=it.localizedMessage?:"Refresh failed"};busy=false}}){Icon(Icons.Default.Refresh,"Refresh")}},colors=TopAppBarDefaults.topAppBarColors(containerColor=navy))},
  bottomBar={if(user!=null&&allowed&&!admin)NavigationBar(containerColor=panel){listOf("home" to "Play","wallet" to "Wallet","profile" to "Profile").forEach{(k,v)->NavigationBarItem(selected=page==k,onClick={page=k},icon={Icon(if(k=="wallet")Icons.Default.AccountBalanceWallet else if(k=="profile")Icons.Default.Person else Icons.Default.SportsEsports,v)},label={Text(v)})}}},
  ){pad->
   if(user==null) AuthUi(admin,signup,{signup=it;msg=""},email,{email=it},pass,{pass=it},name,{name=it},username,{username=it},mobile,{mobile=it},ffuid,{ffuid=it},ign,{ign=it},busy,msg,Modifier.padding(pad),
    onSubmit={scope.launch{busy=true;msg="";try{
     val em=email.trim().lowercase()
     if(!android.util.Patterns.EMAIL_ADDRESS.matcher(em).matches())error("Valid email address enter karo.")
     if(pass.length<6)error("Password kam se kam 6 characters ka hona chahiye.")
     if(admin&&em!=ownerEmail)error("Owner email galat hai.")
     if(signup&&admin)error("Admin signup disabled hai.")
     if(signup){if(name.isBlank()||username.isBlank()||mobile.isBlank()||ffuid.isBlank()||ign.isBlank())error("Saari profile details fill karo.")
      val u=auth.createUserWithEmailAndPassword(em,pass).await().user?:error("Account create nahi hua.")
      try{db.collection("players").document(u.uid).set(mapOf("uid" to u.uid,"email" to em,"fullName" to name.trim(),"username" to username.trim(),"mobile" to mobile.trim(),"ffUid" to ffuid.trim(),"ign" to ign.trim(),"walletBalance" to 0,"depositedBalance" to 0,"winningBalance" to 0,"bonusBalance" to 0,"referralBonusBalance" to 0,"status" to "active","createdAt" to FieldValue.serverTimestamp())).await()}
      catch(e:Exception){runCatching{u.delete().await()};auth.signOut();throw Exception("Player profile save nahi hua. Account rollback kiya. Firebase rules publish hain ya nahi check karo. ${e.localizedMessage}")}
      val verificationSent=runCatching{u.sendEmailVerification().await()}.isSuccess
      auth.signOut();signup=false;msg=if(verificationSent)"Account ban gaya. Email verify karke login karo." else "Account ban gaya, lekin verification email send nahi hua. Login karke baad mein resend try karo."}
     else{val u=auth.signInWithEmailAndPassword(em,pass).await().user?:error("Login fail")
      if(admin&&!u.isEmailVerified){runCatching{u.sendEmailVerification().await()};auth.signOut();error("Owner email verified nahi hai. Inbox/Spam check karo.")}
      if(!admin){val r=db.collection("players").document(u.uid);if(!r.get().await().exists())r.set(mapOf("uid" to u.uid,"email" to em,"fullName" to (u.displayName?:""),"username" to (u.displayName?:""),"mobile" to "","ffUid" to "","ign" to "","walletBalance" to 0,"depositedBalance" to 0,"winningBalance" to 0,"bonusBalance" to 0,"referralBonusBalance" to 0,"status" to "active","createdAt" to FieldValue.serverTimestamp())).await()}
      msg=""}
    }catch(e:Exception){msg=authError(e)}finally{busy=false}}},
    onForgot={scope.launch{if(email.isBlank()){msg="Registered email likho.";return@launch};busy=true;runCatching{auth.sendPasswordResetEmail(email.trim()).await();msg="Reset email bhej diya. Spam bhi check karo."}.onFailure{msg=authError(it)};busy=false}})
   else if(admin&&!allowed)Box(Modifier.fillMaxSize().padding(pad),contentAlignment=Alignment.Center){Text(msg.ifBlank{"Owner access verify ho raha hai…"},color=Color.White)}
   else if(admin)AdminDashboard(counts,adminData,msg,{scope.launch{busy=true;runCatching{refresh(user!!)}.onFailure{msg=it.localizedMessage?:"Error"};busy=false}},{auth.signOut();msg=""},Modifier.padding(pad),db,user!!)
   else PlayerDashboard(page,wallet,events,user!!,playerData,msg,{page=it},{auth.signOut();page="home"},Modifier.padding(pad),onJoin={t->scope.launch{busy=true;msg="";try{val id=t["id"]?.toString()?:error("Tournament ID missing.");val tr=db.collection("tournaments").document(id);val fresh=tr.get().await();if(!fresh.exists())error("Tournament not found.");val data=fresh.data.orEmpty();if(data["status"]!="published")error("Registration is closed.");val cap=(data["capacity"] as? Number)?.toInt()?:0;val joined=(data["joinedCount"] as? Number)?.toInt()?:0;if(cap<=0||joined>=cap)error("Tournament slots are full or invalid.");val fee=(data["entryFee"] as? Number)?.toDouble()?:0.0;val ff=playerData["ffUid"]?.toString().orEmpty();val ign=playerData["ign"]?.toString().orEmpty();if(ff.isBlank()||ign.isBlank())error("Complete Free Fire UID and in-game name in your profile.");val mode=data["mode"]?.toString().orEmpty();if(mode.contains("Duo",true)||mode.contains("Squad",true)||mode.contains("2v2",true)||mode.contains("4v4",true))error("Team tournament joining with teammate details is not yet supported in this native build. Use the website for team entry.");if(fee>0){val pending=db.collection("joinRequests").whereEqualTo("playerUid",user!!.uid).get().await();if(pending.documents.any{it.getString("tournamentId")==id&&it.getString("status")=="pending"})error("Your paid entry request is already pending.");db.collection("joinRequests").add(mapOf("tournamentId" to id,"tournamentName" to data["name"]?.toString().orEmpty(),"playerUid" to user!!.uid,"playerName" to (playerData["fullName"]?.toString()?.takeIf{it.isNotBlank()}?:playerData["username"]?.toString()?.takeIf{it.isNotBlank()}?:user!!.email.orEmpty()),"teamName" to "","teamUids" to emptyList<String>(),"status" to "pending","createdAt" to FieldValue.serverTimestamp())).await();msg="Paid entry request submitted. Admin approval is pending."}else{val reg=db.collection("registrations").document(user!!.uid+"_"+id);db.runTransaction{tx->val ts=tx.get(tr);val rs=tx.get(reg);if(!ts.exists())throw Exception("Tournament unavailable.");if(rs.exists())throw Exception("You already joined this tournament.");val d=ts.data?:emptyMap();val n=(d["joinedCount"] as? Number)?.toInt()?:0;val max=(d["capacity"] as? Number)?.toInt()?:0;if(d["status"]!="published"||(d["entryFee"] as? Number)?.toDouble()!=0.0)throw Exception("Tournament is no longer free or open.");if(max<=0||n>=max)throw Exception("All slots are full.");tx.set(reg,mapOf("uid" to user!!.uid,"tournamentId" to id,"tournamentName" to d["name"]?.toString().orEmpty(),"playerName" to (playerData["fullName"]?.toString()?.takeIf{it.isNotBlank()}?:playerData["username"]?.toString()?.takeIf{it.isNotBlank()}?:user!!.email.orEmpty()),"ffUid" to ff,"ign" to ign,"teamName" to "","teamUids" to emptyList<String>(),"status" to "confirmed","createdAt" to FieldValue.serverTimestamp()));tx.update(tr,"joinedCount",n+1);null}.await();msg="Tournament joined successfully!"};refresh(user!!)}catch(e:Exception){msg=e.localizedMessage?:"Could not join tournament."}finally{busy=false}}},db=db)
  }}
 }

@Composable private fun AuthUi(admin:Boolean,signup:Boolean,setSignup:(Boolean)->Unit,email:String,setEmail:(String)->Unit,pass:String,setPass:(String)->Unit,name:String,setName:(String)->Unit,username:String,setUsername:(String)->Unit,mobile:String,setMobile:(String)->Unit,ff:String,setFf:(String)->Unit,ign:String,setIgn:(String)->Unit,busy:Boolean,msg:String,modifier:Modifier,onSubmit:()->Unit,onForgot:()->Unit){
 Column(modifier.fillMaxSize().padding(22.dp),verticalArrangement=Arrangement.Center,horizontalAlignment=Alignment.CenterHorizontally){
  Image(painterResource(com.clasharena.app.R.drawable.ic_launcher),contentDescription="Clash Arena emblem",modifier=Modifier.size(112.dp),contentScale=ContentScale.Fit);Text(if(admin)"OWNER ACCESS" else "ENTER THE ARENA",fontSize=27.sp,fontWeight=FontWeight.Black,color=Color.White);Text(if(admin)"Secure administrator sign in" else "Your tournaments. Your wallet. Your glory.",color=Color.LightGray)
  if(!admin)Row{FilterChip(!signup,{setSignup(false)},{Text("Login")});Spacer(Modifier.width(8.dp));FilterChip(signup,{setSignup(true)},{Text("Create account")})}
  if(signup&&!admin){Field("Full name",name,setName);Field("Username",username,setUsername);Field("Mobile",mobile,setMobile,KeyboardType.Phone);Field("Free Fire UID",ff,setFf,KeyboardType.Number);Field("In-game name",ign,setIgn)}
  Field("Email",email,setEmail,KeyboardType.Email);OutlinedTextField(pass,setPass,Modifier.fillMaxWidth(),label={Text("Password")},singleLine=true,visualTransformation=PasswordVisualTransformation())
  if(msg.isNotBlank())Text(msg,color=Color(0xFFFFB4AB),fontSize=13.sp)
  Button(onClick=onSubmit,enabled=!busy,modifier=Modifier.fillMaxWidth().height(52.dp)){if(busy)CircularProgressIndicator(Modifier.size(20.dp))else Text(if(signup)"CREATE ACCOUNT" else "SIGN IN")}
  if(!signup)TextButton(onClick=onForgot){Text("Forgot password?")}
  if(admin)Text("Only verified owner email is allowed.",color=Color.Gray,fontSize=12.sp)
 }
}
@Composable private fun Field(label:String,v:String,on:(String)->Unit,k:KeyboardType=KeyboardType.Text){OutlinedTextField(v,on,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true,keyboardOptions=KeyboardOptions(keyboardType=k))}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AdminDashboard(counts:Map<String,Int>,data:Map<String,List<Map<String,Any>>>,msg:String,refresh:()->Unit,logout:()->Unit,modifier:Modifier,db:FirebaseFirestore,user:FirebaseUser){
 var tab by remember{mutableStateOf("overview")}
 var busy by remember{mutableStateOf(false)}
 var status by remember{mutableStateOf(msg)}
 var tourName by remember{mutableStateOf("")};var tourMode by remember{mutableStateOf("BR Solo")};var fee by remember{mutableStateOf("0")};var prize by remember{mutableStateOf("0")};var slots by remember{mutableStateOf("48")};var matchAt by remember{mutableStateOf("")};var category by remember{mutableStateOf("full")}
 var upi by remember{mutableStateOf("")};var upiName by remember{mutableStateOf("CLASH ARENA")}
 val scope= rememberCoroutineScope()
 LaunchedEffect(tab){if(tab=="settings")runCatching{val x=db.collection("settings").document("public").get().await();upi=x.getString("upiId").orEmpty();upiName=x.getString("upiName")?: "CLASH ARENA"}}
 fun reload(){refresh()}
 suspend fun reviewWallet(id:String,approve:Boolean){
  val wr=db.collection("walletRequests").document(id)
  db.runTransaction{tx->
   val ws=tx.get(wr);if(!ws.exists()||ws.getString("status")!="pending")throw Exception("Request already reviewed.")
   val x=ws.data.orEmpty();val uid=x["uid"]?.toString()?:throw Exception("Player UID missing.")
   if(!approve){tx.update(wr,mapOf("status" to "rejected","reviewedAt" to FieldValue.serverTimestamp(),"reviewedBy" to user.uid));return@runTransaction null}
   val player=db.collection("players").document(uid);val ps=tx.get(player);if(!ps.exists())throw Exception("Player not found.")
   val p=ps.data.orEmpty();val deposited=(p["depositedBalance"] as? Number)?.toDouble()?:0.0;val winning=(p["winningBalance"] as? Number)?.toDouble()?:0.0;val bonus=(p["bonusBalance"] as? Number)?.toDouble()?:0.0;val amount=(x["amount"] as? Number)?.toDouble()?:0.0
   if(amount<=0)throw Exception("Invalid amount.")
   if(x["type"]=="deposit"){
    if(x["proofDataUrl"].toString().isBlank()||x["utr"].toString().isBlank())throw Exception("Deposit proof and UTR required.")
    val ref=x["utr"].toString().uppercase().filter{it.isLetterOrDigit()};val payment=db.collection("paymentReferences").document(ref);if(tx.get(payment).exists())throw Exception("UTR already used.")
    tx.update(player,mapOf("depositedBalance" to deposited+amount,"walletBalance" to deposited+amount+winning+bonus))
    tx.set(payment,mapOf("requestId" to id,"uid" to uid,"utr" to ref,"createdAt" to FieldValue.serverTimestamp()))
    tx.set(db.collection("walletTransactions").document(),mapOf("uid" to uid,"type" to "deposit","amount" to amount,"direction" to "credit","status" to "approved","note" to "Admin verified UPI deposit","requestId" to id,"createdAt" to FieldValue.serverTimestamp()))
    tx.set(db.collection("notifications").document(),mapOf("uid" to uid,"title" to "Deposit approved","message" to "Your payment has been verified and amount credited.","createdAt" to FieldValue.serverTimestamp()))
    tx.update(wr,mapOf("status" to "approved","reviewedAt" to FieldValue.serverTimestamp(),"reviewedBy" to user.uid))
   }else if(x["type"]=="withdrawal"){
    val payout=(x["payoutAmount"] as? Number)?.toDouble()?:amount
    if(winning<amount)throw Exception("Insufficient winning balance.")
    if(x["upiId"].toString().isBlank()||x["holder"].toString().isBlank())throw Exception("Withdrawal UPI details missing.")
    tx.update(player,mapOf("winningBalance" to winning-amount,"walletBalance" to deposited+winning-amount+bonus))
    tx.update(wr,mapOf("status" to "paid","reviewedAt" to FieldValue.serverTimestamp(),"paidAt" to FieldValue.serverTimestamp(),"reviewedBy" to user.uid))
    tx.set(db.collection("walletTransactions").document(),mapOf("uid" to uid,"type" to "withdrawal","amount" to amount,"payoutAmount" to payout,"direction" to "debit","status" to "paid","requestId" to id,"createdAt" to FieldValue.serverTimestamp()))
    tx.set(db.collection("notifications").document(),mapOf("uid" to uid,"title" to "Withdrawal paid","message" to "Your withdrawal has been marked paid.","createdAt" to FieldValue.serverTimestamp()))
   }else throw Exception("Unknown wallet request type.")
   null
  }.await()
 }
 Scaffold(modifier=modifier,containerColor=navy,bottomBar={NavigationBar(containerColor=panel){listOf("overview" to "Home","tournaments" to "Tournaments","players" to "Players","wallet" to "Wallet","entries" to "Entries","settings" to "Settings").forEach{(key,label)->NavigationBarItem(selected=tab==key,onClick={tab=key},icon={Icon(when(key){"wallet"->Icons.Default.AccountBalanceWallet;"players"->Icons.Default.People;"tournaments"->Icons.Default.EmojiEvents;"entries"->Icons.Default.ListAlt;"settings"->Icons.Default.Settings;else->Icons.Default.Dashboard},label)},label={Text(label,fontSize=9.sp)})}}}){pad->
 LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(vertical=16.dp)){
 item{Text("CLASH ARENA · ADMIN",color=cyan,fontWeight=FontWeight.Black,letterSpacing=1.5.sp);Text(when(tab){"overview"->"COMMAND CENTER";"tournaments"->"TOURNAMENT MANAGEMENT";"players"->"PLAYER MANAGEMENT";"wallet"->"WALLET REQUESTS";"entries"->"PAID ENTRY REQUESTS";else->"PLATFORM SETTINGS"},fontSize=22.sp,fontWeight=FontWeight.Black,color=Color.White)}
 if(tab=="overview"){
  listOf("PLAYERS" to "players","TOURNAMENTS" to "tournaments","REGISTRATIONS" to "registrations","WALLET REQUESTS" to "walletRequests","JOIN REQUESTS" to "joinRequests","REFERRALS" to "referralClaims").chunked(2).forEach{row->item{Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){row.forEach{(label,key)->Card(Modifier.weight(1f),colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(15.dp)){Text(label,color=Color.LightGray,fontSize=10.sp);Text("${counts[key]?:0}",fontSize=26.sp,fontWeight=FontWeight.Black,color=Color.White)}}}}}}
  item{Button(onClick=refresh,modifier=Modifier.fillMaxWidth()){Text("REFRESH ALL DATA")};OutlinedButton(onClick=logout,modifier=Modifier.fillMaxWidth()){Text("SIGN OUT")}}
 }
 if(tab=="tournaments"){
  item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){Text("CREATE TOURNAMENT",color=cyan,fontWeight=FontWeight.Bold);OutlinedTextField(tourName,{tourName=it},label={Text("Tournament name")},modifier=Modifier.fillMaxWidth());OutlinedTextField(tourMode,{tourMode=it},label={Text("Mode (BR Solo / Duo / Squad / CS)")},modifier=Modifier.fillMaxWidth());OutlinedTextField(fee,{fee=it},label={Text("Entry fee ₹")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth());OutlinedTextField(prize,{prize=it},label={Text("Prize pool ₹")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal),modifier=Modifier.fillMaxWidth());OutlinedTextField(slots,{slots=it},label={Text("Total slots")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth());OutlinedTextField(matchAt,{matchAt=it},label={Text("Match date/time ISO (e.g. 2026-12-31T18:00:00Z)")},modifier=Modifier.fillMaxWidth());OutlinedTextField(category,{category=it},label={Text("Game category: full/cs/lw/squad/head/lwhead")},modifier=Modifier.fillMaxWidth());Button(enabled=!busy,onClick={scope.launch{busy=true;try{val f=fee.toDouble();val p=prize.toDouble();val c=slots.toInt();if(tourName.isBlank()||f<0||p<0||c<1)error("Tournament details invalid.");val instant=java.time.Instant.parse(matchAt.trim());if(instant.isBefore(java.time.Instant.now()))error("Match time must be in future.");if(category !in listOf("full","cs","lw","squad","head","lwhead"))error("Invalid game category.");db.collection("tournaments").add(mapOf("name" to tourName.trim(),"mode" to tourMode.trim(),"entryFee" to f,"prizePool" to p,"capacity" to c,"joinedCount" to 0,"matchAt" to instant.toString(),"description" to "","esportsCategory" to category,"bannerDataUrl" to "","status" to "published","createdAt" to FieldValue.serverTimestamp())).await();tourName="";status="Tournament published.";reload()}catch(e:Exception){status=e.localizedMessage?: "Could not create tournament."}finally{busy=false}}},modifier=Modifier.fillMaxWidth()){Text("PUBLISH TOURNAMENT")}}}}
  items(data["tournaments"].orEmpty(),key={it["id"].toString()}){t->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp)){Text(t["name"]?.toString()?: "Tournament",color=Color.White,fontWeight=FontWeight.Bold);Text("${t["mode"]} · ₹${t["entryFee"]} · ${t["joinedCount"]?:0}/${t["capacity"]?:0}",color=Color.LightGray);Text("Status: ${t["status"]}",color=cyan);OutlinedButton(onClick={scope.launch{runCatching{db.collection("tournaments").document(t["id"].toString()).update("status",if(t["status"]=="published")"paused" else "published","updatedAt",FieldValue.serverTimestamp()).await();reload()}.onFailure{status=it.localizedMessage?: "Update failed"}}}){Text(if(t["status"]=="published")"PAUSE" else "PUBLISH")}}}}
 }
 if(tab=="players")items(data["players"].orEmpty(),key={it["id"].toString()}){p->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp)){Text(p["fullName"]?.toString()?.ifBlank{p["username"]?.toString().orEmpty()}?: "Player",color=Color.White,fontWeight=FontWeight.Bold);Text("${p["email"]} · FF UID ${p["ffUid"]}",color=Color.LightGray,fontSize=12.sp);Text("Balance ₹${p["walletBalance"]?:0} · ${p["status"]?: "active"}",color=cyan);OutlinedButton(onClick={scope.launch{runCatching{db.collection("players").document(p["id"].toString()).update("status",if(p["status"]=="suspended")"active" else "suspended","updatedAt",FieldValue.serverTimestamp()).await();reload()}.onFailure{status=it.localizedMessage?: "Player update failed"}}}){Text(if(p["status"]=="suspended")"ACTIVATE PLAYER" else "SUSPEND PLAYER")}}}}
 if(tab=="wallet")items(data["walletRequests"].orEmpty(),key={it["id"].toString()}){r->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){Text("${r["type"]?.toString()?.uppercase()} · ₹${r["amount"]}",color=Color.White,fontWeight=FontWeight.Bold);Text("Player: ${r["uid"]} · Status: ${r["status"]}",color=Color.LightGray);Text("UTR: ${r["utr"]?:"—"} · UPI: ${r["upiId"]?:r["payerUpi"]?:"—"}",color=Color.LightGray,fontSize=12.sp);if(r["status"]=="pending")Row{Button(enabled=!busy,onClick={scope.launch{busy=true;try{reviewWallet(r["id"].toString(),true);status="Wallet request reviewed.";reload()}catch(e:Exception){status=e.localizedMessage?: "Review failed."}finally{busy=false}}},modifier=Modifier.weight(1f)){Text(if(r["type"]=="withdrawal")"MARK PAID" else "VERIFY & CREDIT")};OutlinedButton(enabled=!busy,onClick={scope.launch{busy=true;try{reviewWallet(r["id"].toString(),false);reload()}catch(e:Exception){status=e.localizedMessage?: "Reject failed."}finally{busy=false}}},modifier=Modifier.weight(1f)){Text("REJECT")}}}}}
 if(tab=="entries")items(data["joinRequests"].orEmpty(),key={it["id"].toString()}){r->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp)){Text(r["tournamentName"]?.toString()?:r["tournamentId"]?.toString().orEmpty(),color=Color.White,fontWeight=FontWeight.Bold);Text("Player: ${r["playerName"]} · UID: ${r["playerUid"]?:r["uid"]}",color=Color.LightGray);Text("Team: ${r["teamName"]?:"Solo"} · Status: ${r["status"]}",color=cyan);if(r["status"]=="pending")Row{Button(onClick={scope.launch{busy=true;try{val rid=r["id"].toString();val req=db.collection("joinRequests").document(rid);db.runTransaction{tx->val rq=tx.get(req);if(!rq.exists()||rq.getString("status")!="pending")throw Exception("Request already reviewed.");val x=rq.data.orEmpty();val uid=x["playerUid"]?.toString()?:x["uid"]?.toString()?:throw Exception("Player UID missing.");val tid=x["tournamentId"]?.toString()?:throw Exception("Tournament missing.");val tr=db.collection("tournaments").document(tid);val pl=db.collection("players").document(uid);val reg=db.collection("registrations").document(uid+"_"+tid);val ts=tx.get(tr);val ps=tx.get(pl);if(!ts.exists()||!ps.exists()||tx.get(reg).exists())throw Exception("Tournament/player unavailable or already joined.");val td=ts.data.orEmpty();val pd=ps.data.orEmpty();val cap=(td["capacity"] as? Number)?.toInt()?:0;val joined=(td["joinedCount"] as? Number)?.toInt()?:0;val cost=(td["entryFee"] as? Number)?.toDouble()?:0.0;val dep=(pd["depositedBalance"] as? Number)?.toDouble()?:0.0;val win=(pd["winningBalance"] as? Number)?.toDouble()?:0.0;val bonus=(pd["bonusBalance"] as? Number)?.toDouble()?:0.0;val refBonus=(pd["referralBonusBalance"] as? Number)?.toDouble()?:0.0;val use=minOf(refBonus,cost);val cash=cost-use;if(td["status"]!="published"||cost<=0||cap<=joined||dep+win<cash||pd["status"]=="suspended")throw Exception("Tournament closed/full or player balance invalid.");val newDep=dep-minOf(dep,cash);val newWin=win-(cash-minOf(dep,cash));tx.update(pl,mapOf("depositedBalance" to newDep,"winningBalance" to newWin,"walletBalance" to newDep+newWin+bonus,"referralBonusBalance" to refBonus-use));tx.update(tr,"joinedCount",joined+1);tx.set(reg,mapOf("uid" to uid,"tournamentId" to tid,"tournamentName" to (td["name"]?:x["tournamentName"]?: "Tournament"),"playerName" to (x["playerName"]?:pd["fullName"]?:pd["username"]?: "Player"),"ffUid" to (pd["ffUid"]?: ""),"ign" to (pd["ign"]?: ""),"teamName" to (x["teamName"]?: ""),"teamUids" to (x["teamUids"]?: emptyList<String>()),"status" to "confirmed","createdAt" to FieldValue.serverTimestamp()));tx.update(req,"status","approved","reviewedAt",FieldValue.serverTimestamp(),"reviewedBy",user.uid);tx.set(db.collection("walletTransactions").document(),mapOf("uid" to uid,"type" to "tournament_entry","amount" to cost,"direction" to "debit","referralBonusUsed" to use,"status" to "approved","requestId" to rid,"tournamentId" to tid,"createdAt" to FieldValue.serverTimestamp()));tx.set(db.collection("notifications").document(),mapOf("uid" to uid,"title" to "Tournament slot confirmed","message" to "Your tournament entry is confirmed.","createdAt" to FieldValue.serverTimestamp()));null}.await();reload()}catch(e:Exception){status=e.localizedMessage?: "Approval failed."}finally{busy=false}}},modifier=Modifier.weight(1f)){Text("CONFIRM SLOT")};OutlinedButton(onClick={scope.launch{runCatching{db.collection("joinRequests").document(r["id"].toString()).update("status","rejected","reviewedAt",FieldValue.serverTimestamp(),"reviewedBy",user.uid).await();reload()}.onFailure{status=it.localizedMessage?: "Reject failed."}}},modifier=Modifier.weight(1f)){Text("REJECT")}}}}}
 if(tab=="settings")item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){OutlinedTextField(upi,{upi=it},label={Text("UPI ID")},modifier=Modifier.fillMaxWidth());OutlinedTextField(upiName,{upiName=it},label={Text("UPI account name")},modifier=Modifier.fillMaxWidth());Button(onClick={scope.launch{busy=true;runCatching{db.collection("settings").document("public").set(mapOf("upiId" to upi.trim(),"upiName" to upiName.trim(),"updatedAt" to FieldValue.serverTimestamp()),com.google.firebase.firestore.SetOptions.merge()).await();status="Payment settings saved."}.onFailure{status=it.localizedMessage?: "Save failed"};busy=false}},modifier=Modifier.fillMaxWidth()){Text("SAVE PAYMENT SETTINGS")}}}}
 if(status.isNotBlank())item{Text(status,color=Color(0xFFFFB4AB),fontSize=12.sp)}
 }
 }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun PlayerDashboard(page:String,wallet:Double,events:List<Map<String,Any>>,user:FirebaseUser,playerData:Map<String,Any>,msg:String,onPage:(String)->Unit,logout:()->Unit,modifier:Modifier,onJoin:(Map<String,Any>)->Unit,db:FirebaseFirestore){
 val context=androidx.compose.ui.platform.LocalContext.current
 val scope= rememberCoroutineScope()
 var fullName by remember{mutableStateOf(playerData["fullName"]?.toString().orEmpty())}
 var username by remember{mutableStateOf(playerData["username"]?.toString().orEmpty())}
 var mobile by remember{mutableStateOf(playerData["mobile"]?.toString().orEmpty())}
 var ffuid by remember{mutableStateOf(playerData["ffUid"]?.toString().orEmpty())}
 var ign by remember{mutableStateOf(playerData["ign"]?.toString().orEmpty())}
 var utr by remember{mutableStateOf("")};var payerUpi by remember{mutableStateOf("")}
 var withdrawUpi by remember{mutableStateOf("")};var holder by remember{mutableStateOf("")}
 var depositAmount by remember{mutableStateOf("50")};var withdrawAmount by remember{mutableStateOf("50")}
 var proofUri by remember{mutableStateOf<android.net.Uri?>(null)}
 var proofName by remember{mutableStateOf("No screenshot selected")}
 var upiId by remember{mutableStateOf("")};var upiName by remember{mutableStateOf("CLASH ARENA")}
 var depositPackages by remember{mutableStateOf(listOf(50,100,120,150,180,200,250))}
 var withdrawPackages by remember{mutableStateOf(listOf(50,100,120,150,180,200,250))}
 var working by remember{mutableStateOf(false)};var status by remember{mutableStateOf(msg)}
 val picker=androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()){uri->proofUri=uri;proofName=uri?.lastPathSegment?:if(uri!=null)"Screenshot selected" else "No screenshot selected"}
 LaunchedEffect(Unit){runCatching{val snap=db.collection("settings").document("public").get().await();if(snap.exists()){val d=snap.data.orEmpty();upiId=d["upiId"]?.toString().orEmpty();upiName=d["upiName"]?.toString()?.ifBlank{"CLASH ARENA"}?:"CLASH ARENA";(d["depositPackages"] as? List<*>)?.mapNotNull{(it as? Number)?.toInt()}?.takeIf{it.isNotEmpty()}?.let{depositPackages=it};(d["withdrawPackages"] as? List<*>)?.mapNotNull{v->when(v){is Number->v.toInt();is Map<*,*>->(v["amount"] as? Number)?.toInt();else->null}}?.takeIf{it.isNotEmpty()}?.let{withdrawPackages=it}}}}
 val cashBalance=((playerData["depositedBalance"] as? Number)?.toDouble()?:0.0)+((playerData["winningBalance"] as? Number)?.toDouble()?:0.0)
 val winningBalance=(playerData["winningBalance"] as? Number)?.toDouble()?:0.0
 LazyColumn(modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(14.dp),contentPadding=PaddingValues(vertical=20.dp)){
 item{Text(when(page){"wallet"->"MY WALLET";"profile"->"PLAYER PROFILE";else->"WELCOME TO THE ARENA"},color=cyan,fontWeight=FontWeight.Bold);Text(when(page){"wallet"->"₹${"%.2f".format(wallet)}";"profile"->fullName.ifBlank{"Player"};else->"CLASH ARENA"},fontSize=28.sp,fontWeight=FontWeight.Black,color=Color.White);Text(user.email?:"",color=Color.LightGray)}
 if(page=="home"){item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.fillMaxWidth().padding(16.dp)){Text("AVAILABLE BALANCE",color=Color.LightGray);Text("₹${"%.2f".format(wallet)}",fontSize=27.sp,color=Color.White,fontWeight=FontWeight.Black);Button(onClick={onPage("wallet")}){Text("OPEN WALLET")}}}};item{Text("PUBLISHED TOURNAMENTS",color=Color.White,fontWeight=FontWeight.Bold)};if(events.isEmpty())item{Text("No published tournaments right now.",color=Color.LightGray)};items(events){t->Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.fillMaxWidth().padding(16.dp)){Text(t["name"]?.toString()?:"Tournament",color=Color.White,fontWeight=FontWeight.Bold,fontSize=17.sp);Text("${t["mode"]?:"Free Fire"} · Entry ₹${t["entryFee"]?:0}",color=cyan);Text("Prize ₹${t["prizePool"]?:0} · Slots ${t["joinedCount"]?:0}/${t["capacity"]?:"—"}",color=Color.LightGray,fontSize=12.sp);Spacer(Modifier.height(10.dp));Button(onClick={onJoin(t)},modifier=Modifier.fillMaxWidth(),enabled=!working){Text(if(((t["entryFee"] as? Number)?.toDouble()?:0.0)>0)"REQUEST PAID ENTRY" else "JOIN TOURNAMENT")}}}}}
 if(page=="wallet"){
 item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(18.dp)){Text("TOTAL BALANCE",color=Color.LightGray);Text("₹${"%.2f".format(wallet)}",fontSize=30.sp,color=Color.White,fontWeight=FontWeight.Black);Text("Cash balance ₹${"%.2f".format(cashBalance)} · Winning ₹${"%.2f".format(winningBalance)}",color=Color.LightGray,fontSize=12.sp)}}}
 item{Text("ADD MONEY",color=cyan,fontWeight=FontWeight.Bold)}
 item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Text("Pay to $upiName",color=Color.White,fontWeight=FontWeight.Bold);Text(if(upiId.isBlank())"Admin has not configured UPI details yet." else "UPI ID: $upiId",color=Color.LightGray);Text("Select recharge amount",color=Color.LightGray);depositPackages.forEach{v->FilterChip(selected=depositAmount==v.toString(),onClick={depositAmount=v.toString() },label={Text("₹$v")})};OutlinedTextField(utr,{utr=it},label={Text("Payment UTR / Reference")},modifier=Modifier.fillMaxWidth());OutlinedTextField(payerUpi,{payerUpi=it},label={Text("Paid from UPI ID")},modifier=Modifier.fillMaxWidth());OutlinedButton(onClick={picker.launch("image/*")},modifier=Modifier.fillMaxWidth()){Text("SELECT PAYMENT SCREENSHOT")};Text(proofName,color=Color.LightGray,fontSize=11.sp);Button(enabled=!working&&upiId.isNotBlank(),onClick={scope.launch{working=true;status="";try{if(utr.isBlank()||payerUpi.isBlank()||proofUri==null)error("UTR, payer UPI and payment screenshot are required.");val bytes=context.contentResolver.openInputStream(proofUri!!)?.use{it.readBytes()}?:error("Screenshot could not be read.");if(bytes.size>5*1024*1024)error("Screenshot must be under 5 MB.");val dataUrl="data:image/jpeg;base64,"+android.util.Base64.encodeToString(bytes,android.util.Base64.NO_WRAP);db.collection("walletRequests").add(mapOf("uid" to user.uid,"type" to "deposit","amount" to depositAmount.toDouble(),"utr" to utr.trim(),"payerUpi" to payerUpi.trim(),"proofDataUrl" to dataUrl,"proofMimeType" to "image/jpeg","status" to "pending","createdAt" to FieldValue.serverTimestamp())).await();utr="";payerUpi="";proofUri=null;proofName="No screenshot selected";status="Deposit request submitted. Admin verification ke baad balance credit hoga."}catch(e:Exception){status=e.localizedMessage?:"Deposit request failed."}finally{working=false}}},modifier=Modifier.fillMaxWidth()){Text("SUBMIT DEPOSIT REQUEST")}}}}
 item{Text("WITHDRAW WINNINGS",color=cyan,fontWeight=FontWeight.Bold)}
 item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){Text("Withdrawable winning balance: ₹${"%.2f".format(winningBalance)}",color=Color.White);withdrawPackages.forEach{v->FilterChip(selected=withdrawAmount==v.toString(),onClick={withdrawAmount=v.toString()},label={Text("₹$v")})};OutlinedTextField(withdrawUpi,{withdrawUpi=it},label={Text("Your UPI ID")},modifier=Modifier.fillMaxWidth());OutlinedTextField(holder,{holder=it},label={Text("Account holder name")},modifier=Modifier.fillMaxWidth());Button(enabled=!working,onClick={scope.launch{working=true;status="";try{val amount=withdrawAmount.toDouble();if(amount<=0||amount>winningBalance)error("Insufficient winning balance.");if(withdrawUpi.isBlank()||holder.isBlank())error("UPI ID and account holder name required.");val pending=db.collection("walletRequests").whereEqualTo("uid",user.uid).get().await();if(pending.documents.any{it.getString("type")=="withdrawal"&&it.getString("status")=="pending"})error("A withdrawal request is already pending.");val payout=amount*.97;db.collection("walletRequests").add(mapOf("uid" to user.uid,"type" to "withdrawal","amount" to amount,"payoutAmount" to payout,"upiId" to withdrawUpi.trim(),"holder" to holder.trim(),"status" to "pending","createdAt" to FieldValue.serverTimestamp())).await();status="Withdrawal request submitted for admin review."}catch(e:Exception){status=e.localizedMessage?:"Withdrawal failed."}finally{working=false}}},modifier=Modifier.fillMaxWidth()){Text("REQUEST WITHDRAWAL")}}}}
 }
 if(page=="profile"){item{Card(colors=CardDefaults.cardColors(containerColor=panel)){Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){OutlinedTextField(fullName,{fullName=it},label={Text("Full name")},modifier=Modifier.fillMaxWidth());OutlinedTextField(username,{username=it},label={Text("Username")},modifier=Modifier.fillMaxWidth());OutlinedTextField(mobile,{mobile=it},label={Text("Mobile")},modifier=Modifier.fillMaxWidth());OutlinedTextField(ffuid,{ffuid=it},label={Text("Free Fire UID")},modifier=Modifier.fillMaxWidth());OutlinedTextField(ign,{ign=it},label={Text("In-game name")},modifier=Modifier.fillMaxWidth());Button(enabled=!working,onClick={scope.launch{working=true;status="";try{db.collection("players").document(user.uid).update(mapOf("fullName" to fullName.trim(),"username" to username.trim(),"mobile" to mobile.trim(),"ffUid" to ffuid.trim(),"ign" to ign.trim(),"updatedAt" to FieldValue.serverTimestamp())).await();status="Profile updated successfully."}catch(e:Exception){status=e.localizedMessage?:"Profile update failed."}finally{working=false}}},modifier=Modifier.fillMaxWidth()){Text("SAVE PROFILE")};Text("Account UID: ${user.uid}",color=Color.LightGray,fontSize=10.sp);OutlinedButton(onClick=logout,modifier=Modifier.fillMaxWidth()){Text("SIGN OUT")}}}}}
 if(status.isNotBlank())item{Text(status,color=Color(0xFFFFB4AB))}
 if(page!="wallet")item{OutlinedButton(onClick={onPage("wallet")},modifier=Modifier.fillMaxWidth()){Text("MY WALLET")}}
 if(page!="profile")item{OutlinedButton(onClick={onPage("profile")},modifier=Modifier.fillMaxWidth()){Text("MY PROFILE")}}
 }
}
private fun authError(e:Throwable):String{val code=(e as? FirebaseAuthException)?.errorCode.orEmpty().uppercase();val s=e.message.orEmpty();return when{code.contains("INVALID_CREDENTIAL")||code.contains("INVALID_LOGIN")||code.contains("WRONG_PASSWORD")->"Email ya password galat hai. Forgot password se reset karo.";code.contains("USER_NOT_FOUND")->"Is email ka account nahi mila. Pehle create account karo.";code.contains("EMAIL_ALREADY_IN_USE")->"Is email se account pehle se bana hai. Login karo.";code.contains("WEAK_PASSWORD")->"Password kam se kam 6 characters ka hona chahiye.";code.contains("INVALID_EMAIL")->"Email address sahi format mein likho.";code.contains("TOO_MANY_REQUESTS")->"Bahut attempts hue. Thodi der baad try karo.";code.contains("NETWORK")||s.contains("network",true)->"Internet connection check karo.";code.contains("OPERATION_NOT_ALLOWED")->"Firebase Authentication mein Email/Password sign-in enable karna hoga.";code.contains("USER_DISABLED")->"Ye account disabled hai. Support se contact karo.";s.contains("PERMISSION_DENIED")||s.contains("Missing or insufficient permissions")->"Firebase Firestore rules publish nahi hain ya account access allowed nahi hai.";else->s.ifBlank{"Login/signup nahi ho saka. Dobara try karo."}}}
