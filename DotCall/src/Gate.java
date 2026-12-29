package local.vlad.dotcall;

import java.util.Locale;

final class Gate {
    static final int LIMIT = 8000;
    private boolean consumed;
    private String previous;
    private long since;
    static boolean valid(String name) {
        return name.length() >= 2 && name.length() <= 60
            && !name.toLowerCase(Locale.ROOT).matches("chatgpt|openai|home|call|звонок|главная");
    }
    static boolean call(String label, String name) {
        String s = label.trim().toLowerCase(Locale.ROOT);
        String n = name.toLowerCase(Locale.ROOT);
        return s.matches("call|call dot|call your dot|call my dot|start call|start a call|start voice call|voice call|позвонить|звонок|начать звонок|голосовой вызов|позвонить доту|pozovi|poziv|позови|позив")
            || s.equals("call "+n) || s.equals("позвонить "+n) || s.equals("pozovi "+n);
    }
    boolean take(long elapsed, boolean matched, int candidates, String key) {
        if (consumed || elapsed >= LIMIT) return false;
        if (!matched || candidates != 1 || elapsed < 500) {
            previous = null;
            return false;
        }
        if (!key.equals(previous)) {
            previous = key;
            since = elapsed;
            return false;
        }
        if (elapsed - since < 250) return false;
        consumed = true;
        return true;
    }
}
