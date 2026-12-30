package com.quynhkuz.autosize;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.res.Configuration;

import com.google.android.gms.ads.AdActivity;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import com.quynhkuz.autosize.external.ExternalAdaptInfo;

import static org.junit.Assert.assertEquals;

/**
 * Interstitial and rewarded ads are shown in an Activity owned by the ad SDK
 * https://github.com/JessYanCoding/AndroidAutoSize/issues/334
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 34}, qualifiers = "w400dp-h800dp-port-xhdpi")
public class AdsTest {
    private static final float DELTA = 0.01f;
    private static final float ORIGINAL = 2f;
    private static final float ADAPTED = 800 / 600f;
    private Application application;
    private AutoSizeConfig config;

    @Before
    public void setUp() {
        ReflectionHelpers.setStaticField(AutoSizeConfig.class, "sInstance", null);
        application = RuntimeEnvironment.getApplication();
        AutoSize.checkAndInit(application);
        config = AutoSizeConfig.getInstance().setLog(false).setDesignWidthInDp(600).setDesignHeightInDp(1200);
    }

    private static float density(Context context) {
        return context.getResources().getDisplayMetrics().density;
    }

    @Test
    public void adActivityKeepsOriginalDensity() {
        Activity ad = Robolectric.buildActivity(AdActivity.class).create().start().resume().get();
        assertEquals(ORIGINAL, density(ad), DELTA);
        assertEquals(ORIGINAL, density(application), DELTA);
    }

    @Test
    public void adActivityCanStillBeAdapted() {
        config.getExternalAdaptManager().setCancelAdaptOfAds(false);
        assertEquals(ADAPTED, density(Robolectric.buildActivity(AdActivity.class).create().get()), DELTA);

        config.getExternalAdaptManager().setCancelAdaptOfAds(true)
                .addExternalAdaptInfoOfActivity(AdActivity.class, new ExternalAdaptInfo(true, 400));
        assertEquals(2f, density(Robolectric.buildActivity(AdActivity.class).create().get()), DELTA);
    }

    /** Ad activities are translucent, so the page below is only paused and never gets onStart again */
    @Test
    public void pageIsAdaptedAgainAfterTranslucentAdCloses() {
        ActivityController<Activity> page = Robolectric.buildActivity(Activity.class).create().start().resume();
        assertEquals(ADAPTED, density(page.get()), DELTA);

        page.pause();
        ActivityController<AdActivity> ad = Robolectric.buildActivity(AdActivity.class).create().start().resume();
        ad.pause();
        page.resume();
        ad.stop().destroy();

        assertEquals(ADAPTED, density(page.get()), DELTA);
        assertEquals(ADAPTED, density(application), DELTA);
    }

    /** A Fragment may have its own design size, resuming the same page must not override it */
    @Test
    public void resumingTheSamePageKeepsCustomDensity() {
        ActivityController<Activity> page = Robolectric.buildActivity(Activity.class).create().start();
        AutoSize.autoConvertDensity(page.get(), 400, true);
        page.resume();
        assertEquals(2f, density(page.get()), DELTA);
    }

    /** Closing a full screen ad makes the system reset every density after onResume */
    @Test
    public void pageIsAdaptedAgainAfterSystemResetsDensity() {
        Activity page = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        AutoSize.cancelAdapt(page);
        application.onConfigurationChanged(new Configuration(page.getResources().getConfiguration()));
        assertEquals(ADAPTED, density(page), DELTA);
        assertEquals(ADAPTED, density(application), DELTA);
    }

    @Test
    public void stoppedLibraryIgnoresConfigurationChanges() {
        Activity page = Robolectric.buildActivity(Activity.class).create().start().resume().get();
        config.stop(page);
        application.onConfigurationChanged(new Configuration(page.getResources().getConfiguration()));
        assertEquals(ORIGINAL, density(page), DELTA);
    }
}
