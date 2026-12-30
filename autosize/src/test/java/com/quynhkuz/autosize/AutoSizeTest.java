package com.quynhkuz.autosize;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;
import android.util.TypedValue;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.util.ReflectionHelpers;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Regression tests for bugs reported at https://github.com/JessYanCoding/AndroidAutoSize/issues
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 34}, qualifiers = "w400dp-h800dp-port-xhdpi")
public class AutoSizeTest {
    private static final float DELTA = 0.01f;
    private Application application;

    @Before
    public void setUp() {
        //AutoSizeConfig is a process wide singleton
        ReflectionHelpers.setStaticField(AutoSizeConfig.class, "sInstance", null);
        application = RuntimeEnvironment.getApplication();
    }

    private AutoSizeConfig init() {
        AutoSize.checkAndInit(application);
        return AutoSizeConfig.getInstance().setLog(false).setDesignWidthInDp(360).setDesignHeightInDp(640);
    }

    private static Activity newActivity() {
        return Robolectric.buildActivity(Activity.class).create().start().get();
    }

    private static float sp(Resources resources, float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, value, resources.getDisplayMetrics());
    }

    /** #415 */
    @Test
    public void privateFontScaleCanBeChangedAtRuntime() {
        AutoSizeConfig config = init();
        Activity activity = newActivity();
        DisplayMetrics metrics = activity.getResources().getDisplayMetrics();
        for (float scale : new float[]{1.2f, 0.8f}) {
            config.setPrivateFontScale(scale);
            AutoSize.autoConvertDensityOfGlobal(activity);
            assertEquals(metrics.density * scale, metrics.scaledDensity, DELTA);

            AutoSizeCompat.autoConvertDensityOfGlobal(activity.getResources());
            assertEquals(metrics.density * scale, metrics.scaledDensity, DELTA);
        }
    }

    /** #359 #316 #456 */
    @Test
    public void getResourcesOverrideDoesNotCrashOnBackgroundThread() throws Exception {
        init();
        final Resources resources = newActivity().getResources();
        float density = resources.getDisplayMetrics().density;
        final AtomicReference<Throwable> error = new AtomicReference<>();
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    AutoSizeCompat.autoConvertDensity(resources, 100, true);
                    AutoSizeCompat.cancelAdapt(resources);
                } catch (Throwable t) {
                    error.set(t);
                }
            }
        });
        thread.start();
        thread.join();
        assertNull(error.get());
        assertEquals("must not touch the density", density, resources.getDisplayMetrics().density, 0);
    }

    /** #468 #412 #409 #405 #325 #288 */
    @Test
    @Config(qualifiers = "w800dp-h400dp-land-xhdpi")
    public void staleScreenSizeIsCorrectedByTheActivity() {
        AutoSizeConfig config = init();
        int width = config.getScreenWidth();
        int height = config.setUseDeviceSize(true).getScreenHeight();
        assertTrue(width > height);

        config.setScreenWidth(height).setScreenHeight(width).setVertical(true);
        Activity activity = newActivity();

        assertEquals(width, config.getScreenWidth());
        assertEquals(height, config.getScreenHeight());
        assertEquals(width / 360f, activity.getResources().getDisplayMetrics().density, DELTA);
    }

    /** A size set by the user that agrees with the orientation has to be respected */
    @Test
    public void customScreenSizeIsKept() {
        AutoSizeConfig config = init().setUseDeviceSize(true).setScreenWidth(500).setScreenHeight(900);
        Activity activity = newActivity();
        assertEquals(500, config.getScreenWidth());
        assertEquals(900, config.getScreenHeight());
        assertEquals(500 / 360f, activity.getResources().getDisplayMetrics().density, DELTA);
    }

    /** #463 #386 */
    @Test
    public void initialValuesFollowConfigurationChanges() {
        AutoSizeConfig config = init();
        assertEquals(400, config.getInitScreenWidthDp());

        RuntimeEnvironment.setQualifiers("w900dp-h450dp-land-xxhdpi");
        application.onConfigurationChanged(new Configuration(Resources.getSystem().getConfiguration()));

        assertEquals(900, config.getInitScreenWidthDp());
        assertEquals(450, config.getInitScreenHeightDp());
        assertEquals(3f, config.getInitDensity(), DELTA);
        assertEquals(480, config.getInitDensityDpi());
    }

    /** #459 */
    @Test
    public void systemFontScaleCanBeExcluded() {
        RuntimeEnvironment.setFontScale(1.5f);
        AutoSizeConfig config = init().setExcludeFontScale(true);
        Activity activity = newActivity();
        Resources resources = activity.getResources();
        float density = resources.getDisplayMetrics().density;
        for (float size : new float[]{10, 14, 30}) {
            assertEquals(size * density, sp(resources, size), DELTA);
        }

        //Following the system again must bring the system scaling back
        config.setExcludeFontScale(false);
        AutoSize.autoConvertDensityOfGlobal(activity);
        assertEquals(10 * density * 1.5f, sp(resources, 10), 0.2f);
        AutoSizeCompat.cancelAdapt(resources);
        assertNotEquals(10 * resources.getDisplayMetrics().density, sp(resources, 10), DELTA);
    }

    /** #459, a page that cancels the adaptation gets the untouched system scaling back */
    @Test
    public void cancelAdaptRestoresSystemFontScale() {
        RuntimeEnvironment.setFontScale(1.5f);
        init().setExcludeFontScale(true);
        Activity activity = newActivity();
        AutoSize.cancelAdapt(activity);
        for (float size : new float[]{10, 30, 100}) {
            assertEquals(sp(Resources.getSystem(), size), sp(activity.getResources(), size), DELTA);
        }
    }

    /** #404 */
    @Test
    public void initProviderToleratesManualInit() {
        init();
        assertTrue(Robolectric.buildContentProvider(InitProvider.class).create().get() != null);
    }
}
