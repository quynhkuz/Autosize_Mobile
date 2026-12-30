/*
 * Copyright 2018 JessYan
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.quynhkuz.autosize;

import android.app.Activity;
import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.util.DisplayMetrics;

import java.lang.reflect.Field;

import com.quynhkuz.autosize.external.ExternalAdaptManager;
import com.quynhkuz.autosize.unit.Subunits;
import com.quynhkuz.autosize.unit.UnitsManager;
import com.quynhkuz.autosize.utils.AutoSizeLog;
import com.quynhkuz.autosize.utils.Preconditions;
import com.quynhkuz.autosize.utils.ScreenUtils;

/**
 * ================================================
 * Lớp cấu hình, dùng để đặt các thông số riêng cho AndroidAutoSize
 * <p>
 * Created by JessYan on 2018/8/8 09:58
 * ================================================
 */
public final class AutoSizeConfig {
    private static volatile AutoSizeConfig sInstance;
    private static final String KEY_DESIGN_WIDTH_IN_DP = "design_width_in_dp";
    private static final String KEY_DESIGN_HEIGHT_IN_DP = "design_height_in_dp";
    public static final boolean DEPENDENCY_ANDROIDX;
    public static final boolean DEPENDENCY_SUPPORT;
    private Application mApplication;
    /**
     * Quản lý việc co giãn {@link Activity} của thư viện bên thứ ba
     */
    private ExternalAdaptManager mExternalAdaptManager = new ExternalAdaptManager();
    /**
     * Quản lý các đơn vị mà AndroidAutoSize hỗ trợ, gồm năm đơn vị (dp, sp, pt, in, mm)
     */
    private UnitsManager mUnitsManager = new UnitsManager();
    /**
     * {@link DisplayMetrics#density} ban đầu
     */
    private float mInitDensity = -1;
    /**
     * {@link DisplayMetrics#densityDpi} ban đầu
     */
    private int mInitDensityDpi;
    /**
     * {@link DisplayMetrics#scaledDensity} ban đầu
     */
    private float mInitScaledDensity;
    /**
     * {@link DisplayMetrics#xdpi} ban đầu
     */
    private float mInitXdpi;
    /**
     * {@link Configuration#screenWidthDp} ban đầu
     */
    private int mInitScreenWidthDp;
    /**
     * {@link Configuration#screenHeightDp} ban đầu
     */
    private int mInitScreenHeightDp;
    /**
     * Tổng chiều rộng của bản thiết kế, đơn vị dp
     */
    private int mDesignWidthInDp;
    /**
     * Tổng chiều cao của bản thiết kế, đơn vị dp
     */
    private int mDesignHeightInDp;
    /**
     * Tổng chiều rộng màn hình của thiết bị, đơn vị px
     */
    private int mScreenWidth;
    /**
     * Tổng chiều cao màn hình của thiết bị, đơn vị px. Nếu {@link #isUseDeviceSize} là {@code false} thì trừ đi chiều cao thanh trạng thái
     */
    private int mScreenHeight;
    /**
     * Chiều cao thanh trạng thái. Khi {@link #isUseDeviceSize} là {@code false}, AndroidAutoSize lấy {@link #mScreenHeight} trừ đi giá trị này
     * Mặc định AndroidAutoSize dùng {@link ScreenUtils#getStatusBarHeight()} để lấy chiều cao thanh trạng thái
     * Có thể tự đặt chiều cao thanh trạng thái bằng {@link #setStatusBarHeight(int)}
     */
    private int mStatusBarHeight;
    /**
     * Để hiển thị giống nhau trên các màn hình có tỉ lệ khác nhau, thư viện lấy tỉ lệ giữa chiều rộng thiết kế và chiều rộng thiết bị, hoặc giữa chiều cao thiết kế và chiều cao thiết bị,
     * rồi áp dụng cho mọi View (chỉ chọn được một trong hai chiều làm chuẩn). Nhờ vậy chiều cao và chiều rộng của View co giãn cùng tỉ lệ, không bị méo trên thiết bị có tỉ lệ khác bản thiết kế
     * {@link #isBaseOnWidth} là {@code true} thì co giãn theo chiều rộng, {@code false} thì theo chiều cao
     * {@link #isBaseOnWidth} là cấu hình chung, mặc định là {@code true}. Mỗi {@link Activity} vẫn có thể tự chọn chiều rộng hoặc chiều cao
     */
    private boolean isBaseOnWidth = true;
    /**
     * Có dùng kích thước thật của thiết bị để co giãn hay không
     * {@link #isUseDeviceSize} là {@code true} thì chiều cao màn hình {@link #mScreenHeight} gồm cả thanh trạng thái
     * {@link #isUseDeviceSize} là {@code false} thì {@link #mScreenHeight} trừ đi thanh trạng thái. Mặc định là {@code true}
     */
    private boolean isUseDeviceSize = true;
    /**
     * {@link #mActivityLifecycleCallbacks} thay cho cách truyền thống là chèn code co giãn vào BaseActivity
     * {@link #mActivityLifecycleCallbacks} hoạt động tương tự AOP: ít can thiệp vào code của app, dễ quản lý tập trung, dễ mở rộng, và co giãn được cả {@link Activity} của thư viện bên thứ ba
     */
    private ActivityLifecycleCallbacksImpl mActivityLifecycleCallbacks;
    /**
     * Có thể tạm dừng và chạy lại việc co giãn ngay khi app đang chạy
     *
     * @see #stop(Activity)
     * @see #restart()
     */
    private boolean isStop;
    /**
     * Có cho phép Fragment tự khai báo thông số co giãn hay không. Nhu cầu này ít gặp nên phải tự bật
     */
    private boolean isCustomFragment;
    /**
     * Hướng màn hình, {@code true} là dọc, {@code false} là ngang
     */
    private boolean isVertical;
    /**
     * Có chặn ảnh hưởng của cỡ chữ hệ thống tới AndroidAutoSize hay không. Nếu là {@code true}, chữ trong app không thay đổi theo cỡ chữ hệ thống
     * Nếu là {@code false}, chữ thay đổi theo cỡ chữ hệ thống. Mặc định là {@code false}
     */
    private boolean isExcludeFontScale;
    /**
     * Tỉ lệ cỡ chữ riêng của app. AndroidAutoSize cho phép app tự chỉnh cỡ chữ toàn app, độc lập với cỡ chữ hệ thống
     * Chữ trong app phải dùng đơn vị sp thì mới có tác dụng. Đặt 0 để tắt
     */
    private float privateFontScale;
    /**
     * Có phải hệ thống Miui hay không
     */
    private boolean isMiui;
    /**
     * Trường mTmpMetrics trong hệ thống Miui
     */
    private Field mTmpMetricsField;
    /**
     * Listener theo dõi các sự kiện khi co giãn màn hình
     */
    private onAdaptListener mOnAdaptListener;

    static {
        DEPENDENCY_ANDROIDX = findClassByClassName("androidx.fragment.app.FragmentActivity");
        DEPENDENCY_SUPPORT = findClassByClassName("android.support.v4.app.FragmentActivity");
    }

    private static boolean findClassByClassName(String className) {
        boolean hasDependency;
        try {
            Class.forName(className);
            hasDependency = true;
        } catch (ClassNotFoundException e) {
            hasDependency = false;
        }
        return hasDependency;
    }

    public static AutoSizeConfig getInstance() {
        if (sInstance == null) {
            synchronized (AutoSizeConfig.class) {
                if (sInstance == null) {
                    sInstance = new AutoSizeConfig();
                }
            }
        }
        return sInstance;
    }

    private AutoSizeConfig() {
    }

    public Application getApplication() {
        Preconditions.checkNotNull(mApplication, "Please call the AutoSizeConfig#init() first");
        return mApplication;
    }

    /**
     * Từ v0.7.0, thư viện tự gọi hàm này khi app khởi động nên không cần khởi tạo thủ công. Chỉ được gọi một lần, gọi lại sẽ báo lỗi
     * Hàm này mặc định co giãn theo chiều rộng. Muốn co giãn theo chiều cao, hãy gọi {@link #init(Application, boolean)}
     *
     * @param application {@link Application}
     */
    AutoSizeConfig init(Application application) {
        return init(application, true, null);
    }

    /**
     * Từ v0.7.0, thư viện tự gọi hàm này khi app khởi động nên không cần khởi tạo thủ công. Chỉ được gọi một lần, gọi lại sẽ báo lỗi
     * Hàm này dùng {@link AutoAdaptStrategy} mặc định. Muốn dùng {@link AutoAdaptStrategy} riêng,
     * hãy gọi {@link #init(Application, boolean, AutoAdaptStrategy)}
     *
     * @param application   {@link Application}
     * @param isBaseOnWidth Xem chú thích của {@link #isBaseOnWidth}
     */
    AutoSizeConfig init(Application application, boolean isBaseOnWidth) {
        return init(application, isBaseOnWidth, null);
    }

    /**
     * Từ v0.7.0, thư viện tự gọi hàm này khi app khởi động nên không cần khởi tạo thủ công. Chỉ được gọi một lần, gọi lại sẽ báo lỗi
     *
     * @param application   {@link Application}
     * @param isBaseOnWidth Xem chú thích của {@link #isBaseOnWidth}
     * @param strategy      {@link AutoAdaptStrategy}, truyền {@code null} thì dùng {@link DefaultAutoAdaptStrategy}
     */
    AutoSizeConfig init(final Application application, boolean isBaseOnWidth, AutoAdaptStrategy strategy) {
        Preconditions.checkArgument(mInitDensity == -1, "AutoSizeConfig#init() can only be called once");
        Preconditions.checkNotNull(application, "application == null");
        this.mApplication = application;
        this.isBaseOnWidth = isBaseOnWidth;
        final DisplayMetrics displayMetrics = Resources.getSystem().getDisplayMetrics();
        final Configuration configuration = Resources.getSystem().getConfiguration();

        //Đặt giá trị mặc định, phòng khi máy cấu hình thấp đọc MetaData quá chậm nên chưa có kích thước thiết kế lúc co giãn
        //Trên máy cấu hình thấp, nên gọi setDesignWidthInDp trong Application#onCreate thay cho việc khai báo kích thước thiết kế trong AndroidManifest
        if (AutoSizeConfig.getInstance().getUnitsManager().getSupportSubunits() == Subunits.NONE) {
            mDesignWidthInDp = 360;
            mDesignHeightInDp = 640;
        } else {
            mDesignWidthInDp = 1080;
            mDesignHeightInDp = 1920;
        }

        getMetaData(application);
        isVertical = application.getResources().getConfiguration().orientation == Configuration.ORIENTATION_PORTRAIT;
        int[] screenSize = ScreenUtils.getScreenSize(application);
        mScreenWidth = screenSize[0];
        mScreenHeight = screenSize[1];
        mStatusBarHeight = ScreenUtils.getStatusBarHeight();
        AutoSizeLog.d("designWidthInDp = " + mDesignWidthInDp + ", designHeightInDp = " + mDesignHeightInDp + ", screenWidth = " + mScreenWidth + ", screenHeight = " + mScreenHeight);

        mInitDensity = displayMetrics.density;
        mInitDensityDpi = displayMetrics.densityDpi;
        mInitScaledDensity = displayMetrics.scaledDensity;
        mInitXdpi = displayMetrics.xdpi;
        mInitScreenWidthDp = configuration.screenWidthDp;
        mInitScreenHeightDp = configuration.screenHeightDp;
        application.registerComponentCallbacks(new ComponentCallbacks() {
            @Override
            public void onConfigurationChanged(Configuration newConfig) {
                if (newConfig != null) {
                    //Kích thước hiển thị, cỡ chữ và hướng màn hình của hệ thống đều có thể thay đổi. Các giá trị ban đầu này phải cập nhật cùng lúc, nếu không tỉ lệ giữa chúng sẽ sai
                    DisplayMetrics systemMetrics = Resources.getSystem().getDisplayMetrics();
                    Configuration systemConfiguration = Resources.getSystem().getConfiguration();
                    mInitDensity = systemMetrics.density;
                    mInitDensityDpi = systemMetrics.densityDpi;
                    mInitScaledDensity = systemMetrics.scaledDensity;
                    mInitXdpi = systemMetrics.xdpi;
                    mInitScreenWidthDp = systemConfiguration.screenWidthDp;
                    mInitScreenHeightDp = systemConfiguration.screenHeightDp;
                    AutoSizeLog.d("initDensity = " + mInitDensity + ", initScaledDensity = " + mInitScaledDensity + " on ConfigurationChanged");
                    isVertical = newConfig.orientation == Configuration.ORIENTATION_PORTRAIT;
                    int[] screenSize = ScreenUtils.getScreenSize(application);
                    mScreenWidth = screenSize[0];
                    mScreenHeight = screenSize[1];
                    if (!isStop) {
                        mActivityLifecycleCallbacks.onConfigurationChanged(newConfig);
                    }
                }
            }

            @Override
            public void onLowMemory() {

            }
        });
        AutoSizeLog.d("initDensity = " + mInitDensity + ", initScaledDensity = " + mInitScaledDensity);
        mActivityLifecycleCallbacks = new ActivityLifecycleCallbacksImpl(new WrapperAutoAdaptStrategy(strategy == null ? new DefaultAutoAdaptStrategy() : strategy));
        application.registerActivityLifecycleCallbacks(mActivityLifecycleCallbacks);
        if ("MiuiResources".equals(application.getResources().getClass().getSimpleName()) || "XResources".equals(application.getResources().getClass().getSimpleName())) {
            isMiui = true;
            try {
                mTmpMetricsField = Resources.class.getDeclaredField("mTmpMetrics");
                mTmpMetricsField.setAccessible(true);
            } catch (Exception e) {
                mTmpMetricsField = null;
            }
        }
        return this;
    }

    /**
     * Kích thước màn hình lấy từ {@link Application} có thể ngược với hướng thật của {@link Activity} khi xoay màn hình hoặc khi app khởi động
     * Nếu hướng khác nhau thì lấy lại kích thước theo {@link Activity}. Nếu giống nhau thì giữ nguyên, để không mất kích thước màn hình do người dùng tự đặt
     *
     * @param activity {@link Activity}
     */
    void correctScreenSize(Activity activity) {
        int orientation = activity.getResources().getConfiguration().orientation;
        boolean isReversed = orientation == Configuration.ORIENTATION_LANDSCAPE && mScreenWidth < mScreenHeight
                || orientation == Configuration.ORIENTATION_PORTRAIT && mScreenWidth > mScreenHeight;
        if (isReversed) {
            int[] screenSize = ScreenUtils.getScreenSize(activity);
            mScreenWidth = screenSize[0];
            mScreenHeight = screenSize[1];
            isVertical = orientation == Configuration.ORIENTATION_PORTRAIT;
            AutoSizeLog.d("screenWidth = " + mScreenWidth + ", screenHeight = " + mScreenHeight + " corrected by " + activity.getClass().getName());
        }
    }

    /**
     * Chạy lại thư viện
     * Có thể tạm dừng và chạy lại việc co giãn ngay khi app đang chạy
     */
    public void restart() {
        Preconditions.checkNotNull(mActivityLifecycleCallbacks, "Please call the AutoSizeConfig#init() first");
        synchronized (AutoSizeConfig.class) {
            if (isStop) {
                mApplication.registerActivityLifecycleCallbacks(mActivityLifecycleCallbacks);
                isStop = false;
            }
        }
    }

    /**
     * Dừng thư viện
     * Có thể tạm dừng và chạy lại việc co giãn ngay khi app đang chạy
     */
    public void stop(Activity activity) {
        Preconditions.checkNotNull(mActivityLifecycleCallbacks, "Please call the AutoSizeConfig#init() first");
        synchronized (AutoSizeConfig.class) {
            if (!isStop) {
                mApplication.unregisterActivityLifecycleCallbacks(mActivityLifecycleCallbacks);
                AutoSize.cancelAdapt(activity);
                isStop = true;
            }
        }
    }

    /**
     * Đặt chiến lược co giãn màn hình
     *
     * @param autoAdaptStrategy {@link AutoAdaptStrategy}
     */
    public AutoSizeConfig setAutoAdaptStrategy(AutoAdaptStrategy autoAdaptStrategy) {
        Preconditions.checkNotNull(autoAdaptStrategy, "autoAdaptStrategy == null");
        Preconditions.checkNotNull(mActivityLifecycleCallbacks, "Please call the AutoSizeConfig#init() first");
        mActivityLifecycleCallbacks.setAutoAdaptStrategy(new WrapperAutoAdaptStrategy(autoAdaptStrategy));
        return this;
    }

    /**
     * Đặt listener theo dõi việc co giãn màn hình
     *
     * @param onAdaptListener {@link onAdaptListener}
     */
    public AutoSizeConfig setOnAdaptListener(onAdaptListener onAdaptListener) {
        Preconditions.checkNotNull(onAdaptListener, "onAdaptListener == null");
        mOnAdaptListener = onAdaptListener;
        return this;
    }

    /**
     * Có co giãn toàn app theo chiều rộng hay không
     *
     * @param baseOnWidth {@code true} là theo chiều rộng, {@code false} là theo chiều cao
     * @see #isBaseOnWidth Xem chú thích của trường này
     */
    public AutoSizeConfig setBaseOnWidth(boolean baseOnWidth) {
        isBaseOnWidth = baseOnWidth;
        return this;
    }

    /**
     * Có dùng kích thước thật của thiết bị để co giãn hay không
     *
     * @param useDeviceSize {@code true} là dùng kích thước thật của thiết bị (gồm thanh trạng thái), {@code false} là không dùng (không gồm thanh trạng thái)
     * @see #isUseDeviceSize Xem chú thích của trường này
     */
    public AutoSizeConfig setUseDeviceSize(boolean useDeviceSize) {
        isUseDeviceSize = useDeviceSize;
        return this;
    }

    /**
     * Có in Log hay không
     *
     * @param log {@code true} là in
     */
    public AutoSizeConfig setLog(boolean log) {
        AutoSizeLog.setDebug(log);
        return this;
    }

    /**
     * Có cho phép Fragment tự khai báo thông số co giãn hay không. Nhu cầu này ít gặp nên phải tự bật
     *
     * @param customFragment {@code true} là cho phép
     */
    public AutoSizeConfig setCustomFragment(boolean customFragment) {
        isCustomFragment = customFragment;
        return this;
    }

    /**
     * Đã cho phép Fragment tự khai báo thông số co giãn hay chưa
     *
     * @return {@code true} là đã cho phép
     */
    public boolean isCustomFragment() {
        return isCustomFragment;
    }

    /**
     * Thư viện đã dừng hay chưa
     *
     * @return {@code false} là đang chạy, {@code true} là đã dừng
     */
    public boolean isStop() {
        return isStop;
    }

    /**
     * {@link ExternalAdaptManager} quản lý việc co giãn {@link Activity} của thư viện bên thứ ba
     *
     * @return {@link #mExternalAdaptManager}
     */
    public ExternalAdaptManager getExternalAdaptManager() {
        return mExternalAdaptManager;
    }

    /**
     * {@link UnitsManager} quản lý các đơn vị mà AndroidAutoSize hỗ trợ, gồm năm đơn vị (dp, sp, pt, in, mm)
     *
     * @return {@link #mUnitsManager}
     */
    public UnitsManager getUnitsManager() {
        return mUnitsManager;
    }

    /**
     * Trả về {@link #mOnAdaptListener}
     *
     * @return {@link #mOnAdaptListener}
     */
    public onAdaptListener getOnAdaptListener() {
        return mOnAdaptListener;
    }

    /**
     * Trả về {@link #isBaseOnWidth}
     *
     * @return {@link #isBaseOnWidth}
     */
    public boolean isBaseOnWidth() {
        return isBaseOnWidth;
    }

    /**
     * Trả về {@link #isUseDeviceSize}
     *
     * @return {@link #isUseDeviceSize}
     */
    public boolean isUseDeviceSize() {
        return isUseDeviceSize;
    }

    /**
     * Trả về {@link #mScreenWidth}
     *
     * @return {@link #mScreenWidth}
     */
    public int getScreenWidth() {
        return mScreenWidth;
    }

    /**
     * Trả về {@link #mScreenHeight}
     *
     * @return {@link #mScreenHeight}
     */
    public int getScreenHeight() {
        return isUseDeviceSize() ? mScreenHeight : mScreenHeight - mStatusBarHeight;
    }

    /**
     * Lấy {@link #mDesignWidthInDp}
     *
     * @return {@link #mDesignWidthInDp}
     */
    public int getDesignWidthInDp() {
        Preconditions.checkArgument(mDesignWidthInDp > 0, "you must set " + KEY_DESIGN_WIDTH_IN_DP + "  in your AndroidManifest file");
        return mDesignWidthInDp;
    }

    /**
     * Lấy {@link #mDesignHeightInDp}
     *
     * @return {@link #mDesignHeightInDp}
     */
    public int getDesignHeightInDp() {
        Preconditions.checkArgument(mDesignHeightInDp > 0, "you must set " + KEY_DESIGN_HEIGHT_IN_DP + "  in your AndroidManifest file");
        return mDesignHeightInDp;
    }

    /**
     * Lấy {@link #mInitDensity}
     *
     * @return {@link #mInitDensity}
     */
    public float getInitDensity() {
        return mInitDensity;
    }

    /**
     * Lấy {@link #mInitDensityDpi}
     *
     * @return {@link #mInitDensityDpi}
     */
    public int getInitDensityDpi() {
        return mInitDensityDpi;
    }

    /**
     * Lấy {@link #mInitScaledDensity}
     *
     * @return {@link #mInitScaledDensity}
     */
    public float getInitScaledDensity() {
        return mInitScaledDensity;
    }

    /**
     * Lấy {@link #mInitXdpi}
     *
     * @return {@link #mInitXdpi}
     */
    public float getInitXdpi() {
        return mInitXdpi;
    }

    /**
     * Lấy {@link #mInitScreenWidthDp}
     *
     * @return {@link #mInitScreenWidthDp}
     */
    public int getInitScreenWidthDp() {
        return mInitScreenWidthDp;
    }

    /**
     * Lấy {@link #mInitScreenHeightDp}
     *
     * @return {@link #mInitScreenHeightDp}
     */
    public int getInitScreenHeightDp() {
        return mInitScreenHeightDp;
    }

    /**
     * Lấy hướng màn hình
     *
     * @return {@code true} là dọc, {@code false} là ngang
     */
    public boolean isVertical() {
        return isVertical;
    }

    /**
     * Trả về {@link #isMiui}
     *
     * @return {@link #isMiui}
     */
    public boolean isMiui() {
        return isMiui;
    }

    /**
     * Trả về {@link #mTmpMetricsField}
     *
     * @return {@link #mTmpMetricsField}
     */
    public Field getTmpMetricsField() {
        return mTmpMetricsField;
    }

    /**
     * Đặt hướng màn hình
     *
     * @param vertical {@code true} là dọc, {@code false} là ngang
     */
    public AutoSizeConfig setVertical(boolean vertical) {
        isVertical = vertical;
        return this;
    }

    /**
     * Có chặn ảnh hưởng của cỡ chữ hệ thống tới AndroidAutoSize hay không. Nếu là {@code true}, chữ trong app không thay đổi theo cỡ chữ hệ thống
     * Nếu là {@code false}, chữ thay đổi theo cỡ chữ hệ thống. Mặc định là {@code false}
     *
     * @return {@link #isExcludeFontScale}
     */
    public boolean isExcludeFontScale() {
        return isExcludeFontScale;
    }

    /**
     * Có chặn ảnh hưởng của cỡ chữ hệ thống tới AndroidAutoSize hay không. Nếu là {@code true}, chữ trong app không thay đổi theo cỡ chữ hệ thống
     * Nếu là {@code false}, chữ thay đổi theo cỡ chữ hệ thống. Mặc định là {@code false}
     *
     * @param excludeFontScale Có chặn hay không
     */
    public AutoSizeConfig setExcludeFontScale(boolean excludeFontScale) {
        isExcludeFontScale = excludeFontScale;
        return this;
    }

    /**
     * Tỉ lệ cỡ chữ riêng của app. AndroidAutoSize cho phép app tự chỉnh cỡ chữ toàn app, độc lập với cỡ chữ hệ thống
     * Chữ trong app phải dùng đơn vị sp thì mới có tác dụng
     *
     * @param fontScale Tỉ lệ phóng to chữ, đặt 0 để tắt
     */
    public AutoSizeConfig setPrivateFontScale(float fontScale) {
        privateFontScale = fontScale;
        return this;
    }

    /**
     * Tỉ lệ cỡ chữ riêng của app. AndroidAutoSize cho phép app tự chỉnh cỡ chữ toàn app, độc lập với cỡ chữ hệ thống
     * Chữ trong app phải dùng đơn vị sp thì mới có tác dụng
     *
     * @return Tỉ lệ cỡ chữ riêng của app
     */
    public float getPrivateFontScale() {
        return privateFontScale;
    }

    /**
     * Đặt chiều rộng màn hình
     *
     * @param screenWidth Chiều rộng màn hình
     */
    public AutoSizeConfig setScreenWidth(int screenWidth) {
        Preconditions.checkArgument(screenWidth > 0, "screenWidth must be > 0");
        mScreenWidth = screenWidth;
        return this;
    }

    /**
     * Đặt chiều cao màn hình
     *
     * @param screenHeight Chiều cao màn hình (phải gồm cả thanh trạng thái)
     */
    public AutoSizeConfig setScreenHeight(int screenHeight) {
        Preconditions.checkArgument(screenHeight > 0, "screenHeight must be > 0");
        mScreenHeight = screenHeight;
        return this;
    }

    /**
     * Đặt chiều rộng thiết kế cho toàn app
     *
     * @param designWidthInDp Chiều rộng thiết kế
     */
    public AutoSizeConfig setDesignWidthInDp(int designWidthInDp) {
        Preconditions.checkArgument(designWidthInDp > 0, "designWidthInDp must be > 0");
        mDesignWidthInDp = designWidthInDp;
        return this;
    }

    /**
     * Đặt chiều cao thiết kế cho toàn app
     *
     * @param designHeightInDp Chiều cao thiết kế
     */
    public AutoSizeConfig setDesignHeightInDp(int designHeightInDp) {
        Preconditions.checkArgument(designHeightInDp > 0, "designHeightInDp must be > 0");
        mDesignHeightInDp = designHeightInDp;
        return this;
    }

    /**
     * Đặt chiều cao thanh trạng thái
     *
     * @param statusBarHeight Chiều cao thanh trạng thái
     */
    public AutoSizeConfig setStatusBarHeight(int statusBarHeight) {
        Preconditions.checkArgument(statusBarHeight > 0, "statusBarHeight must be > 0");
        mStatusBarHeight = statusBarHeight;
        return this;
    }

    /**
     * Đọc thông tin Meta khai báo trong AndroidManifest
     * <p>
     * Example usage:
     * <pre>
     * <meta-data android:name="design_width_in_dp"
     *            android:value="360"/>
     * <meta-data android:name="design_height_in_dp"
     *            android:value="640"/>
     * </pre>
     *
     * @param context {@link Context}
     */
    private void getMetaData(final Context context) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                PackageManager packageManager = context.getPackageManager();
                ApplicationInfo applicationInfo;
                try {
                    applicationInfo = packageManager.getApplicationInfo(context
                            .getPackageName(), PackageManager.GET_META_DATA);
                    if (applicationInfo != null && applicationInfo.metaData != null) {
                        if (applicationInfo.metaData.containsKey(KEY_DESIGN_WIDTH_IN_DP)) {
                            mDesignWidthInDp = (int) applicationInfo.metaData.get(KEY_DESIGN_WIDTH_IN_DP);
                        }
                        if (applicationInfo.metaData.containsKey(KEY_DESIGN_HEIGHT_IN_DP)) {
                            mDesignHeightInDp = (int) applicationInfo.metaData.get(KEY_DESIGN_HEIGHT_IN_DP);
                        }
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}
