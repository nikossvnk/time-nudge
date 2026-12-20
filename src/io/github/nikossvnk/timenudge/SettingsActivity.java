package io.github.nikossvnk.timenudge;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

/** Settings: how the timer sounds, what happens once time is up, and the quick-pick buttons. */
public class SettingsActivity extends Activity {
    private static final int PICK_SOUND = 1;
    /** The phone's default alarm sound, as the sound picker names it. */
    private static final Uri DEFAULT_ALARM = android.provider.Settings.System.DEFAULT_ALARM_ALERT_URI;

    private static final String[] THEME_NAMES = {"System default", "Light", "Dark"};

    private Prefs prefs;
    private LinearLayout col;
    /** The look the screen was built with (Ui.look). */
    private int look;

    @Override
    protected void onCreate(Bundle state) {
        look = Ui.apply(this);
        super.onCreate(state);
        prefs = Prefs.load(this);
        int pad = Ui.dp(this, 20);
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.BG);
        col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(pad, Ui.dp(this, 8), pad, pad);
        scroll.addView(col);
        render();
        Ui.keepClearOfSystemBars(scroll);
        setContentView(scroll);
        Ui.paintBars(this);
    }

    /** Builds the screen again in the new colors once the appearance changed (here, or the phone's). */
    private void restyleIfChanged() {
        if (Ui.look(this) != look) recreate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        restyleIfChanged();
    }

    /** Builds the page from the current settings (again after each change, to show the new values). */
    private void render() {
        col.removeAllViews();

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView back = Ui.text(this, "←", 26, Ui.TEXT);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setBackground(Ui.touchFeedback(this, true));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        top.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 48), Ui.dp(this, 48)));
        TextView title = Ui.text(this, "Settings", 26, Ui.TEXT);
        title.setPadding(Ui.dp(this, 8), 0, 0, 0);
        top.addView(title);
        col.addView(top);

        header("Announcements");
        toggle("Spoken announcements", "Says how much time is left. Beeps and vibration still happen.",
                prefs.voice, new Toggle() {
                    @Override
                    public void set(boolean on) {
                        prefs.voice = on;
                    }
                });
        toggle("Vibrate", "Buzzes with each announcement.", prefs.vibrate, new Toggle() {
            @Override
            public void set(boolean on) {
                prefs.vibrate = on;
            }
        });
        toggle("Get louder as time runs out",
                "Turns the alarm volume up toward full, then back to yours at the end. Off: keeps your alarm volume.",
                prefs.louder, new Toggle() {
                    @Override
                    public void set(boolean on) {
                        prefs.louder = on;
                    }
                });

        header("When time's up");
        value("Alarm sound", null, soundName(), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pickSound();
            }
        });
        value("Alarm rings for", "Then it stops by itself.", prefs.alarmMinutes + " min",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        choose("Alarm rings for", Prefs.ALARM_MINUTES, prefs.alarmMinutes, new Choice() {
                            @Override
                            public void set(int minutes) {
                                prefs.alarmMinutes = minutes;
                            }
                        });
                    }
                });
        toggle("Overtime reminders", "Says \"N minutes over\" every minute up to 10, then every 5.",
                prefs.overtimeVoice, new Toggle() {
                    @Override
                    public void set(boolean on) {
                        prefs.overtimeVoice = on;
                    }
                });
        value("End the run after", "If nobody taps Done. It's logged with a \"?\".",
                prefs.autoEndMinutes + " min over", new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        choose("End the run after", Prefs.AUTO_END_MINUTES, prefs.autoEndMinutes, new Choice() {
                            @Override
                            public void set(int minutes) {
                                prefs.autoEndMinutes = minutes;
                            }
                        });
                    }
                });

        header("Home screen");
        value("Quick-pick buttons", "Up to " + Prefs.MAX_QUICK + " under the minutes field.",
                Prefs.quickText(prefs.quick).replace(", ", " · "), new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        editQuick();
                    }
                });

        header("Appearance");
        value("Theme", null, THEME_NAMES[prefs.theme], new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                chooseTheme();
            }
        });
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            toggle("Dynamic colors", "Takes the app's colors from your wallpaper and the phone's theme.",
                    prefs.dynamicColors, new Toggle() {
                        @Override
                        public void set(boolean on) {
                            prefs.dynamicColors = on;
                        }
                    });
        }

        TextView note = Ui.text(this, "Sound and announcement changes apply from the next timer you start.", 14, Ui.MUTED);
        note.setPadding(0, Ui.dp(this, 28), 0, 0);
        col.addView(note);
    }

    private interface Toggle {
        void set(boolean on);
    }

    private interface Choice {
        void set(int minutes);
    }

    private void header(String s) {
        TextView t = Ui.text(this, s, 20, Ui.ACCENT);
        t.setPadding(0, Ui.dp(this, 24), 0, Ui.dp(this, 4));
        col.addView(t);
    }

    /** A row with a title, an optional line of explanation under it, and a control on the right. */
    private LinearLayout row(String title, String detail, View control) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(Ui.dp(this, 56));
        row.setPadding(0, Ui.dp(this, 10), 0, Ui.dp(this, 10));
        row.setBackground(Ui.touchFeedback(this, false));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(Ui.text(this, title, 18, Ui.TEXT));
        if (detail != null) texts.addView(Ui.text(this, detail, 14, Ui.MUTED));
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = Ui.dp(this, 16);
        row.addView(control, lp);
        col.addView(row);
        return row;
    }

    /** An on/off row: tapping anywhere on it flips the switch and saves. */
    private void toggle(String title, String detail, boolean on, final Toggle toggle) {
        final Switch sw = new Switch(this);
        sw.setChecked(on);
        sw.setClickable(false);
        sw.setFocusable(false);
        row(title, detail, sw).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sw.toggle();
                toggle.set(sw.isChecked());
                prefs.save(SettingsActivity.this);
                restyleIfChanged();
            }
        });
    }

    /** A row showing its current value on the right; tapping it opens a way to change it. */
    private void value(String title, String detail, String value, View.OnClickListener onClick) {
        TextView v = Ui.text(this, value, 16, Ui.ACCENT);
        v.setTypeface(Typeface.DEFAULT_BOLD);
        v.setGravity(Gravity.END);
        row(title, detail, v).setOnClickListener(onClick);
    }

    private void choose(String title, final int[] minutes, int current, final Choice choice) {
        String[] labels = new String[minutes.length];
        int checked = -1;
        for (int i = 0; i < minutes.length; i++) {
            labels[i] = minutes[i] + " min";
            if (minutes[i] == current) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setSingleChoiceItems(labels, checked, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        choice.set(minutes[which]);
                        prefs.save(SettingsActivity.this);
                        d.dismiss();
                        render();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void chooseTheme() {
        new AlertDialog.Builder(this)
                .setTitle("Theme")
                .setSingleChoiceItems(THEME_NAMES, prefs.theme, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        prefs.theme = which;
                        prefs.save(SettingsActivity.this);
                        d.dismiss();
                        render();
                        restyleIfChanged();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void editQuick() {
        final EditText field = new EditText(this);
        field.setText(Prefs.quickText(prefs.quick));
        // The phone keypad has digits, comma and space; the number one has no comma.
        field.setInputType(InputType.TYPE_CLASS_PHONE);
        field.setSelection(field.length());
        LinearLayout box = new LinearLayout(this);
        int pad = Ui.dp(this, 20);
        box.setPadding(pad, Ui.dp(this, 8), pad, 0);
        box.addView(field, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Quick-pick minutes")
                .setMessage("Up to " + Prefs.MAX_QUICK + " numbers from 1 to 600, separated by commas.")
                .setView(box)
                .setPositiveButton("Save", null)
                .setNeutralButton("Default", null)
                .setNegativeButton("Cancel", null)
                .show();
        // Set here rather than on the builder so a wrong entry keeps the dialog open.
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int[] quick = Prefs.parseQuick(field.getText().toString());
                if (quick == null) {
                    field.setError("Up to " + Prefs.MAX_QUICK + " numbers from 1 to 600, like 5, 10, 15");
                    return;
                }
                prefs.quick = quick;
                prefs.save(SettingsActivity.this);
                dialog.dismiss();
                render();
            }
        });
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                field.setText(Prefs.quickText(Prefs.DEFAULT_QUICK));
                field.setSelection(field.length());
                field.setError(null);
            }
        });
    }

    /** Android's own sound picker, with the alarm sounds, "Default" and "None". */
    private void pickSound() {
        Uri current = prefs.alarmSound == null ? DEFAULT_ALARM
                : Prefs.NO_SOUND.equals(prefs.alarmSound) ? null : Uri.parse(prefs.alarmSound);
        Intent i = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Alarm sound")
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, DEFAULT_ALARM)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                .putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, current);
        try {
            startActivityForResult(i, PICK_SOUND);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "This phone has no sound picker", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_SOUND || result != RESULT_OK || data == null) return;
        Uri picked = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
        // "Default" is stored as unset, so it follows the phone's alarm sound if that changes.
        prefs.alarmSound = picked == null ? Prefs.NO_SOUND : DEFAULT_ALARM.equals(picked) ? null : picked.toString();
        prefs.save(this);
        render();
    }

    private String soundName() {
        if (Prefs.NO_SOUND.equals(prefs.alarmSound)) return "None";
        Uri uri = prefs.alarmSound == null ? DEFAULT_ALARM : Uri.parse(prefs.alarmSound);
        try {
            Ringtone r = RingtoneManager.getRingtone(this, uri);
            String name = r != null ? r.getTitle(this) : null;
            if (name != null && !name.isEmpty()) return name;
        } catch (RuntimeException ignored) {
            // A sound that's gone, or one the app may not read: fall back to a generic name.
        }
        return prefs.alarmSound == null ? "Default" : "Chosen sound";
    }
}
