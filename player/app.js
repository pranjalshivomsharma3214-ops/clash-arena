import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import { getAuth, onAuthStateChanged, createUserWithEmailAndPassword, signInWithEmailAndPassword, signOut, updateProfile, setPersistence, browserLocalPersistence } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import { getFirestore, doc, setDoc, getDoc, collection, getDocs, query, orderBy, serverTimestamp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";
import { firebaseConfig } from "../shared/firebase-config.js";

const app=initializeApp(firebaseConfig),auth=getAuth(app),db=getFirestore(app);
const $=s=>document.querySelector(s);
let mode="login",lang="en",currentUser=null;
const translations={en:{tournaments:"Tournaments",leaderboard:"Leaderboard",wallet:"Wallet",login:"Login",explore:"Explore tournaments",join:"Join the arena"},hi:{tournaments:"टूर्नामेंट",leaderboard:"लीडरबोर्ड",wallet:"वॉलेट",login:"लॉगिन",explore:"टूर्नामेंट देखें",join:"अखाड़े में शामिल हों"}};

function setMode(m){mode=m;document.querySelectorAll(".tab").forEach(b=>b.classList.toggle("active",b.dataset.tab===m));$("#signupFields").classList.toggle("hidden",m!=="signup");$("#authTitle").innerHTML=m==="login"?'PLAYER <em>LOGIN</em>':'CREATE <em>ACCOUNT</em>';$("#authSubmit").textContent=m==="login"?"Continue":"Create account";$("#authMessage").textContent="";}
function openModal(m="login"){if(currentUser)return;$("#authModal").classList.remove("hidden");setMode(m);document.body.classList.add("modal-open")}
function closeModal(){$("#authModal").classList.add("hidden");document.body.classList.remove("modal-open")}
function requireAuth(action){if(!currentUser){openModal();return}action?.()}
$("#loginOpen").onclick=()=>openModal();
$("#heroLogin").onclick=()=>currentUser?document.querySelector("#tournaments").scrollIntoView({behavior:"smooth"}):openModal("signup");
$("#sampleJoin").onclick=()=>requireAuth(()=>alert("Tournament registration will open when an admin publishes a live tournament."));
$("#walletLogin").onclick=()=>requireAuth(()=>$("#wallet").scrollIntoView({behavior:"smooth"}));
$("#modalClose").onclick=closeModal;
$("#authModal").addEventListener("click",e=>{if(e.target.id==="authModal")closeModal()});
document.addEventListener("keydown",e=>{if(e.key==="Escape")closeModal()});
document.querySelectorAll(".tab").forEach(b=>b.onclick=()=>setMode(b.dataset.tab));
$("#langBtn").onclick=()=>{lang=lang==="en"?"hi":"en";$("#langBtn").textContent=lang==="en"?"हिंदी":"English";document.querySelectorAll("[data-i18n]").forEach(el=>el.textContent=translations[lang][el.dataset.i18n]||el.textContent)};

await setPersistence(auth,browserLocalPersistence);
$("#authForm").onsubmit=async e=>{
 e.preventDefault();const f=new FormData(e.target),email=String(f.get("email")||"").trim().toLowerCase(),password=String(f.get("password")||"");
 $("#authSubmit").disabled=true;$("#authSubmit").textContent="PLEASE WAIT…";$("#authMessage").textContent="";
 try{
  if(mode==="signup"){
   const cred=await createUserWithEmailAndPassword(auth,email,password);
   const fullName=String(f.get("fullName")||"").trim(),username=String(f.get("username")||"").trim();
   await updateProfile(cred.user,{displayName:fullName});
   await setDoc(doc(db,"players",cred.user.uid),{uid:cred.user.uid,email,fullName,username,mobile:String(f.get("mobile")||"").trim(),ffUid:String(f.get("ffUid")||"").trim(),ign:String(f.get("ign")||"").trim(),createdAt:serverTimestamp(),status:"active",walletBalance:0});
  }else await signInWithEmailAndPassword(auth,email,password);
  e.target.reset();closeModal();
 }catch(err){
  const messages={"auth/email-already-in-use":"This email already has an account. Please log in.","auth/invalid-credential":"Email or password is incorrect.","auth/weak-password":"Use a password with at least 6 characters.","auth/invalid-email":"Please enter a valid email address.","permission-denied":"Account created, but Firestore blocked the player profile. Apply the Firestore rules supplied with this update."};
  $("#authMessage").textContent=messages[err.code]||err.message;
 }finally{$("#authSubmit").disabled=false;$("#authSubmit").textContent=mode==="login"?"Continue":"Create account"}
};

onAuthStateChanged(auth,async user=>{
 currentUser=user||null;
 $("#loginOpen").classList.toggle("hidden",!!user);
 $("#logoutBtn").classList.toggle("hidden",!user);
 $("#heroLogin").textContent=user?"VIEW TOURNAMENTS":(lang==="en"?"Join the arena":"अखाड़े में शामिल हों");
 if(user){
  closeModal();
  $("#balance").textContent="0.00";
  let chip=$("#playerGreeting");
  if(!chip){chip=document.createElement("span");chip.id="playerGreeting";chip.className="player-greeting";$("#logoutBtn").before(chip)}
  chip.textContent="WELCOME, "+(user.displayName||user.email?.split("@")[0]||"PLAYER").toUpperCase();
  try{
   const profileRef=doc(db,"players",user.uid),p=await getDoc(profileRef);
   if(p.exists())$("#balance").textContent=Number(p.data().walletBalance||0).toFixed(2);
   else await setDoc(profileRef,{uid:user.uid,email:user.email||"",fullName:user.displayName||"",username:user.displayName||"",createdAt:serverTimestamp(),status:"active",walletBalance:0});
  }catch(err){console.warn("Player profile sync:",err);$("#authMessage").textContent="Profile access needs Firestore rules setup."}
 }else{$("#playerGreeting")?.remove()}
});
$("#logoutBtn").onclick=()=>signOut(auth);
document.querySelectorAll(".chip").forEach(b=>b.onclick=()=>{document.querySelectorAll(".chip").forEach(x=>x.classList.remove("active"));b.classList.add("active");loadTournaments(b.dataset.mode||"All")});

async function loadTournaments(modeFilter="All"){
 const host=$("#tournamentList");if(!host)return;
 try{
  const snap=await getDocs(query(collection(db,"tournaments"),orderBy("createdAt","desc")));
  const rows=snap.docs.map(d=>({id:d.id,...d.data()})).filter(t=>modeFilter==="All"||t.mode===modeFilter);
  if(!rows.length){host.innerHTML='<div class="empty-card"><span class="empty-icon">＋</span><h3>No tournaments available yet.</h3><p>New tournaments will appear here when published by the admin.</p></div>';return}
  host.innerHTML=rows.map(t=>'<article class="tournament-card"><div class="card-top"><span class="tag">'+escapeHtml(t.status||"OPEN")+'</span><span class="muted">'+escapeHtml(t.mode||"FREE FIRE")+'</span></div><div class="game-emblem">FF</div><h3>'+escapeHtml(t.name||"FREE FIRE MATCH")+'</h3><p class="muted">'+escapeHtml(t.description||"Join the arena and compete.")+'</p><div class="card-meta"><span>Prize pool <b>₹'+Number(t.prizePool||0)+'</b></span><span>Entry <b>₹'+Number(t.entryFee||0)+'</b></span></div><button class="btn btn-red full" data-join="'+t.id+'">JOIN TOURNAMENT</button></article>').join("");
  host.querySelectorAll("[data-join]").forEach(b=>b.onclick=()=>requireAuth(()=>alert("Registration for this tournament will be enabled in the next registration module.")));
 }catch(err){console.warn("Tournament list:",err)}
}
function escapeHtml(v){return String(v??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
loadTournaments();
