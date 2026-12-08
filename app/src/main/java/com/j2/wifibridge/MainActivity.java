package com.j2.wifibridge;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Network;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final long POLL_MS = 2000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private WifiDiagnostics diagnostics;
    private RepeaterTest test;

    private TextView wifiText;
    private TextView internetText;
    private TextView hotspotText;
    private TextView resultText;
    private Button testButton;

    private final Runnable poll = new Runnable() {
        @Override
        public void run() {
            if (test == null) return;
            RepeaterTest.Verdict verdict = test.add(SystemClock.elapsedRealtime(),
                    diagnostics.hotspotState() == WifiDiagnostics.Hotspot.ON,
                    diagnostics.isWifiConnected());
            showState();
            if (verdict == RepeaterTest.Verdict.RUNNING) {
                resultText.setText(test.isObserving()
                        ? "Hotspot yoqildi. 30 soniya kuzatilyapti..."
                        : "Hotspot yoqilishi kutilyapti (3 daqiqagacha)...");
                handler.postDelayed(this, POLL_MS);
            } else {
                finishTest(verdict);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        diagnostics = new WifiDiagnostics(this);

        wifiText = (TextView) findViewById(R.id.wifiText);
        internetText = (TextView) findViewById(R.id.internetText);
        hotspotText = (TextView) findViewById(R.id.hotspotText);
        resultText = (TextView) findViewById(R.id.resultText);
        testButton = (Button) findViewById(R.id.testButton);
        ((TextView) findViewById(R.id.deviceText)).setText(DeviceInfo.describe());

        findViewById(R.id.refreshButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                refresh();
            }
        });
        testButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startTest();
            }
        });
        findViewById(R.id.settingsButton).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openTetherSettings();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        executor.shutdownNow();
        super.onDestroy();
    }

    private void showState() {
        wifiText.setText(diagnostics.describeWifi() + "\n\n" + diagnostics.interfaces());
        switch (diagnostics.hotspotState()) {
            case ON:
                hotspotText.setText("Hotspot yoqilgan");
                break;
            case OFF:
                hotspotText.setText("Hotspot o'chirilgan");
                break;
            default:
                hotspotText.setText("Hotspot holatini aniqlab bo'lmadi");
        }
    }

    private void refresh() {
        showState();
        internetText.setText("Tekshirilyapti...");
        checkInternet(new InternetCallback() {
            @Override
            public void done(InternetChecker.Result result) {
                internetText.setText(InternetChecker.describe(result));
            }
        });
    }

    private interface InternetCallback {
        void done(InternetChecker.Result result);
    }

    private void checkInternet(final InternetCallback callback) {
        final Network network = diagnostics.wifiNetwork();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                final InternetChecker.Result result = InternetChecker.check(network);
                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.done(result);
                    }
                });
            }
        });
    }

    private void startTest() {
        if (diagnostics.hotspotState() == WifiDiagnostics.Hotspot.UNKNOWN) {
            resultText.setText("Bu qurilmada hotspot holatini o'qib bo'lmadi, avtomatik sinov imkonsiz.");
            return;
        }
        if (diagnostics.hotspotState() == WifiDiagnostics.Hotspot.ON) {
            resultText.setText("Avval Hotspotni o'chiring va J2 ni Wi-Fi routerga ulang.");
            return;
        }
        if (!diagnostics.isWifiConnected()) {
            resultText.setText("Avval J2 ni Wi-Fi routerga ulang.");
            return;
        }
        testButton.setEnabled(false);
        resultText.setText("Boshlang'ich internet tekshirilyapti...");
        checkInternet(new InternetCallback() {
            @Override
            public void done(InternetChecker.Result result) {
                internetText.setText(InternetChecker.describe(result));
                if (result != InternetChecker.Result.OK) {
                    resultText.setText("Sinov boshlanmadi: " + InternetChecker.describe(result));
                    testButton.setEnabled(true);
                    return;
                }
                test = new RepeaterTest(SystemClock.elapsedRealtime());
                resultText.setText("\"Hotspot sozlamalari\" tugmasini bosib, Hotspotni yoqing.");
                handler.post(poll);
            }
        });
    }

    private void finishTest(RepeaterTest.Verdict verdict) {
        test = null;
        switch (verdict) {
            case WIFI_DROPPED:
                endTest("NATIJA: Hotspot yoqilganda Wi-Fi uzildi.\nBir vaqtda ishlash qo'llanmayapti "
                        + "yoki tizim cheklovi bor. Bu holatda J2 Wi-Fi repeater bo'la olmaydi.");
                break;
            case HOTSPOT_NOT_ENABLED:
                endTest("Hotspot yoqilmadi, sinov yakunlanmadi.");
                break;
            case HOTSPOT_STOPPED:
                endTest("Hotspot kuzatish vaqtida o'chib qoldi. Sinovni qayta boshlang.");
                break;
            default:
                resultText.setText("Ikkalasi ham faol. Internet tekshirilyapti...");
                checkInternet(new InternetCallback() {
                    @Override
                    public void done(InternetChecker.Result result) {
                        internetText.setText(InternetChecker.describe(result));
                        if (result == InternetChecker.Result.OK) {
                            endTest("NATIJA: Wi-Fi va Hotspot birga ishlayapti.\nEndi J2 da mobil "
                                    + "internetni o'chiring, ikkinchi telefonni J2 hotspotiga ulang va "
                                    + "sayt ochib ko'ring. Ochilsagina repeater ishlaydi.");
                        } else {
                            endTest("NATIJA: Ikkalasi ham faol, lekin: "
                                    + InternetChecker.describe(result));
                        }
                    }
                });
        }
    }

    private void endTest(String message) {
        resultText.setText(message);
        testButton.setEnabled(true);
    }

    private void openTetherSettings() {
        try {
            startActivity(new Intent().setComponent(new ComponentName(
                    "com.android.settings", "com.android.settings.TetherSettings")));
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
            } catch (Exception ignored) {
                resultText.setText("Sozlamalarni qo'lda oching: Ulanishlar > Hotspot.");
            }
        }
    }
}
