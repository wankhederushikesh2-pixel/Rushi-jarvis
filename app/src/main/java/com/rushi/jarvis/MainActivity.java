package com.rushi.jarvis;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.speech.RecognizerIntent;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state != null) return;
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Bolo bhai");
        try {
            startActivityForResult(i, 1);
        } catch (Exception e) {
            say("Google voice typing nahi mila");
            finish();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (res == RESULT_OK && data != null) {
            ArrayList<String> r = data.getStringArrayListExtra(
                    RecognizerIntent.EXTRA_RESULTS);
            if (r != null && !r.isEmpty()) run(r.get(0).toLowerCase());
        }
        finish();
    }

    private void run(String text) {
        try {
            if (text.contains("alarm")) {
                Matcher m = Pattern.compile("(\\d{1,2})").matcher(text);
                Intent a = new Intent(AlarmClock.ACTION_SET_ALARM);
                if (m.find()) {
                    int hour = Integer.parseInt(m.group(1));
                    if (text.contains("p.m") || text.contains("pm")) hour = hour % 12 + 12;
                    a.putExtra(AlarmClock.EXTRA_HOUR, hour);
                    a.putExtra(AlarmClock.EXTRA_MINUTES, 0);
                }
                startActivity(a);
                return;
            }
            String digits = text.replaceAll("[^0-9]", "");
            if (text.contains("call") && digits.length() >= 3) {
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + digits)));
                return;
            }
            String name = text.replaceAll("\\b(open|kholo|karo|chalu)\\b", "").trim();
            PackageManager pm = getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            for (ResolveInfo app : pm.queryIntentActivities(q, 0)) {
                String label = app.loadLabel(pm).toString().toLowerCase();
                if (!name.isEmpty() && label.contains(name)) {
                    startActivity(pm.getLaunchIntentForPackage(app.activityInfo.packageName));
                    return;
                }
            }
            say("Samajh nahi aaya: " + text);
        } catch (Exception e) {
            say("Yeh nahi ho paya");
        }
    }

    private void say(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }
}
