package local.vlad.dotcall;
import android.app.*;
import android.os.Handler;
import android.view.accessibility.*;
public final class LaunchTest {
    static final CallService service = new CallService();
    static void scenario(String name,String label,String pkg,int top,boolean locked,boolean fallback,int expected) {
        AccessibilityNodeInfo root=new AccessibilityNodeInfo(), title=new AccessibilityNodeInfo(), button=new AccessibilityNodeInfo();
        root.kids=new AccessibilityNodeInfo[]{title,button};
        title.text=name;
        button.desc=label;
        button.top=top;
        root.pkg=pkg;
        CallService.screen=root;
        AccessibilityNodeInfo.clicks=0;
        KeyguardManager.locked=locked;
        Activity.reject=fallback;
        new Launch().onCreate(null);
        assert Activity.last.pkg.equals("com.openai.chatgpt");
        if (fallback) assert Activity.last.action.equals("fallback");
        else {
            assert Activity.last.action.equals("android.intent.action.VIEW");
            assert Activity.last.flags==0x10000000;
            assert Activity.last.uri.url.equals("https://chatgpt.com/dots");
        }
        service.onAccessibilityEvent(new AccessibilityEvent());
        Handler.run();
        service.onAccessibilityEvent(new AccessibilityEvent());
        Handler.run();
        assert AccessibilityNodeInfo.clicks==expected : name+" "+label;
    }
    public static void main(String[] args) {
        String pkg="com.openai.chatgpt";
        service.onServiceConnected();
        scenario("Nova","Call",pkg,28,false,false,1);
        scenario("Nova","Позвонить",pkg,28,false,false,1);
        scenario("Other","Call",pkg,28,false,false,0);
        scenario("Nova","Call","other.app",28,false,false,0);
        scenario("Nova","Call",pkg,400,false,false,0);
        scenario("Nova","End call",pkg,28,false,false,0);
        scenario("Nova","Call",pkg,28,true,false,0);
        scenario("Nova","Call",pkg,28,false,true,0);
        System.out.println("8 simulated launcher scenarios passed");
    }
}
