"""Generate a minimal JVM Android test double. Never packaged in the APK."""
from pathlib import Path
import sys
root=Path(sys.argv[1])
def stub(name,body):
    package, simple=name.rsplit('.',1)
    file=root/(name.replace('.','/')+'.java')
    file.parent.mkdir(exist_ok=True, parents=True)
    file.write_text('package '+package+'; '+("public interface " if simple=="SharedPreferences" else "public class ")+simple+' '+body)
stub('android.net.Uri','{ public String url; public static Uri parse(String s){Uri u=new Uri();u.url=s;return u;} }')
stub('android.content.Intent','''{
 public static final String ACTION_VIEW="android.intent.action.VIEW";
 public static final int FLAG_ACTIVITY_NEW_TASK=0x10000000;
 public String action,pkg; public android.net.Uri uri; public int flags;
 public Intent(String s){action=s;}
 public Intent(String s,android.net.Uri u){this(s);uri=u;}
 public Intent setPackage(String p){pkg=p;return this;}
 public Intent addFlags(int f){flags|=f;return this;}
}''')
stub('android.content.Context','''{
 public static final int MODE_PRIVATE=0;
 public android.content.SharedPreferences getSharedPreferences(String n,int mode){return new SharedPreferences(){};}
 public android.content.pm.PackageManager getPackageManager(){return new android.content.pm.PackageManager();}
 public Object getSystemService(Class<?> k){return new android.app.KeyguardManager();}
 public android.content.res.Resources getResources(){return new android.content.res.Resources();}
}''')
stub('android.content.SharedPreferences','{ public interface Editor{} public default String getString(String k,String d){return "Nova";} }')
stub('android.content.res.Resources','{ public android.util.DisplayMetrics getDisplayMetrics(){return new android.util.DisplayMetrics();} public float density=1; }')
stub('android.content.pm.PackageManager','{ public android.content.Intent getLaunchIntentForPackage(String p){return new android.content.Intent("fallback").setPackage(p);} }')
stub('android.content.ActivityNotFoundException','extends RuntimeException {}')
stub('android.app.KeyguardManager','{ public static boolean locked; public boolean isDeviceLocked(){return locked;} }')
stub('android.app.Activity','''extends android.content.Context {
 public static android.content.Intent last; public static boolean reject;
 public void onCreate(android.os.Bundle b){}
 public void startActivity(android.content.Intent i){if(reject && i.uri!=null)throw new android.content.ActivityNotFoundException();last=i;}
 public void finish(){}
 public void setContentView(Object o){}
}''')
stub('android.os.Bundle','{}')
stub('android.os.Looper','{ public static Looper getMainLooper(){return null;} }')
stub('android.os.SystemClock','{ public static long now; public static long elapsedRealtime(){return now;} }')
stub('android.os.Handler','''{ public Handler(Looper l){}
 static Runnable task; static long delay;
 public void removeCallbacks(Runnable r){task=null;}
 public boolean postDelayed(Runnable r,long ms){task=r;delay=ms;return true;}
 public static void run(){while(task!=null){Runnable r=task; task=null;SystemClock.now+=delay;r.run();}}
}''')
stub('android.widget.Toast','{ public static final int LENGTH_LONG=1,LENGTH_SHORT=0; public static Toast makeText(android.content.Context o,CharSequence s,int i){return new Toast();} public void show(){} }')
stub('android.graphics.Rect','''{public int top,bottom,left,right;
 public int width(){return right-left;} public int height(){return bottom-top;}
 public boolean contains(Rect r){return r.top>=top && r.bottom<=bottom && r.left>=left && r.right<=right;}
 public boolean isEmpty(){return width()<=0 || height()<=0;}
 public String toShortString(){return ""+left+"/"+top;}
}''')
stub('android.view.accessibility.AccessibilityEvent','{public CharSequence getPackageName(){return "com.openai.chatgpt";}}')
stub('android.view.accessibility.AccessibilityNodeInfo','''{
 public static final int ACTION_CLICK=16; public static int clicks;
 public String pkg="com.openai.chatgpt",text="",desc=""; public int top;
 public AccessibilityNodeInfo[] kids={};
 public CharSequence getPackageName(){return pkg;}
 public void getBoundsInScreen(android.graphics.Rect r){r.top=top;r.bottom=kids.length>0?800:top+48;r.right=kids.length>0?400:48;}
 public boolean isVisibleToUser(){return true;} public boolean isEnabled(){return true;}
 public boolean isClickable(){return !desc.isEmpty();} public boolean isEditable(){return false;}
 public CharSequence getContentDescription(){return desc;} public CharSequence getText(){return text;}
 public int getWindowId(){return 1;} public int getChildCount(){return kids.length;}
 public AccessibilityNodeInfo getChild(int i){return kids[i];} public void recycle(){}
 public boolean performAction(int action){assert action==16; clicks++;return true;}
}''')
stub('android.accessibilityservice.AccessibilityService','''extends android.content.Context {
 public static android.view.accessibility.AccessibilityNodeInfo screen;
 public android.view.accessibility.AccessibilityNodeInfo getRootInActiveWindow(){return screen;}
 public void onDestroy(){} public void onInterrupt(){} public void onServiceConnected(){}
 public void onAccessibilityEvent(android.view.accessibility.AccessibilityEvent e){}
}''')
for widget in ['TextView','LinearLayout','EditText','Button','ScrollView']:
    stub('android.widget.'+widget,'extends android.view.View { public '+widget+'(Object o){} }')
stub('android.provider.Settings','{}')
stub('android.view.View','{public interface OnClickListener{void onClick(View v);} }')
stub('android.util.DisplayMetrics','{public float density=1;}')
