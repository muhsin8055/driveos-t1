package com.musifolio.driveost1;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private static final String DUA =
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ فِي سَفَرِي هَٰذَا الْبِرَّ وَالتَّقْوَىٰ، "
                    + "وَمِنَ الْعَمَلِ مَا تَرْضَىٰ، اللَّهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هَٰذَا "
                    + "وَاطْوِ عَنَّا بُعْدَهُ";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView clockView, dateView, trackView, artistView;
    private ImageView playBtn;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean duaPlayedThisStart = false;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            updateClock();
            updateNowPlaying();
            handler.postDelayed(this, 5000);
        }
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(buildHome());
        initTts();
    }

    @Override protected void onResume() {
        super.onResume();
        Ui.immersive(this);
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    @Override protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    @Override protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    /** Back does nothing on the home screen. */
    @Override public void onBackPressed() { /* launcher home */ }

    // ------------------------------------------------------------------ UI
    private View buildHome() {
        int accent = Ui.accent(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 20), Ui.dp(this, 12), Ui.dp(this, 20), Ui.dp(this, 12));

        root.addView(topBar(accent));

        LinearLayout mid = new LinearLayout(this);
        mid.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams midLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        midLp.topMargin = Ui.dp(this, 10);
        root.addView(mid, midLp);

        mid.addView(navCard(accent), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1.05f));
        mid.addView(centreColumn(accent), weighted(1.7f, 14));
        mid.addView(musicCard(accent), weighted(1.05f, 14));

        root.addView(dock(accent));
        return root;
    }

    private LinearLayout.LayoutParams weighted(float w, int leftMarginDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, w);
        lp.leftMargin = Ui.dp(this, leftMarginDp);
        return lp;
    }

    private View topBar(int accent) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout clockCol = new LinearLayout(this);
        clockCol.setOrientation(LinearLayout.VERTICAL);
        clockView = Ui.text(this, "--:--", 30, Ui.IVORY, R.font.poppins_semibold);
        dateView = Ui.text(this, "", 12, Ui.MUTED, R.font.poppins_regular);
        clockCol.addView(clockView);
        clockCol.addView(dateView);
        bar.addView(clockCol);

        TextView weather = Ui.text(this, "Riyadh · Clear", 15, accent, R.font.poppins_medium);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.leftMargin = Ui.dp(this, 28);
        bar.addView(weather, wlp);

        View spacer = new View(this);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1f));

        TextView brand = Ui.text(this, "DRIVEOS  T1", 14, accent, R.font.poppins_semibold);
        brand.setLetterSpacing(0.18f);
        bar.addView(brand);
        return bar;
    }

    private View navCard(int accent) {
        FrameLayout card = new FrameLayout(this);
        card.setBackground(Ui.card(this, Ui.CARD, Color.argb(90, 86, 222, 138)));
        card.setClipToOutline(true);

        ImageView map = new ImageView(this);
        map.setImageResource(R.drawable.map_card);
        map.setScaleType(ImageView.ScaleType.CENTER_CROP);
        map.setAlpha(0.85f);
        card.addView(map, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        labels.addView(Ui.text(this, "Navigation", 16, Ui.IVORY, R.font.poppins_semibold));
        View vSpacer = new View(this);
        labels.addView(vSpacer, new LinearLayout.LayoutParams(1, 0, 1f));
        labels.addView(Ui.text(this, "Riyadh", 20, Ui.IVORY, R.font.poppins_semibold));
        labels.addView(Ui.text(this, "Tap to open Maps", 12, accent, R.font.poppins_regular));
        card.addView(labels, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        card.setOnClickListener(v -> openMaps());
        return card;
    }

    private View centreColumn(int accent) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        FrameLayout carWrap = new FrameLayout(this);
        ImageView car = new ImageView(this);
        car.setImageResource(R.drawable.car_t1);
        car.setScaleType(ImageView.ScaleType.FIT_CENTER);
        carWrap.addView(car, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView badge = Ui.text(this, "JETOUR  T1", 15, Ui.IVORY, R.font.poppins_semibold);
        badge.setLetterSpacing(0.22f);
        badge.setPadding(Ui.dp(this, 16), Ui.dp(this, 6), Ui.dp(this, 16), Ui.dp(this, 6));
        badge.setBackground(Ui.card(this, Color.argb(160, 22, 22, 26), accent));
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        blp.bottomMargin = Ui.dp(this, 4);
        carWrap.addView(badge, blp);
        col.addView(carWrap, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        col.addView(duaCard(accent));
        return col;
    }

    private View duaCard(int accent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(Ui.card(this, Ui.CARD, Color.argb(90, 86, 222, 138)));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 10), Ui.dp(this, 16), Ui.dp(this, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);

        ImageView play = iconButton(R.drawable.ic_play, accent, 52);
        play.setOnClickListener(v -> speakDua());
        card.addView(play);

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_HORIZONTAL);
        TextView arabic = Ui.text(this,
                "اللَّهُمَّ إِنِّي أَسْأَلُكَ فِي سَفَرِي هَٰذَا الْبِرَّ وَالتَّقْوَىٰ",
                17, Ui.IVORY, R.font.poppins_regular);
        arabic.setGravity(Gravity.CENTER);
        TextView sub = Ui.text(this, "TRAVEL DUA · May Allah bless your journey",
                10, accent, R.font.poppins_medium);
        sub.setGravity(Gravity.CENTER);
        sub.setLetterSpacing(0.14f);
        texts.addView(arabic);
        texts.addView(sub);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = Ui.dp(this, 12);
        card.addView(texts, tlp);
        return card;
    }

    private View musicCard(int accent) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Ui.card(this, Ui.CARD, Color.argb(90, 86, 222, 138)));
        card.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));

        TextView head = Ui.text(this, "Now Playing", 13, Ui.MUTED, R.font.poppins_medium);
        head.setLetterSpacing(0.12f);
        card.addView(head);

        ImageView album = new ImageView(this);
        album.setImageResource(R.drawable.album_card);
        album.setScaleType(ImageView.ScaleType.CENTER_CROP);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        alp.topMargin = Ui.dp(this, 10);
        alp.bottomMargin = Ui.dp(this, 10);
        card.addView(album, alp);
        album.setOnClickListener(v -> openMusic());

        trackView = Ui.text(this, "No music playing", 17, Ui.IVORY, R.font.poppins_semibold);
        trackView.setSingleLine(true);
        artistView = Ui.text(this, "Tap album to open music", 12, Ui.MUTED, R.font.poppins_regular);
        artistView.setSingleLine(true);
        card.addView(trackView);
        card.addView(artistView);

        LinearLayout controls = new LinearLayout(this);
        controls.setOrientation(LinearLayout.HORIZONTAL);
        controls.setGravity(Gravity.CENTER);
        controls.setPadding(0, Ui.dp(this, 8), 0, 0);
        ImageView prev = iconButton(R.drawable.ic_prev, Ui.IVORY, 48);
        prev.setOnClickListener(v -> mediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS));
        playBtn = iconButton(R.drawable.ic_play, accent, 62);
        playBtn.setOnClickListener(v -> mediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        ImageView next = iconButton(R.drawable.ic_next, Ui.IVORY, 48);
        next.setOnClickListener(v -> mediaKey(KeyEvent.KEYCODE_MEDIA_NEXT));
        controls.addView(prev);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                Ui.dp(this, 62), Ui.dp(this, 62));
        plp.leftMargin = Ui.dp(this, 18);
        plp.rightMargin = Ui.dp(this, 18);
        controls.addView(playBtn, plp);
        controls.addView(next);
        card.addView(controls);
        return card;
    }

    private ImageView iconButton(int res, int tint, int sizeDp) {
        ImageView iv = new ImageView(this);
        iv.setImageResource(res);
        iv.setColorFilter(tint);
        iv.setPadding(Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12), Ui.dp(this, 12));
        iv.setBackground(Ui.circle(this, Ui.CARD2, Color.argb(70, 86, 222, 138)));
        iv.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, sizeDp), Ui.dp(this, sizeDp)));
        return iv;
    }

    private View dock(int accent) {
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setBackground(Ui.card(this, Color.argb(235, 18, 18, 21),
                Color.argb(80, 86, 222, 138)));
        dock.setPadding(Ui.dp(this, 24), Ui.dp(this, 10), Ui.dp(this, 24), Ui.dp(this, 10));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(this, 12);
        lp.leftMargin = Ui.dp(this, 120);
        lp.rightMargin = Ui.dp(this, 120);
        dock.setLayoutParams(lp);

        dock.addView(dockItem(R.drawable.ic_phone, "Phone", accent, v -> openDialer()));
        dock.addView(dockItem(R.drawable.ic_nav, "Maps", accent, v -> openMaps()));
        dock.addView(dockItem(R.drawable.ic_music, "Music", accent, v -> openMusic()));
        dock.addView(dockItem(R.drawable.ic_car, "Car Care", accent,
                v -> startActivity(new Intent(this, CarCareActivity.class))));
        dock.addView(dockItem(R.drawable.ic_grid, "Apps", accent,
                v -> startActivity(new Intent(this, AppDrawerActivity.class))));
        dock.addView(dockItem(R.drawable.ic_settings, "Settings", accent,
                v -> startActivity(new Intent(this, SettingsActivity.class))));
        dock.addView(dockItem(R.drawable.ic_home, "Jetour Home", accent,
                v -> openStockHome()));
        return dock;
    }

    private View dockItem(int icon, String label, int accent, View.OnClickListener click) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView iv = iconButton(icon, accent, 56);
        TextView tv = Ui.text(this, label, 11, Ui.IVORY, R.font.poppins_medium);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(0, Ui.dp(this, 4), 0, 0);
        item.addView(iv);
        item.addView(tv);
        item.setOnClickListener(click);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        item.setLayoutParams(lp);
        return item;
    }

    // -------------------------------------------------------------- actions
    private void updateClock() {
        Date now = new Date();
        clockView.setText(new SimpleDateFormat("h:mm a", Locale.ENGLISH).format(now));
        dateView.setText(new SimpleDateFormat("EEEE, d MMM yyyy", Locale.ENGLISH).format(now));
    }

    private void openMaps() {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("geo:24.7136,46.6753?q=Riyadh"));
            i.setPackage("com.google.android.apps.maps");
            startActivity(i);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("geo:24.7136,46.6753?q=Riyadh")));
            } catch (Exception e2) {
                toast("No maps app found");
            }
        }
    }

    private void openMusic() {
        String[] pkgs = {"com.spotify.music", "com.google.android.apps.youtube.music",
                "com.google.android.music"};
        for (String p : pkgs) {
            Intent i = getPackageManager().getLaunchIntentForPackage(p);
            if (i != null) { startActivity(i); return; }
        }
        try {
            Intent i = new Intent(Intent.ACTION_MAIN);
            i.addCategory(Intent.CATEGORY_APP_MUSIC);
            startActivity(i);
        } catch (Exception e) {
            toast("No music app found");
        }
    }

    private void openDialer() {
        try {
            startActivity(new Intent(Intent.ACTION_DIAL));
        } catch (Exception e) {
            toast("No phone app on this unit");
        }
    }

    private void mediaKey(int keyCode) {
        // Prefer the active media session; fall back to audio-manager keys.
        MediaController controller = activeController();
        if (controller != null) {
            MediaController.TransportControls tc = controller.getTransportControls();
            if (keyCode == KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE) {
                PlaybackState st = controller.getPlaybackState();
                if (st != null && st.getState() == PlaybackState.STATE_PLAYING) tc.pause();
                else tc.play();
            } else if (keyCode == KeyEvent.KEYCODE_MEDIA_NEXT) tc.skipToNext();
            else if (keyCode == KeyEvent.KEYCODE_MEDIA_PREVIOUS) tc.skipToPrevious();
            handler.postDelayed(this::updateNowPlaying, 600);
            return;
        }
        AudioManager am = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (am != null) {
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, keyCode));
            am.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, keyCode));
        }
    }

    private MediaController activeController() {
        try {
            MediaSessionManager msm =
                    (MediaSessionManager) getSystemService(MEDIA_SESSION_SERVICE);
            if (msm == null) return null;
            List<MediaController> sessions = msm.getActiveSessions(
                    new ComponentName(this, MediaListenerService.class));
            return sessions.isEmpty() ? null : sessions.get(0);
        } catch (SecurityException e) {
            return null; // notification access not granted — graceful
        } catch (Exception e) {
            return null;
        }
    }

    private void updateNowPlaying() {
        MediaController c = activeController();
        if (c == null) return;
        MediaMetadata md = c.getMetadata();
        if (md != null) {
            String title = md.getString(MediaMetadata.METADATA_KEY_TITLE);
            String artist = md.getString(MediaMetadata.METADATA_KEY_ARTIST);
            if (title != null) trackView.setText(title);
            if (artist != null) artistView.setText(artist);
        }
        PlaybackState st = c.getPlaybackState();
        boolean playing = st != null && st.getState() == PlaybackState.STATE_PLAYING;
        playBtn.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play);
    }

    // ------------------------------------------------------------------ dua
    private void initTts() {
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int r = tts.setLanguage(new Locale("ar"));
                ttsReady = r != TextToSpeech.LANG_MISSING_DATA
                        && r != TextToSpeech.LANG_NOT_SUPPORTED;
                tts.setSpeechRate(0.85f);
                if (ttsReady
                        && Ui.prefs(this).getBoolean("dua_on_start", false)
                        && !duaPlayedThisStart) {
                    duaPlayedThisStart = true;
                    handler.postDelayed(this::speakDua, 1500);
                }
            }
        });
    }

    private void speakDua() {
        if (tts != null && ttsReady) {
            tts.speak(DUA, TextToSpeech.QUEUE_FLUSH, null, "travel-dua");
        } else {
            toast("Arabic voice not installed — install Arabic TTS in system settings");
        }
    }

    /** One-tap switch to the stock Jetour home screen. */
    private void openStockHome() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            java.util.List<android.content.pm.ResolveInfo> homes =
                    getPackageManager().queryIntentActivities(home, 0);
            for (android.content.pm.ResolveInfo ri : homes) {
                String pkg = ri.activityInfo.packageName;
                if (!pkg.equals(getPackageName())) {
                    Intent i = new Intent(Intent.ACTION_MAIN);
                    i.addCategory(Intent.CATEGORY_HOME);
                    i.setComponent(new ComponentName(pkg, ri.activityInfo.name));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                    return;
                }
            }
            toast("Stock home not found");
        } catch (Exception e) {
            toast("Could not open Jetour home");
        }
    }

    private void toast(String s) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show();
    }

    // Keep Settings import used for potential system-settings shortcut.
    @SuppressWarnings("unused")
    private void openSystemSettings() {
        startActivity(new Intent(Settings.ACTION_SETTINGS));
    }
}
