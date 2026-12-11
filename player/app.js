import { initializeApp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js";
import { getAuth, onAuthStateChanged, createUserWithEmailAndPassword, signInWithEmailAndPassword, signOut, updateProfile } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js";
import { getFirestore, doc, setDoc, serverTimestamp } from "https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js";
import { firebaseConfig } from "../shared/firebase-config.js";
const app=initializeApp(firebaseConfig),auth=getAuth(app),db=getFirestore(app);
const $=s=>document.querySelector(s);let mode="login",lang="en";
const translations={en:{tournaments:"Tournaments",leaderboard:"Leaderboard",wallet:"Wallet",login:"Login",explore:"Explore tournaments",join:"Join the arena"},hi:{tournaments:"टूर्नामेंट",leaderboard:"लीडरबोर्ड",wallet:"वॉलेट",login:"लॉगिन",explore:"टूर्नामेंट देखें",join:"अखाड़े में शामिल हों"}};
function setMode(m){mode=m;document.querySelectorAll(".tab").forEach(b=>b.classList.toggle("active",b.dataset.tab===m));$("#signupFields").classList.toggle("hidden",m!=="signup");$("#authTitle").innerHTML=m==="login"?'PLAYER <em>LOGIN</em>':'CREATE <em>ACCOUNT</em>';$("#authSubmit").textContent=m==="login"?"Continue":"Create account";}
function openModal(m="login"){$("#authModal").classList.remove("hidden");setMode(m)}
$("#loginOpen").onclick=()=>openModal();$("#heroLogin").onclick=()=>openModal("signup");$("#sampleJoin").onclick=()=>openModal();$("#walletLogin").onclick=()=>openModal();$("#modalClose").onclick=()=>$("#authModal").classList.add("hidden");
document.querySelectorAll(".tab").forEach(b=>b.onclick=()=>setMode(b.dataset.tab));
$("#langBtn").onclick=()=>{lang=lang==="en"?"hi":"en";$("#langBtn").textContent=lang==="en"?"हिंदी":"English";document.querySelectorAll("[data-i18n]").forEach(el=>el.textContent=translations[lang][el.dataset.i18n]||el.textContent)};
$("#authForm").onsubmit=async e=>{e.preventDefault();let f=new FormData(e.target),email=f.get("email"),password=f.get("password");$("#authMessage").textContent="Please wait…";try{if(mode==="signup"){let cred=await createUserWithEmailAndPassword(auth,email,password);let fullName=f.get("fullName")||"",username=f.get("username")||"";await updateProfile(cred.user,{displayName:fullName});await setDoc(doc(db,"players",cred.user.uid),{uid:cred.user.uid,email,fullName,username,mobile:f.get("mobile")||"",ffUid:f.get("ffUid")||"",ign:f.get("ign")||"",createdAt:serverTimestamp(),status:"active",walletBalance:0});}else await signInWithEmailAndPassword(auth,email,password);$("#authModal").classList.add("hidden");e.target.reset()}catch(err){$("#authMessage").textContent=err.message}};
onAuthStateChanged(auth,user=>{$("#loginOpen").classList.toggle("hidden",!!user);$("#logoutBtn").classList.toggle("hidden",!user);if(user){$("#balance").textContent="0.00"}});
$("#logoutBtn").onclick=()=>signOut(auth);
document.querySelectorAll(".chip").forEach(b=>b.onclick=()=>{document.querySelectorAll(".chip").forEach(x=>x.classList.remove("active"));b.classList.add("active")});
