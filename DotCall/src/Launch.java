package local.vlad.dotcall;

import android.app.*;
import android.content.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public final class Launch extends Activity {
    static final String PKG = "com.openai.chatgpt";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        CallService.cancel();
        SharedPreferences prefs = getSharedPreferences("setup", MODE_PRIVATE);
        String name = prefs.getString("name", "");
        if (!name.isEmpty() && CallService.ready()) {
            open(name);
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int margin = (int)(20 * getResources().getDisplayMetrics().density);
        box.setPadding(margin,margin,margin,margin);
        TextView title = new TextView(this);
        title.setText("Dot Call · Setup");
        title.setTextSize(25);
        box.addView(title);
        TextView info = new TextView(this);
        info.setText("Enter the exact, unique name at the top of your Dot conversation. Only this name is stored locally.\n\nAfter you enable Dot Call in Accessibility, each launch can start a call and activate ChatGPT’s microphone. Other apps can also launch this icon. Android grants broad screen access. This service checks ChatGPT’s header for up to 8 seconds and tries one call button tap. It never records or sends screen data. Disable the service here to stop or change the name.\n\nReturn to Home and launch Dot Call again after setup.");
        box.addView(info);
        EditText field = new EditText(this);
        field.setHint("Exact Dot name");
        field.setSingleLine();
        field.setText(name);
        box.addView(field);
        Button enable = new Button(this);
        enable.setText("Save name and open Accessibility");
        enable.setOnClickListener(v -> {
            String value = field.getText().toString().trim();
            if (!Gate.valid(value)) {
                field.setError("Enter a unique Dot name, 2–60 characters");
                return;
            }
            prefs.edit().putString("name",value).apply();
            try { startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); }
            catch (ActivityNotFoundException e) { toast("Open Accessibility in Android Settings."); }
            finish();
        });
        box.addView(enable);
        Button manual = new Button(this);
        manual.setText("Open Dot without calling");
        manual.setOnClickListener(v -> open(null));
        box.addView(manual);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    private void open(String name) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://chatgpt.com/dots"))
                    .setPackage(PKG).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            if (name != null) CallService.arm(name);
        } catch (ActivityNotFoundException | SecurityException e) {
            try {
                Intent fallback = getPackageManager().getLaunchIntentForPackage(PKG);
                if (fallback != null) startActivity(fallback);
                else toast("Install or enable ChatGPT.");
            } catch (ActivityNotFoundException | SecurityException ignored) {
                toast("Cannot open ChatGPT.");
            }
        }
        finish();
    }

    private void toast(String s) { Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
