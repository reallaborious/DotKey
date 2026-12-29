package local.vlad.dotcall;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.graphics.Rect;
import android.os.*;
import android.view.accessibility.*;
import android.widget.Toast;
import java.util.*;

public final class CallService extends AccessibilityService {
    // All calls run on the main thread in this app's single process.
    private static CallService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Gate gate;
    private long start;
    private String name;
    private boolean seen;
    private final Runnable poll = this::check;
    static boolean ready() { return instance != null; }
    static void cancel() { if (ready()) instance.stop(); }
    static void arm(String name) {
        if (!ready()) return;
        instance.stop();
        instance.name = name;
        instance.start = SystemClock.elapsedRealtime();
        instance.gate = new Gate();
        instance.handler.postDelayed(instance.poll, 550);
    }
    private void stop() {
        handler.removeCallbacks(poll);
        gate = null;
        name = null;
        seen = false;
    }
    @Override protected void onServiceConnected() { instance = this; }
    @Override public void onDestroy() {
        stop();
        if (instance == this) instance = null;
        super.onDestroy();
    }
    @Override public void onInterrupt() { stop(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        if (gate != null && Launch.PKG.contentEquals(String.valueOf(e.getPackageName()))) seen = true;
    }
    private void manual() {
        stop();
        Toast.makeText(this,"If needed, tap the phone icon in Dot.",Toast.LENGTH_SHORT).show();
    }
    private void check() {
        if (gate == null) return;
        long age = SystemClock.elapsedRealtime()-start;
        if (getSystemService(KeyguardManager.class).isDeviceLocked()) { stop(); return; }
        if (age >= Gate.LIMIT) { manual(); return; }
        if (seen) {
            AccessibilityNodeInfo root = getRootInActiveWindow();
            if (root == null || !Launch.PKG.equals(String.valueOf(root.getPackageName()))) {
                if (root != null) root.recycle();
                stop();
                return;
            }
            Header h = new Header();
            try {
                root.getBoundsInScreen(h.window);
                h.visit(root,null,0);
                if (h.incomplete) { manual(); return; }
                if (gate.take(age,h.title,h.targets.size(),h.key)) {
                    AccessibilityNodeInfo button = h.targets.get(0);
                    boolean timely = SystemClock.elapsedRealtime()-start < Gate.LIMIT;
                    stop(); // Never retry, including after a rejected click.
                    if (!timely || !button.isVisibleToUser() || !button.isEnabled()
                            || !button.performAction(AccessibilityNodeInfo.ACTION_CLICK)) manual();
                    return;
                }
            } catch (IllegalStateException stale) { manual(); return; }
            finally { for (AccessibilityNodeInfo node : h.nodes) node.recycle(); }
        }
        handler.postDelayed(poll,160);
    }
    private final class Header {
        final Rect window = new Rect();
        final List<AccessibilityNodeInfo> nodes = new ArrayList<>(), targets = new ArrayList<>();
        boolean title, incomplete;
        String key = "";
        void visit(AccessibilityNodeInfo node, AccessibilityNodeInfo parent, int depth) {
            nodes.add(node);
            if (depth > 35 || nodes.size()>180) { incomplete = true; return; }
            if (!Launch.PKG.equals(String.valueOf(node.getPackageName()))) return;
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            int band = Math.min(window.height()/4, Math.round(120*getResources().getDisplayMetrics().density));
            if (r.top >= window.top+band || r.bottom <= window.top) return;
            boolean header = node.isVisibleToUser() && !r.isEmpty() && window.contains(r)
                    && r.bottom <= window.top+band && !node.isEditable();
            if (header) {
                String desc = Objects.toString(node.getContentDescription(),"").trim();
                String text = Objects.toString(node.getText(),"").trim();
                if (name.equalsIgnoreCase(text) || name.equalsIgnoreCase(desc)) title = true;
                if (node.isClickable() && node.isEnabled() && r.width() <= window.width()/3) parent = node;
                else if (node.isClickable()) parent = null;
                if (parent != null && Gate.call(desc.isEmpty()?text:desc,name)
                        && !targets.contains(parent)) {
                    targets.add(parent);
                    key = node.getWindowId()+"/"+r.toShortString()+"/"+desc;
                }
            }
            for (int i=0; !incomplete && i<node.getChildCount(); i++) {
                AccessibilityNodeInfo child = node.getChild(i);
                if (child != null) visit(child,parent,depth+1);
            }
        }
    }
}
