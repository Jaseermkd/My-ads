
package com.myads.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.ViewGroup;
import android.util.TypedValue;

import com.unity3d.ads.*;
import com.unity3d.ads.banner.*;
import com.unity3d.ads.interstitial.*;
import com.unity3d.ads.rewarded.*;

public class MainActivity extends Activity {

    private final String GAME_ID = "800483357";

    private final String BANNER_ID = "BP_Banner_Android";
    private final String INTERSTITIAL_ID = "BP_Interstitial_Android";
    private final String REWARDED_ID = "BP_Rewarded_Android";

    private LinearLayout mainLayout;
    private LinearLayout bannerContainer;
    private TextView statusText;

    private InterstitialAd interstitialAd;
    private RewardedAd rewardedAd;

    private boolean initialized = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        createInterface();
        initializeUnityAds();
    }

    private void createInterface() {

        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(28, 30, 28, 30);
        mainLayout.setBackgroundColor(Color.rgb(12, 18, 32));

        TextView title = new TextView(this);
        title.setText("UNITY ADS MANAGER");
        title.setTextColor(Color.WHITE);
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 15);
        mainLayout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage Your Advertisement");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setTextSize(14);
        subtitle.setGravity(Gravity.CENTER);
        mainLayout.addView(subtitle);

        statusText = new TextView(this);
        statusText.setText("Connecting to Unity Ads...");
        statusText.setTextColor(Color.YELLOW);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 30);
        mainLayout.addView(statusText);

        Button bannerButton = createButton("BANNER AD");
        Button interstitialButton = createButton("INTERSTITIAL AD");
        Button rewardedButton = createButton("REWARDED VIDEO");

        mainLayout.addView(bannerButton);
        mainLayout.addView(interstitialButton);
        mainLayout.addView(rewardedButton);

        bannerContainer = new LinearLayout(this);
        bannerContainer.setGravity(Gravity.CENTER);
        bannerContainer.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams bannerParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        bannerParams.topMargin = 35;
        mainLayout.addView(bannerContainer, bannerParams);

        bannerButton.setOnClickListener(v -> loadBanner());

        interstitialButton.setOnClickListener(v -> loadInterstitial());

        rewardedButton.setOnClickListener(v -> loadRewarded());

        setContentView(mainLayout);
    }

    private Button createButton(String text) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(35, 105, 230)
                )
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 12, 0, 12);

        button.setLayoutParams(params);

        return button;
    }

    private void initializeUnityAds() {

        InitializationConfiguration config =
                new InitializationConfiguration.Builder(GAME_ID)
                        .withTestMode(true)
                        .build();

        UnityAds.initialize(config, error -> {

            runOnUiThread(() -> {

                if (error == null) {
                    initialized = true;
                    statusText.setText("Unity Ads Connected");
                    statusText.setTextColor(Color.GREEN);
                } else {
                    statusText.setText(
                            "Initialization failed: " + error.getMessage()
                    );
                    statusText.setTextColor(Color.RED);
                }
            });
        });
    }

    private void loadBanner() {

        if (!initialized) {
            showMessage("Unity Ads not ready");
            return;
        }

        BannerSize size = new BannerSize(320, 50);

        BannerLoadConfiguration config =
                new BannerLoadConfiguration.Builder(BANNER_ID, size)
                        .build();

        BannerAd.load(config, (bannerAd, error) -> {

            runOnUiThread(() -> {

                if (bannerAd != null && bannerAd.getView() != null) {
                    bannerContainer.removeAllViews();
                    bannerContainer.addView(bannerAd.getView());
                    showMessage("Banner loaded");
                } else {
                    showMessage("Banner failed to load");
                }
            });
        });
    }

    private void loadInterstitial() {

        if (!initialized) {
            showMessage("Unity Ads not ready");
            return;
        }

        LoadConfiguration config =
                new LoadConfiguration.Builder(INTERSTITIAL_ID).build();

        InterstitialAd.load(config, (ad, error) -> {

            if (ad != null) {

                interstitialAd = ad;

                runOnUiThread(() -> {

                    ShowConfiguration showConfig =
                            new ShowConfiguration.Builder().build();

                    ad.show(showConfig, new InterstitialShowListener() {

                        @Override
                        public void onStarted(InterstitialAd ad) {
                        }

                        @Override
                        public void onClicked(InterstitialAd ad) {
                        }

                        @Override
                        public void onCompleted(
                                InterstitialAd ad,
                                ShowFinishState state) {
                            interstitialAd = null;
                        }

                        @Override
                        public void onFailed(
                                InterstitialAd ad,
                                UnityAdsError error) {
                            showMessage("Interstitial show failed");
                        }
                    });
                });

            } else {
                showMessage("Interstitial failed to load");
            }
        });
    }

    private void loadRewarded() {

        if (!initialized) {
            showMessage("Unity Ads not ready");
            return;
        }

        LoadConfiguration config =
                new LoadConfiguration.Builder(REWARDED_ID).build();

        RewardedAd.load(config, (ad, error) -> {

            if (ad != null) {

                rewardedAd = ad;

                runOnUiThread(() -> {

                    ShowConfiguration showConfig =
                            new ShowConfiguration.Builder().build();

                    ad.show(showConfig, new RewardedShowListener() {

                        @Override
                        public void onStarted(RewardedAd ad) {
                        }

                        @Override
                        public void onClicked(RewardedAd ad) {
                        }

                        @Override
                        public void onCompleted(
                                RewardedAd ad,
                                ShowFinishState state) {
                        }

                        @Override
                        public void onFailed(
                                RewardedAd ad,
                                UnityAdsError error) {
                            showMessage("Rewarded ad failed");
                        }

                        @Override
                        public void onRewarded(RewardedAd ad) {
                            showMessage("Reward earned!");
                        }
                    });
                });

            } else {
                showMessage("Rewarded ad failed to load");
            }
        });
    }

    private void showMessage(String message) {

        runOnUiThread(() ->
                statusText.setText(message)
        );
    }
}

