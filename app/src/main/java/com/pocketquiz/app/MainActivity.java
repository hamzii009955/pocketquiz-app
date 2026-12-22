package com.pocketquiz.app;
import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import androidx.annotation.NonNull;
import com.google.android.gms.ads.LoadAdError;

public class MainActivity extends Activity {
    private WebView web;
    private RewardedAd rewardedAd;
    private InterstitialAd interstitialAd;
    private static final String REWARDED_ID = "ca-app-pub-5656034699153711/4594274448";
    private static final String INTERSTITIAL_ID = "ca-app-pub-5656034699153711/5460808567";

    public class AdBridge {
        @JavascriptInterface public void showRewarded() {
            runOnUiThread(() -> {
                if (rewardedAd != null) {
                    rewardedAd.show(MainActivity.this, reward -> {
                        web.evaluateJavascript("if(window.onAdReward)window.onAdReward();", null);
                        loadRewarded();
                    });
                } else {
                    web.evaluateJavascript("if(window.onAdNotReady)window.onAdNotReady();", null);
                    loadRewarded();
                }
            });
        }
        @JavascriptInterface public void showInterstitial() {
            runOnUiThread(() -> {
                if (interstitialAd != null) {
                    interstitialAd.show(MainActivity.this);
                    interstitialAd = null;
                    loadInterstitial();
                } else loadInterstitial();
            });
        }
    }

    private void loadRewarded() {
        RewardedAd.load(this, REWARDED_ID, new AdRequest.Builder().build(),
            new RewardedAdLoadCallback() {
                @Override public void onAdLoaded(@NonNull RewardedAd ad) { rewardedAd = ad; }
                @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { rewardedAd = null; }
            });
    }
    private void loadInterstitial() {
        InterstitialAd.load(this, INTERSTITIAL_ID, new AdRequest.Builder().build(),
            new InterstitialAdLoadCallback() {
                @Override public void onAdLoaded(@NonNull InterstitialAd ad) { interstitialAd = ad; }
                @Override public void onAdFailedToLoad(@NonNull LoadAdError e) { interstitialAd = null; }
            });
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MobileAds.initialize(this, status -> {});
        loadRewarded();
        loadInterstitial();
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        web.addJavascriptInterface(new AdBridge(), "AndroidAds");
        web.setWebViewClient(new WebViewClient());
        web.loadUrl("https://pocketquiz-production.up.railway.app/");
        // Random interstitial shortly after app opens
        web.postDelayed(() -> {
            if (interstitialAd != null) {
                interstitialAd.show(MainActivity.this);
                interstitialAd = null;
                loadInterstitial();
            }
        }, 8000);
        setContentView(web);
    }
    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}
