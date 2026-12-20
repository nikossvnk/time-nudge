package io.github.nikossvnk.timenudge;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * The user's settings, kept next to the presets and history in {@link Store}'s SharedPreferences.
 * The defaults are how the app behaved before it had settings. The timer reads them when it starts,
 * so changes apply from the next timer; the appearance applies at once (Ui.apply).
 */
final class Prefs {
    static final int[] DEFAULT_QUICK = {5, 10, 15, 20, 30};
    static final int MAX_QUICK = 5;
    /** The choices offered for how long the alarm rings and when an unattended run ends, in minutes. */
    static final int[] ALARM_MINUTES = {1, 2, 3, 5, 10};
    static final int[] AUTO_END_MINUTES = {10, 15, 30, 60, 120};
    /** {@link #alarmSound} for no alarm sound. Null means the phone's default alarm sound. */
    static final String NO_SOUND = "";
    /** {@link #theme}: follow the phone's dark theme setting, or always light or dark. */
    static final int THEME_SYSTEM = 0, THEME_LIGHT = 1, THEME_DARK = 2;

    private static final String KEY_VOICE = "voice";
    private static final String KEY_VIBRATE = "vibrate";
    private static final String KEY_LOUDER = "louder";
    private static final String KEY_ALARM_SOUND = "alarm_sound";
    private static final String KEY_ALARM_MINUTES = "alarm_minutes";
    private static final String KEY_OVERTIME_VOICE = "overtime_voice";
    private static final String KEY_AUTO_END_MINUTES = "auto_end_minutes";
    private static final String KEY_QUICK = "quick";
    private static final String KEY_THEME = "theme";
    private static final String KEY_DYNAMIC_COLORS = "dynamic_colors";

    /** Says the time left at each checkpoint. Beeps and vibration don't depend on it. */
    boolean voice = true;
    boolean vibrate = true;
    /** Turns the alarm volume up as time runs out (and back afterwards). Off: leaves it alone. */
    boolean louder = true;
    /** A ringtone URI, {@link #NO_SOUND}, or null for the phone's default alarm sound. */
    String alarmSound;
    /** How long past zero the looping alarm sound plays before stopping by itself. */
    int alarmMinutes = 2;
    /** "N minutes over" reminders once time is up. */
    boolean overtimeVoice = true;
    /** If nobody taps Done by this much overtime, the run ends and is logged as unconfirmed. */
    int autoEndMinutes = 30;
    /** The quick-pick buttons under the minutes field. */
    int[] quick = DEFAULT_QUICK;
    /** Light or dark: {@link #THEME_SYSTEM}, {@link #THEME_LIGHT} or {@link #THEME_DARK}. */
    int theme = THEME_SYSTEM;
    /** Colors from the phone's palette (Material You). Only exists on Android 12+. */
    boolean dynamicColors = true;

    static Prefs load(Context c) {
        SharedPreferences p = Store.prefs(c);
        Prefs s = new Prefs();
        s.voice = p.getBoolean(KEY_VOICE, s.voice);
        s.vibrate = p.getBoolean(KEY_VIBRATE, s.vibrate);
        s.louder = p.getBoolean(KEY_LOUDER, s.louder);
        s.alarmSound = p.getString(KEY_ALARM_SOUND, null);
        s.alarmMinutes = p.getInt(KEY_ALARM_MINUTES, s.alarmMinutes);
        s.overtimeVoice = p.getBoolean(KEY_OVERTIME_VOICE, s.overtimeVoice);
        s.autoEndMinutes = p.getInt(KEY_AUTO_END_MINUTES, s.autoEndMinutes);
        int[] quick = parseQuick(p.getString(KEY_QUICK, ""));
        if (quick != null) s.quick = quick;
        s.theme = p.getInt(KEY_THEME, s.theme);
        s.dynamicColors = p.getBoolean(KEY_DYNAMIC_COLORS, s.dynamicColors);
        return s;
    }

    void save(Context c) {
        SharedPreferences.Editor e = Store.prefs(c).edit()
                .putBoolean(KEY_VOICE, voice)
                .putBoolean(KEY_VIBRATE, vibrate)
                .putBoolean(KEY_LOUDER, louder)
                .putInt(KEY_ALARM_MINUTES, alarmMinutes)
                .putBoolean(KEY_OVERTIME_VOICE, overtimeVoice)
                .putInt(KEY_AUTO_END_MINUTES, autoEndMinutes)
                .putString(KEY_QUICK, quickText(quick))
                .putInt(KEY_THEME, theme)
                .putBoolean(KEY_DYNAMIC_COLORS, dynamicColors);
        if (alarmSound == null) e.remove(KEY_ALARM_SOUND); else e.putString(KEY_ALARM_SOUND, alarmSound);
        e.apply();
    }

    /**
     * "5, 10, 20" (commas or spaces between) as minutes, or null unless it's 1 to 5 whole numbers
     * from 1 to 600, the range the minutes field takes.
     */
    static int[] parseQuick(String text) {
        String[] parts = text.trim().split("[,\\s]+");
        if (parts.length > MAX_QUICK || parts[0].isEmpty()) return null;
        int[] out = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            try {
                out[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException e) {
                return null;
            }
            if (out[i] < 1 || out[i] > 600) return null;
        }
        return out;
    }

    static String quickText(int[] quick) {
        StringBuilder sb = new StringBuilder();
        for (int m : quick) sb.append(sb.length() == 0 ? "" : ", ").append(m);
        return sb.toString();
    }
}
