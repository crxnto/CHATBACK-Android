package com.chatback.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest

/** CHATBACK messenger-style visual refresh. Tester accounts and messages are local-only. */
class MainActivity : Activity() {
    private val bg=Color.rgb(5,9,8)
    private val panel=Color.rgb(15,23,20)
    private val panel2=Color.rgb(22,32,28)
    private val green=Color.rgb(0,214,143)
    private val mint=Color.rgb(128,255,208)
    private val white=Color.rgb(239,247,243)
    private val muted=Color.rgb(139,160,149)
    private val prefs by lazy { getSharedPreferences("chatback_tester",MODE_PRIVATE) }
    private var activeFilter="All"
    private var searchText=""
    private var conversationHost:LinearLayout?=null
    private data class Chat(val name:String,val preview:String,val id:String,val initials:String,val type:String,val time:String,val unread:Int)
    private val chats=listOf(
        Chat("CHATBACK Team","Your tester space is ready.","team","CB","TEAM","09:42",2),
        Chat("Mika Santos","Hey! Welcome to CHATBACK.","mika","MS","DIRECT","09:18",0),
        Chat("Project Lounge","A place for community ideas.","lounge","PL","GROUP","Yesterday",4),
        Chat("Design Circle","The new interface looks clean.","design","DC","GROUP","Mon",0),
        Chat("Announcements","CHATBACK tester preview is live.","news","A","CHANNEL","Sun",0)
    )
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor=bg;window.navigationBarColor=bg
        @Suppress("DEPRECATION") window.decorView.systemUiVisibility=0
        if(!prefs.getString("active_email",null).isNullOrBlank())showHome() else showWelcome()
    }
    private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
    private fun rounded(color:Int,radius:Int):GradientDrawable=GradientDrawable().apply{setColor(color);cornerRadius=dp(radius).toFloat()}
    private fun root()=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg)}
    private fun text(parent:LinearLayout,value:String,size:Int,color:Int,bold:Boolean=false,bottom:Int=0,gravity:Int=Gravity.START):TextView{
        val v=TextView(this).apply{text=value;textSize=size.toFloat();setTextColor(color);this.gravity=gravity;if(bold)typeface=Typeface.create("sans-serif",Typeface.BOLD);setLineSpacing(dp(2).toFloat(),1f)}
        parent.addView(v,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(bottom)})
        return v
    }
    private fun label(value:String,size:Int,color:Int,bold:Boolean=false)=TextView(this).apply{text=value;textSize=size.toFloat();setTextColor(color);gravity=Gravity.CENTER;if(bold)typeface=Typeface.DEFAULT_BOLD}
    private fun scroll(parent:LinearLayout):LinearLayout{
        val sc=ScrollView(this).apply{isFillViewport=true;clipToPadding=false;overScrollMode=View.OVER_SCROLL_NEVER}
        val body=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(12),dp(20),dp(24))}
        sc.addView(body,ViewGroup.LayoutParams(-1,-2));parent.addView(sc,LinearLayout.LayoutParams(-1,0,1f));return body
    }
    private fun toast(s:String){Toast.makeText(this,s,Toast.LENGTH_SHORT).show()}
    private fun brand(parent:LinearLayout){
        val mark=TextView(this).apply{text="C";textSize=27f;typeface=Typeface.create("sans-serif-black",Typeface.BOLD);gravity=Gravity.CENTER;setTextColor(bg);background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(green,mint)).apply{cornerRadius=dp(17).toFloat()}}
        parent.addView(mark,LinearLayout.LayoutParams(dp(58),dp(58)).apply{bottomMargin=dp(16)})
        text(parent,"CHATBACK",27,white,true,3);text(parent,"CONNECT BEYOND",10,mint,true,22)
    }
    private fun card(parent:LinearLayout,pad:Int=16):LinearLayout=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(pad),dp(pad),dp(pad),dp(pad));background=rounded(panel,18);parent.addView(this,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(14)})}
    private fun field(parent:LinearLayout,hintText:String,type:Int):EditText{
        val v=EditText(this).apply{hint=hintText;inputType=type;textSize=15f;setTextColor(white);setHintTextColor(muted);isSingleLine=true;background=rounded(panel2,14);setPadding(dp(16),0,dp(16),0)}
        parent.addView(v,LinearLayout.LayoutParams(-1,dp(54)).apply{bottomMargin=dp(11)});return v
    }
    private fun button(parent:LinearLayout,title:String,primary:Boolean=true,onClick:()->Unit){
        val v=TextView(this).apply{text=title;textSize=14f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(if(primary)bg else mint);background=rounded(if(primary)green else panel2,15);isClickable=true;isFocusable=true;setOnClickListener{onClick()}}
        parent.addView(v,LinearLayout.LayoutParams(-1,dp(52)).apply{bottomMargin=dp(10)})
    }
    private fun back(parent:LinearLayout,onClick:()->Unit={showWelcome()}){
        val v=label("‹   Back",15,mint,true).apply{gravity=Gravity.START;setPadding(0,dp(8),0,dp(18));setOnClickListener{onClick()}}
        parent.addView(v,LinearLayout.LayoutParams(-1,dp(44)))
    }
    private fun showWelcome(){
        val r=root();setContentView(r);val p=scroll(r);p.gravity=Gravity.CENTER_HORIZONTAL
        p.addView(View(this),LinearLayout.LayoutParams(1,dp(36)));brand(p)
        text(p,"Connect Beyond",16,mint,false,12)
        text(p,"Your people.\nYour conversations.",30,white,true,10,Gravity.CENTER)
        text(p,"A calmer space to talk, share and build communities.",14,muted,false,25,Gravity.CENTER)
        val c=card(p,18);text(c,"YOUR CHATBACK SPACE",10,green,true,8);text(c,"One place for every conversation.",17,white,true,7);text(c,"Sign in to your local test account or explore the interface in demo mode.",13,muted)
        button(p,"Create account"){showRegister()};button(p,"Log in",false){showLogin()};button(p,"Explore demo mode",false){enterDemo()}
        text(p,"TESTER PREVIEW  •  LOCAL MODE",10,muted,false,8,Gravity.CENTER)
    }
    private fun showRegister(){
        val r=root();setContentView(r);val p=scroll(r);back(p);brand(p)
        text(p,"Create account",27,white,true,7);text(p,"Set up your CHATBACK tester profile.",13,muted,false,20)
        val name=field(p,"Display name",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS)
        val user=field(p,"Username",InputType.TYPE_CLASS_TEXT)
        val email=field(p,"Email address",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
        val pass=field(p,"Password (8+ characters)",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        val confirm=field(p,"Confirm password",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        button(p,"Create test account"){
            val n=name.text.toString().trim();val u=user.text.toString().trim().removePrefix("@").lowercase();val e=email.text.toString().trim().lowercase();val pw=pass.text.toString()
            when{
                n.isEmpty()||u.isEmpty()||e.isEmpty()||pw.isEmpty()||confirm.text.toString().isEmpty()->toast("Complete every field.")
                u.length<3||!u.matches(Regex("[a-z0-9_]+"))->toast("Username: 3+ letters, numbers or _.")
                !Patterns.EMAIL_ADDRESS.matcher(e).matches()->toast("Enter a valid email.")
                pw.length<8->toast("Password must be at least 8 characters.")
                pw!=confirm.text.toString()->toast("Passwords do not match.")
                prefs.contains("password_$e")->toast("Email already registered on this phone.")
                prefs.contains("email_for_$u")->toast("Username already taken on this phone.")
                else->{prefs.edit().putString("password_$e",hash(pw)).putString("display_$e",n).putString("username_$e",u).putString("email_for_$u",e).putString("active_email",e).apply();showHome();toast("Welcome to CHATBACK!")}
            }
        }
        button(p,"Already have an account? Log in",false){showLogin()}
        text(p,"Local tester account only. Do not use a real password.",11,muted,false,8)
    }
    private fun showLogin(){
        val r=root();setContentView(r);val p=scroll(r);back(p);brand(p)
        text(p,"Welcome back",27,white,true,7);text(p,"Log in to continue to your chats.",13,muted,false,20)
        val identity=field(p,"Email or username",InputType.TYPE_CLASS_TEXT);val pass=field(p,"Password",InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)
        button(p,"Log in"){
            val raw=identity.text.toString().trim().removePrefix("@").lowercase();val email=if(raw.contains("@"))raw else prefs.getString("email_for_$raw",null)
            if(email.isNullOrBlank()||prefs.getString("password_$email",null)!=hash(pass.text.toString()))toast("Account or password is incorrect on this device.")
            else{prefs.edit().putString("active_email",email).apply();showHome()}
        }
        button(p,"Create a new account",false){showRegister()}
    }
    private fun enterDemo(){prefs.edit().putString("active_email","demo@chatback.local").putString("display_demo@chatback.local","Tester").apply();showHome()}
    private fun showHome(){
        val r=root();setContentView(r)
        val head=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(20),dp(15),dp(20),dp(10))}
        val logo=label("C",17,bg,true).apply{background=rounded(green,11)}
        head.addView(logo,LinearLayout.LayoutParams(dp(38),dp(38)))
        val brandText=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(11),0,0,0)}
        text(brandText,"CHATBACK",17,white,true,0);text(brandText,"MESSAGES",9,mint,true,0)
        head.addView(brandText,LinearLayout.LayoutParams(0,-2,1f))
        val profile=label("●",18,green,true).apply{background=rounded(panel2,30);setOnClickListener{showProfile()}}
        head.addView(profile,LinearLayout.LayoutParams(dp(40),dp(40)));r.addView(head)
        val body=scroll(r);text(body,"Messages",28,white,true,4)
        val email=prefs.getString("active_email","demo@chatback.local")?:"demo@chatback.local";val display=prefs.getString("display_$email","Tester")?:"Tester"
        text(body,"Good to see you, $display",13,muted,false,17)
        val search=EditText(this).apply{hint="Search people and messages";setHintTextColor(muted);setTextColor(white);textSize=14f;isSingleLine=true;inputType=InputType.TYPE_CLASS_TEXT;setPadding(dp(16),0,dp(16),0);background=rounded(panel2,15)}
        body.addView(search,LinearLayout.LayoutParams(-1,dp(50)).apply{bottomMargin=dp(15)})
        val tabs=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL}
        listOf("All","Direct","Groups","Channels").forEach{item->
            val chip=label(item,12,if(activeFilter==item)bg else muted,true);chip.background=rounded(if(activeFilter==item)green else panel,20);chip.setPadding(dp(15),dp(9),dp(15),dp(9))
            chip.setOnClickListener{activeFilter=item;showHome()};tabs.addView(chip,LinearLayout.LayoutParams(-2,dp(36)).apply{rightMargin=dp(7)})
        }
        body.addView(tabs,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(19)})
        text(body,"RECENT CHATS",10,mint,true,10)
        conversationHost=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL};body.addView(conversationHost,LinearLayout.LayoutParams(-1,-2))
        search.addTextChangedListener(object:TextWatcher{
            override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){}
            override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){searchText=s?.toString()?.lowercase()?:"";refreshChats()}
            override fun afterTextChanged(s:Editable?){}
        })
        refreshChats()
        val footer=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setPadding(dp(8),dp(8),dp(8),dp(8));background=rounded(panel,20)}
        listOf("Chats","Calls","Contacts","Profile").forEachIndexed{i,s->
            val item=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(0,dp(5),0,dp(5));setOnClickListener{if(s=="Profile")showProfile()else if(s!="Chats")toast("$s will be enabled in a future build.")}}
            text(item,listOf("▤","◉","◎","●")[i],18,if(i==0)green else muted,true,2,Gravity.CENTER);text(item,s,10,if(i==0)green else muted,true,0,Gravity.CENTER)
            footer.addView(item,LinearLayout.LayoutParams(0,-2,1f))
        }
        r.addView(footer,LinearLayout.LayoutParams(-1,-2).apply{setMargins(dp(14),dp(5),dp(14),dp(10))})
    }
    private fun refreshChats(){
        val host=conversationHost?:return;host.removeAllViews()
        val filtered=chats.filter{(activeFilter=="All"||it.type==activeFilter.uppercase().removeSuffix("S")||activeFilter=="Groups"&&it.type=="GROUP")&&(searchText.isBlank()||it.name.lowercase().contains(searchText)||it.preview.lowercase().contains(searchText))}
        filtered.forEach{chat->
            val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(10),dp(11),dp(10),dp(11));background=rounded(panel,17);isClickable=true;isFocusable=true;setOnClickListener{showChat(chat.name,chat.id)}}
            val av=label(chat.initials,13,bg,true).apply{background=rounded(if(chat.type=="CHANNEL")Color.rgb(76,91,132)else green,30)}
            row.addView(av,LinearLayout.LayoutParams(dp(48),dp(48)))
            val info=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),0,0,0)}
            text(info,chat.name,15,white,true,4);text(info,chat.preview,12,muted,false,0)
            row.addView(info,LinearLayout.LayoutParams(0,-2,1f))
            val right=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.END}
            text(right,chat.time,10,muted,false,5,Gravity.END)
            if(chat.unread>0){val badge=label(chat.unread.toString(),10,bg,true);badge.background=rounded(green,20);right.addView(badge,LinearLayout.LayoutParams(dp(21),dp(21)))}
            row.addView(right);host.addView(row,LinearLayout.LayoutParams(-1,-2).apply{bottomMargin=dp(8)})
        }
        if(filtered.isEmpty())text(host,"No conversations found.",13,muted,false,12,Gravity.CENTER)
    }
    private fun showChat(title:String,id:String){
        val r=root();setContentView(r)
        val head=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(16),dp(12),dp(16),dp(12))}
        head.addView(label("‹",30,mint,true).apply{setOnClickListener{showHome()}},LinearLayout.LayoutParams(dp(38),dp(44)))
        head.addView(label(title.take(1).uppercase(),14,bg,true).apply{background=rounded(green,30)},LinearLayout.LayoutParams(dp(40),dp(40)))
        val names=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(10),0,0,0)}
        text(names,title,16,white,true,2);text(names,"●  local preview",10,green,true,0)
        head.addView(names,LinearLayout.LayoutParams(0,-2,1f))
        head.addView(label("⋮",23,muted,true).apply{setOnClickListener{toast("Chat options coming soon.")}},LinearLayout.LayoutParams(dp(30),dp(40)))
        r.addView(head);r.addView(View(this).apply{setBackgroundColor(Color.rgb(29,42,36))},LinearLayout.LayoutParams(-1,dp(1)))
        val history=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(15),dp(18),dp(15),dp(18))}
        val sc=ScrollView(this).apply{overScrollMode=View.OVER_SCROLL_NEVER};sc.addView(history,ViewGroup.LayoutParams(-1,-2));r.addView(sc,LinearLayout.LayoutParams(-1,0,1f))
        val stored=try{JSONArray(prefs.getString("messages_$id","[]")?:"[]")}catch(_:Exception){JSONArray()}
        if(stored.length()==0){val sample=when(id){"team"->"Welcome to CHATBACK. Your new conversation space starts here.";"mika"->"Hey! Welcome to CHATBACK. What do you think of the new look?";"lounge"->"Drop your ideas for CHATBACK communities here.";else->"Welcome to the conversation."};bubble(history,sample,false)}
        else for(i in 0 until stored.length()){val item=stored.optJSONObject(i)?:continue;bubble(history,item.optString("text"),item.optBoolean("mine"))}
        val composer=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;setPadding(dp(12),dp(9),dp(12),dp(10));background=rounded(panel,18)}
        val input=EditText(this).apply{hint="Message";setHintTextColor(muted);setTextColor(white);textSize=14f;inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES;background=rounded(panel2,24);setPadding(dp(17),0,dp(17),0)}
        composer.addView(input,LinearLayout.LayoutParams(0,dp(48),1f))
        composer.addView(label("➤",18,bg,true).apply{background=rounded(green,30);setOnClickListener{val msg=input.text.toString().trim();if(msg.isNotEmpty()){stored.put(JSONObject().put("text",msg).put("mine",true));prefs.edit().putString("messages_$id",stored.toString()).apply();showChat(title,id)}}},LinearLayout.LayoutParams(dp(46),dp(46)).apply{leftMargin=dp(9)})
        r.addView(composer,LinearLayout.LayoutParams(-1,-2).apply{setMargins(dp(10),dp(6),dp(10),dp(8))})
    }
    private fun bubble(parent:LinearLayout,message:String,mine:Boolean){
        val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=if(mine)Gravity.END else Gravity.START;setPadding(0,dp(4),0,dp(4))}
        val b=TextView(this).apply{text=message;textSize=14f;setTextColor(if(mine)bg else white);setPadding(dp(14),dp(11),dp(14),dp(11));background=rounded(if(mine)green else panel2,17);maxWidth=dp(285)}
        row.addView(b,LinearLayout.LayoutParams(-2,-2));parent.addView(row,LinearLayout.LayoutParams(-1,-2))
    }
    private fun showProfile(){
        val r=root();setContentView(r);val p=scroll(r);back(p){showHome()}
        val email=prefs.getString("active_email","demo@chatback.local")?:"demo@chatback.local";val name=prefs.getString("display_$email","Tester")?:"Tester"
        val av=label(name.take(1).uppercase(),28,bg,true);av.background=rounded(green,40);p.addView(av,LinearLayout.LayoutParams(dp(76),dp(76)).apply{bottomMargin=dp(15)})
        text(p,name,24,white,true,4);text(p,"@"+(prefs.getString("username_$email","tester")?:"tester"),13,mint,false,20)
        val c=card(p);text(c,"CHATBACK TESTER",10,green,true,8);text(c,email,14,white,false,8);text(c,"This profile is saved on this phone only.",12,muted,false)
        button(p,"Log out",false){prefs.edit().remove("active_email").apply();showWelcome()}
    }
    private fun hash(value:String):String{val bytes=MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8));return bytes.joinToString(""){"%02x".format(it)}}
}