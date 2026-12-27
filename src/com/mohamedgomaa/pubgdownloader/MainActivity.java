package com.mohamedgomaa.pubgdownloader;
import android.app.*;import android.content.*;import android.content.pm.*;import android.graphics.*;import android.net.Uri;import android.os.*;import android.provider.Settings;import android.view.*;import android.widget.*;
import org.json.JSONObject;import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;import java.util.regex.*;
public class MainActivity extends Activity{
 static final String GAME_PKG="com.tencent.ig";
 static final String OFFICIAL_PAGE="https://www.pubgmobile.com/en-US/home.shtml";
 static final String FALLBACK_APK="https://f.gbcass.com/PUBGMOBILE_Global_4.7.0_uawebsite_livik01_F04C2139.apk";
 static final long FALLBACK_SIZE=1480766155L;
 LinearLayout root,content;TextView statusText,storageText,progressText;ProgressBar bar;
 volatile boolean downloading=false,pauseReq=false;Thread dlThread;File apkFile;String apkUrl=FALLBACK_APK;long apkSize=FALLBACK_SIZE;
 protected void onCreate(Bundle b){super.onCreate(b);
  apkFile=new File(getExternalFilesDir(null),"pubg-mobile-official.apk");
  getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
  ScrollView sv=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(dp(16),dp(16),dp(16),dp(24));root.setBackgroundColor(Color.rgb(13,17,23));sv.addView(root);setContentView(sv);
  root.addView(tv("محمّل ببجي",30,Color.rgb(245,197,66),true));
  root.addView(tv("ينزّل لعبة PUBG Mobile الرسمية داخل التطبيق نفسه بعدّاد واستكمال، من رابط الموقع الرسمي pubgmobile.com مباشرة.",15,Color.LTGRAY,false));
  LinearLayout warn=card(Color.rgb(58,38,8));
  warn.addView(tv("⚠️ بصراحة عن الداتا: ملف اللعبة الرسمي حوالي 1.4 جيجا وينزّل هنا داخل التطبيق. أما باقي موارد اللعبة (الخرائط والأسلحة والملابس) فلا توجد لها روابط رسمية عامة خارج اللعبة، ولا يسمح أندرويد بوضعها في مجلد اللعبة من تطبيق آخر؛ اللعبة نفسها تنزّلها من خوادمها الرسمية أول تشغيل. أي موقع يدّعي «داتا كاملة» خارج اللعبة مصدر غير رسمي وقد يعرّض حسابك للحظر.",15,Color.rgb(255,220,130),false));root.addView(warn);
  LinearLayout c1=card(Color.rgb(27,34,45));c1.addView(tv("حالة اللعبة والمساحة",19,Color.rgb(245,197,66),true));
  statusText=tv("",16,Color.WHITE,false);c1.addView(statusText);
  storageText=tv("",16,Color.WHITE,false);c1.addView(storageText);root.addView(c1);
  LinearLayout c2=card(Color.rgb(27,34,45));c2.addView(tv("تحميل اللعبة الرسمية",19,Color.rgb(245,197,66),true));
  progressText=tv("",15,Color.WHITE,false);c2.addView(progressText);
  bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(1000);bar.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(18)));c2.addView(bar);
  Button dl=btn("⬇️ نزّل ببجي الرسمية داخل التطبيق");dl.setOnClickListener(v->startDownload());c2.addView(dl);
  LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);
  Button pause=btn("⏸ إيقاف مؤقت");pause.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));pause.setOnClickListener(v->{if(downloading){pauseReq=true;toast("هيتوقف، وتقدر تستكمل من نفس المكان");}});row.addView(pause);
  Button inst=btn("📲 تثبيت اللعبة");inst.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));inst.setOnClickListener(v->installGame());row.addView(inst);c2.addView(row);
  Button open=btn("🎮 افتح ببجي");open.setOnClickListener(v->openGame());c2.addView(open);
  Button play=btn("بديل رسمي: Google Play");play.setOnClickListener(v->openUrl("market://details?id="+GAME_PKG,"https://play.google.com/store/apps/details?id="+GAME_PKG));c2.addView(play);
  root.addView(c2);
  String[] nav={"خطوات الداتا","إصلاح المشاكل","حول والتحديث"};
  LinearLayout navRow=new LinearLayout(this);navRow.setOrientation(LinearLayout.HORIZONTAL);
  for(int i=0;i<nav.length;i++){final int k=i;Button btn=btn(nav[i]);btn.setLayoutParams(new LinearLayout.LayoutParams(0,dp(52),1));btn.setOnClickListener(v->show(k));navRow.addView(btn);}
  root.addView(navRow);
  content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);root.addView(content);
  root.addView(tv("صنع بواسطة محمد جمعة",14,Color.GRAY,false));
  refreshStatus();show(0);new Thread(()->checkUpdate(false)).start();}
 protected void onResume(){super.onResume();refreshStatus();}
 int dp(int x){return (int)(x*getResources().getDisplayMetrics().density);}
 TextView tv(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setPadding(0,dp(4),0,dp(4));if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setTextSize(16);b.setTextColor(Color.BLACK);b.setBackgroundColor(Color.rgb(245,197,66));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(52));p.setMargins(dp(4),dp(4),dp(4),dp(4));b.setLayoutParams(p);return b;}
 LinearLayout card(int bg){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(14),dp(10),dp(14),dp(10));c.setBackgroundColor(bg);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,dp(8),0,dp(8));c.setLayoutParams(p);return c;}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 String gb(long bytes){return String.format(Locale.US,"%.2f جيجا",bytes/1073741824.0);}
 void refreshStatus(){boolean installed=false;String ver="";
  try{PackageInfo pi=getPackageManager().getPackageInfo(GAME_PKG,0);installed=true;ver=pi.versionName;}catch(Exception e){}
  statusText.setText(installed?"✅ ببجي مثبّتة على هاتفك (إصدار "+ver+")":"❌ ببجي غير مثبّتة بعد — نزّلها من الزر تحت");
  StatFs sf=new StatFs(Environment.getDataDirectory().getPath());long free=sf.getAvailableBytes();
  long need=apkSize+6L*1024*1024*1024;
  storageText.setText("المساحة الفاضية: "+gb(free)+"\nملف اللعبة الرسمي حوالي "+gb(apkSize)+"، ومواردها داخل اللعبة قد تحتاج عدة جيجا إضافية؛ يُفضّل توفر "+gb(need)+" فاضية على الأقل.\n"+(free>=need?"✅ المساحة كافية غالباً":"⚠️ المساحة قد لا تكفي — فضّي مساحة قبل التحميل"));
  updateProgress(apkFile.exists()?apkFile.length():0,apkSize,0);}
 void updateProgress(long done,long total,long speedBps){
  int pct=total>0?(int)(done*1000/total):0;bar.setProgress(pct);
  String s=String.format(Locale.US,"%.1f%% — %.0f / %.0f ميجا",pct/10.0,done/1048576.0,total/1048576.0);
  if(speedBps>0)s+=String.format(Locale.US," — السرعة %.1f ميجا/ث",speedBps/1048576.0);
  if(done>0&&done<total&&!downloading)s+="\nفيه تحميل جزئي محفوظ — اضغط التحميل للاستكمال من نفس المكان";
  if(total>0&&done>=total)s+="\n✅ اكتمل تحميل ملف اللعبة — اضغط «تثبيت اللعبة»";
  progressText.setText(s);}
 void startDownload(){if(downloading){toast("التحميل شغال بالفعل");return;}
  StatFs sf=new StatFs(getExternalFilesDir(null).getPath());long remaining=apkSize-(apkFile.exists()?apkFile.length():0);
  if(sf.getAvailableBytes()<remaining+200L*1024*1024){toast("المساحة الفاضية لا تكفي لملف اللعبة — فضّي مساحة الأول");return;}
  downloading=true;pauseReq=false;
  dlThread=new Thread(this::downloadLoop);dlThread.start();}
 void downloadLoop(){try{
   // اجلب رابط APK الحالي من الموقع الرسمي نفسه حتى لا يقدّم الرابط
   try{HttpURLConnection pc=(HttpURLConnection)new URL(OFFICIAL_PAGE).openConnection();pc.setConnectTimeout(10000);pc.setReadTimeout(15000);
    pc.setRequestProperty("User-Agent","Mozilla/5.0 (Android)");
    String html=new String(readAll(pc.getInputStream()),StandardCharsets.UTF_8);
    Matcher m=Pattern.compile("https?://[^\"' ]+\\.apk").matcher(html);
    if(m.find())apkUrl=m.group();
   }catch(Exception ignored){}
   long done=apkFile.exists()?apkFile.length():0;
   HttpURLConnection c=(HttpURLConnection)new URL(apkUrl).openConnection();
   c.setConnectTimeout(15000);c.setReadTimeout(30000);c.setRequestProperty("User-Agent","Mozilla/5.0 (Android)");
   if(done>0)c.setRequestProperty("Range","bytes="+done+"-");
   int code=c.getResponseCode();
   if(code==416){done=0;apkFile.delete();c.disconnect();downloading=false;runOnUiThread(()->{toast("الملف الجزئي غير صالح، اضغط التحميل للبدء من جديد");refreshStatus();});return;}
   boolean resume=(code==206);
   if(!resume)done=0;
   long total=resume?done+c.getContentLengthLong():c.getContentLengthLong();
   if(total>0)apkSize=total;
   if(done>=total&&total>0){downloading=false;runOnUiThread(this::refreshStatus);return;}
   long startedAt=System.currentTimeMillis(),startedBytes=done,lastUi=0;
   try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(apkFile,resume)){
    byte[] buf=new byte[262144];int n;
    while((n=in.read(buf))>0){out.write(buf,0,n);done+=n;
     if(pauseReq){out.flush();downloading=false;long d=done,t=total;runOnUiThread(()->{updateProgress(d,t,0);toast("اتوقف مؤقتاً — الاستكمال محفوظ ✅");});return;}
     long now=System.currentTimeMillis();
     if(now-lastUi>500){lastUi=now;long d=done,t=total;long speed=(done-startedBytes)*1000/Math.max(1,now-startedAt);
      runOnUiThread(()->updateProgress(d,t,speed));}}
   }
   downloading=false;long d=done,t=total;
   runOnUiThread(()->{updateProgress(d,t,0);
    if(t>0&&d>=t)toast("اكتمل تحميل ببجي الرسمية ✅ اضغط تثبيت اللعبة");
    else toast("انقطع التحميل — اضغط التحميل للاستكمال من نفس المكان");refreshStatus();});
  }catch(Exception e){downloading=false;runOnUiThread(()->{toast("تعذر التحميل (نت/رابط) — الجزئي محفوظ، جرّب الاستكمال");refreshStatus();});}}
 void installGame(){if(!apkFile.exists()||apkFile.length()<apkSize*0.99){toast("نزّل ملف اللعبة كاملاً الأول");return;}
  PackageInfo pi=getPackageManager().getPackageArchiveInfo(apkFile.getAbsolutePath(),0);
  if(pi==null||!GAME_PKG.equals(pi.packageName)){toast("الملف المنزّل ليس لعبة ببجي الرسمية — احذفه ونزّل من جديد");return;}
  installApk(apkFile);}
 void openGame(){Intent i=getPackageManager().getLaunchIntentForPackage(GAME_PKG);
  if(i!=null)startActivity(i);else toast("ببجي غير مثبّتة بعد");}
 void openUrl(String primary,String fallback){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(primary)));}
  catch(Exception e){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(fallback)));}catch(Exception e2){toast("تعذر الفتح");}}}
 void show(int k){content.removeAllViews();if(k==0)steps();else if(k==1)fix();else about();}
 void steps(){content.addView(tv("خطوات تحميل الداتا داخل اللعبة",22,Color.WHITE,true));
  String[][] s={{"1) نزّل وثبّت من هنا","اضغط «نزّل ببجي الرسمية» وسيب التحميل يكمل (حوالي 1.4 جيجا)، بعدين «تثبيت اللعبة» ووافق على التثبيت."},
   {"2) أول تشغيل على Wi-Fi","افتح اللعبة وانت على Wi-Fi ثابت، وسجّل دخولك. اللعبة هتنزّل مواردها الأساسية من خوادمها الرسمية — سيبها مفتوحة وما تقفلهاش أثناء التحميل."},
   {"3) نزّل الموارد كاملة","من داخل اللعبة: الإعدادات أو أيقونة التحميل (سهم لتحت) في الشاشة الرئيسية، واختار تحميل كل الموارد/الخرائط اللي بتلعبها. دي هي «الداتا الكاملة» الرسمية."},
   {"4) ما تقفلش اللعبة","أثناء تحميل الموارد خلي اللعبة في المقدمة والشاشة شغالة، ولو انقطع النت ارجع افتحها وهتكمل من مكانها غالباً."},
   {"5) مساحة كافية","الموارد الكاملة قد توصل لعدة جيجا إضافية حسب الخرائط والمحتوى، فخلي مساحة فاضية كبيرة قبل ما تبدأ."}};
  for(String[] x:s){LinearLayout c=card(Color.rgb(27,34,45));c.addView(tv(x[0],18,Color.rgb(245,197,66),true));c.addView(tv(x[1],15,Color.WHITE,false));content.addView(c);}}
 void fix(){content.addView(tv("إصلاح واستكمال",22,Color.WHITE,true));
  String[][] s={{"التحميل وقف هنا؟","اضغط «نزّل ببجي الرسمية» تاني — التحميل بيستكمل من نفس المكان، مش من الأول."},
   {"التثبيت اترفض؟","اسمح بالتثبيت من «محمّل ببجي» مرة واحدة من إعدادات أندرويد، وتأكد من المساحة الفاضية، ولو عندك نسخة قديمة بتوقيع مختلف احذفها الأول (هتخسر بياناتها المحلية)."},
   {"موارد اللعبة وقفت؟","ارجع لشاشة التحميل داخل اللعبة وكمل من هناك على Wi-Fi. ولو خربت موارد: من شاشة تسجيل الدخول في اللعبة فيه أداة إصلاح (Repair) بترجع الملفات التالفة."},
   {"اللعبة بتقفل أو بتعلّق؟","فضّي مساحة، أعد تشغيل الهاتف، وحدّث اللعبة من Google Play الرسمي. ما تنزّلش ملفات داتا من مواقع خارجية — خطر على حسابك وجهازك."}};
  for(String[] x:s){LinearLayout c=card(Color.rgb(27,34,45));c.addView(tv(x[0],18,Color.rgb(245,197,66),true));c.addView(tv(x[1],15,Color.WHITE,false));content.addView(c);}
  Button site=btn("الموقع الرسمي pubgmobile.com");site.setOnClickListener(v->openUrl("https://www.pubgmobile.com/","https://www.pubgmobile.com/"));content.addView(site);}
 void about(){content.addView(tv("حول التطبيق",22,Color.WHITE,true));
  LinearLayout c=card(Color.rgb(27,34,45));
  c.addView(tv("محمّل ببجي — الإصدار 1.0",17,Color.WHITE,true));
  c.addView(tv("ينزّل ملف PUBG Mobile الرسمي داخل التطبيق بعدّاد واستكمال من رابط الموقع الرسمي pubgmobile.com، ولا يستضيف أي ملفات للعبة ولا يوزّع نسخاً معدلة. موارد اللعبة الكاملة تنزّلها اللعبة نفسها من خوادمها الرسمية أول تشغيل، لأنه لا توجد روابط رسمية عامة لها خارج اللعبة.",15,Color.LTGRAY,false));
  c.addView(tv("صنع بواسطة محمد جمعة",15,Color.rgb(245,197,66),true));content.addView(c);
  Button up=btn("التحقق من التحديثات");up.setOnClickListener(v->new Thread(()->checkUpdate(true)).start());content.addView(up);}
 void checkUpdate(boolean manual){try{HttpURLConnection c=(HttpURLConnection)new URL("https://moalkabo.github.io/pubg-downloader/version.json").openConnection();c.setConnectTimeout(8000);
   String s=new String(readAll(c.getInputStream()),StandardCharsets.UTF_8);JSONObject j=new JSONObject(s);
   if(j.optInt("versionCode")>1){String url=j.optString("apk");runOnUiThread(()->new AlertDialog.Builder(this).setTitle("تحديث جديد "+j.optString("version")).setMessage("ينزّل ويتثبّت من داخل التطبيق بعدّاد.").setPositiveButton("حدّث الآن",(d,w)->downloadUpdate(url)).setNegativeButton("بعدين",null).show());}
   else if(manual)runOnUiThread(()->toast("أنت على أحدث نسخة ✅"));
  }catch(Exception e){if(manual)runOnUiThread(()->toast("تعذر التحقق من التحديث"));}}
 byte[] readAll(InputStream in)throws Exception{ByteArrayOutputStream o=new ByteArrayOutputStream();byte[] b=new byte[65536];int n;while((n=in.read(b))>0)o.write(b,0,n);return o.toByteArray();}
 void downloadUpdate(String url){ProgressDialog pd=new ProgressDialog(this);pd.setTitle("تحميل التحديث");pd.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);pd.setMax(100);pd.setCancelable(false);pd.show();
  new Thread(()->{try{HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();long len=c.getContentLengthLong();File f=new File(getCacheDir(),"update.apk");
   try(InputStream in=c.getInputStream();OutputStream out=new FileOutputStream(f)){byte[] b=new byte[65536];int n;long done=0;while((n=in.read(b))>0){out.write(b,0,n);done+=n;int p=len>0?(int)(done*100/len):0;String msg=p+"% — "+String.format(Locale.US,"%.1f / %.1f ميجا",done/1048576.0,len/1048576.0);runOnUiThread(()->{pd.setProgress(p);pd.setMessage(msg);});}}
   runOnUiThread(()->{pd.dismiss();installApk(f);});}catch(Exception e){runOnUiThread(()->{pd.dismiss();toast("تعذر التحميل");});}}).start();}
 void installApk(File f){if(!getPackageManager().canRequestPackageInstalls()){toast("اسمح بالتثبيت من محمّل ببجي مرة واحدة");startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())));return;}
  try{PackageInstaller pi=getPackageManager().getPackageInstaller();
   PackageInstaller.SessionParams params=new PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL);
   int sid=pi.createSession(params);PackageInstaller.Session sess=pi.openSession(sid);
   try(OutputStream out=sess.openWrite("apk",0,f.length());InputStream in=new FileInputStream(f)){byte[] b=new byte[262144];int n;while((n=in.read(b))>0)out.write(b,0,n);sess.fsync(out);}
   Intent cb=new Intent(this,InstallReceiver.class);PendingIntent pend=PendingIntent.getBroadcast(this,sid,cb,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_MUTABLE);
   sess.commit(pend.getIntentSender());sess.close();
  }catch(Exception e){toast("تعذر بدء التثبيت");}}
}
