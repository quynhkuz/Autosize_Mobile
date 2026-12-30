/*
 * Copyright 2019 JessYan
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
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Looper;
import android.util.DisplayMetrics;

import com.quynhkuz.autosize.external.ExternalAdaptInfo;
import com.quynhkuz.autosize.external.ExternalAdaptManager;
import com.quynhkuz.autosize.internal.CustomAdapt;
import com.quynhkuz.autosize.utils.Preconditions;

/**
 * ================================================
 * Khi layout đang co giãn bình thường bỗng mất tác dụng hoặc hiển thị sai, hãy override trong {@link Activity} hiện tại hàm {@link Activity#getResources()} và gọi
 * hàm tương ứng của {@link AutoSizeCompat} để khắc phục
 * <p>
 * Created by JessYan on 2018/8/8 19:20
 * ================================================
 */
public final class AutoSizeCompat {
    private AutoSizeCompat() {
        throw new IllegalStateException("you can't instantiate me!");
    }

    /**
     * Co giãn theo thông số mặc định của AndroidAutoSize (thuộc tính Meta trong AndroidManifest)
     *
     * @param resources {@link Resources}
     */
    public static void autoConvertDensityOfGlobal(Resources resources) {
        if (AutoSizeConfig.getInstance().isBaseOnWidth()) {
            autoConvertDensityBaseOnWidth(resources, AutoSizeConfig.getInstance().getDesignWidthInDp());
        } else {
            autoConvertDensityBaseOnHeight(resources, AutoSizeConfig.getInstance().getDesignHeightInDp());
        }
    }

    /**
     * Co giãn theo thông số riêng của {@link Activity} hoặc Fragment
     *
     * @param resources   {@link Resources}
     * @param customAdapt {@link Activity} hoặc Fragment phải implement {@link CustomAdapt}
     */
    public static void autoConvertDensityOfCustomAdapt(Resources resources, CustomAdapt customAdapt) {
        Preconditions.checkNotNull(customAdapt, "customAdapt == null");
        float sizeInDp = customAdapt.getSizeInDp();

        //Nếu CustomAdapt#getSizeInDp() trả về 0 thì dùng kích thước thiết kế khai báo trong AndroidManifest
        if (sizeInDp <= 0) {
            if (customAdapt.isBaseOnWidth()) {
                sizeInDp = AutoSizeConfig.getInstance().getDesignWidthInDp();
            } else {
                sizeInDp = AutoSizeConfig.getInstance().getDesignHeightInDp();
            }
        }
        autoConvertDensity(resources, sizeInDp, customAdapt.isBaseOnWidth());
    }

    /**
     * Co giãn {@link Activity} hoặc Fragment của thư viện bên thứ ba theo thông số riêng
     *
     * @param resources         {@link Resources}
     * @param externalAdaptInfo Thông số co giãn cho {@link Activity} hoặc Fragment của thư viện bên thứ ba, dùng cùng với {@link ExternalAdaptManager#addExternalAdaptInfoOfActivity(Class, ExternalAdaptInfo)}
     */
    public static void autoConvertDensityOfExternalAdaptInfo(Resources resources, ExternalAdaptInfo externalAdaptInfo) {
        Preconditions.checkNotNull(externalAdaptInfo, "externalAdaptInfo == null");
        float sizeInDp = externalAdaptInfo.getSizeInDp();

        //Nếu ExternalAdaptInfo#getSizeInDp() trả về 0 thì dùng kích thước thiết kế khai báo trong AndroidManifest
        if (sizeInDp <= 0) {
            if (externalAdaptInfo.isBaseOnWidth()) {
                sizeInDp = AutoSizeConfig.getInstance().getDesignWidthInDp();
            } else {
                sizeInDp = AutoSizeConfig.getInstance().getDesignHeightInDp();
            }
        }
        autoConvertDensity(resources, sizeInDp, externalAdaptInfo.isBaseOnWidth());
    }

    /**
     * Co giãn theo chiều rộng
     *
     * @param resources       {@link Resources}
     * @param designWidthInDp Tổng chiều rộng của bản thiết kế
     */
    public static void autoConvertDensityBaseOnWidth(Resources resources, float designWidthInDp) {
        autoConvertDensity(resources, designWidthInDp, true);
    }

    /**
     * Co giãn theo chiều cao
     *
     * @param resources        {@link Resources}
     * @param designHeightInDp Tổng chiều cao của bản thiết kế
     */
    public static void autoConvertDensityBaseOnHeight(Resources resources, float designHeightInDp) {
        autoConvertDensity(resources, designHeightInDp, false);
    }

    /**
     * Phần cốt lõi của giải pháp Toutiao: dựa vào thiết bị hiện tại để tự tính và thay đổi ba giá trị {@link DisplayMetrics#density},
     * {@link DisplayMetrics#scaledDensity} và {@link DisplayMetrics#densityDpi}. Ngoài ra còn thay đổi {@link DisplayMetrics#xdpi}
     * để hỗ trợ các đơn vị {@code pt}, {@code in}, {@code mm}
     *
     * @param resources     {@link Resources}
     * @param sizeInDp      Kích thước thiết kế, đơn vị dp. Nếu {@param isBaseOnWidth} là {@code true},
     *                      {@param sizeInDp} là tổng chiều rộng của bản thiết kế. Nếu {@param isBaseOnWidth} là {@code false},
     *                      {@param sizeInDp} là tổng chiều cao của bản thiết kế
     * @param isBaseOnWidth {@code true} là co giãn theo chiều rộng, {@code false} là co giãn theo chiều cao
     * @see <a href="https://mp.weixin.qq.com/s/d9QCoBP6kV9VSWvVldVVwA">Giải pháp co giãn màn hình chính thức của Toutiao</a>
     */
    public static void autoConvertDensity(Resources resources, float sizeInDp, boolean isBaseOnWidth) {
        Preconditions.checkNotNull(resources, "resources == null");
        if (isNotMainThread()) {
            return;
        }

        float subunitsDesignSize = isBaseOnWidth ? AutoSizeConfig.getInstance().getUnitsManager().getDesignWidth()
                : AutoSizeConfig.getInstance().getUnitsManager().getDesignHeight();
        subunitsDesignSize = subunitsDesignSize > 0 ? subunitsDesignSize : sizeInDp;

        AutoSizeConfig config = AutoSizeConfig.getInstance();
        int screenWidth = config.getScreenWidth();
        int screenHeight = config.getScreenHeight();
        int screenSize = isBaseOnWidth ? screenWidth : screenHeight;

        //Ở đây chỉ có vài phép nhân chia nên không dùng cache, nếu không sẽ đọc phải giá trị cũ sau khi đổi tỉ lệ chữ hoặc kích thước màn hình
        float targetDensity = screenSize * 1.0f / sizeInDp;
        int targetDensityDpi = (int) (targetDensity * 160);
        float targetScaledDensity;
        if (config.getPrivateFontScale() > 0) {
            targetScaledDensity = targetDensity * config.getPrivateFontScale();
        } else {
            float systemFontScale = config.isExcludeFontScale() ? 1 : config.getInitScaledDensity() * 1.0f / config.getInitDensity();
            targetScaledDensity = targetDensity * systemFontScale;
        }
        float targetXdpi = screenSize * 1.0f / subunitsDesignSize;
        int targetScreenWidthDp = (int) (screenWidth / targetDensity);
        int targetScreenHeightDp = (int) (screenHeight / targetDensity);

        setDensity(resources, targetDensity, targetDensityDpi, targetScaledDensity, targetXdpi
                , !config.isExcludeFontScale() && config.getPrivateFontScale() <= 0);
        setScreenSizeDp(resources, targetScreenWidthDp, targetScreenHeightDp);
    }

    /**
     * Hủy co giãn
     *
     * @param resources {@link Resources}
     */
    public static void cancelAdapt(Resources resources) {
        if (isNotMainThread()) {
            return;
        }
        float initXdpi = AutoSizeConfig.getInstance().getInitXdpi();
        switch (AutoSizeConfig.getInstance().getUnitsManager().getSupportSubunits()) {
            case PT:
                initXdpi = initXdpi / 72f;
                break;
            case MM:
                initXdpi = initXdpi / 25.4f;
                break;
            default:
        }
        setDensity(resources, AutoSizeConfig.getInstance().getInitDensity()
                , AutoSizeConfig.getInstance().getInitDensityDpi()
                , AutoSizeConfig.getInstance().getInitScaledDensity()
                , initXdpi, true);
        setScreenSizeDp(resources
                , AutoSizeConfig.getInstance().getInitScreenWidthDp()
                , AutoSizeConfig.getInstance().getInitScreenHeightDp());
    }

    /**
     * {@link AutoSizeCompat} thường được gọi trong {@link android.app.Activity#getResources()}. Hệ thống và thư viện bên thứ ba có thể gọi từ bất kỳ thread nào hàm
     * {@link android.app.Activity#getResources()}, nên ở thread phụ chỉ bỏ qua việc co giãn chứ không ném lỗi. density chỉ được sửa trên main thread
     *
     * @return {@code true} nếu hiện không ở main thread
     */
    private static boolean isNotMainThread() {
        return Looper.myLooper() != Looper.getMainLooper();
    }

    /**
     * Gán giá trị cho các {@link DisplayMetrics}
     *
     * @param resources     {@link Resources}
     * @param density       {@link DisplayMetrics#density}
     * @param densityDpi    {@link DisplayMetrics#densityDpi}
     * @param scaledDensity {@link DisplayMetrics#scaledDensity}
     * @param xdpi          {@link DisplayMetrics#xdpi}
     * @param isFollowSystemFont Chữ có theo cỡ chữ hệ thống hay không, xem {@link FontScaleCompat}
     */
    private static void setDensity(Resources resources, float density, int densityDpi, float scaledDensity, float xdpi, boolean isFollowSystemFont) {
        DisplayMetrics activityDisplayMetrics = resources.getDisplayMetrics();
        setDensity(activityDisplayMetrics, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);
        DisplayMetrics appDisplayMetrics = AutoSizeConfig.getInstance().getApplication().getResources().getDisplayMetrics();
        setDensity(appDisplayMetrics, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);

        //Tương thích với MIUI
        DisplayMetrics activityDisplayMetricsOnMIUI = getMetricsOnMiui(resources);
        DisplayMetrics appDisplayMetricsOnMIUI = getMetricsOnMiui(AutoSizeConfig.getInstance().getApplication().getResources());

        if (activityDisplayMetricsOnMIUI != null) {
            setDensity(activityDisplayMetricsOnMIUI, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);
        }
        if (appDisplayMetricsOnMIUI != null) {
            setDensity(appDisplayMetricsOnMIUI, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);
        }
    }

    /**
     * Gán giá trị
     *
     * @param displayMetrics {@link DisplayMetrics}
     * @param density        {@link DisplayMetrics#density}
     * @param densityDpi     {@link DisplayMetrics#densityDpi}
     * @param scaledDensity  {@link DisplayMetrics#scaledDensity}
     * @param xdpi           {@link DisplayMetrics#xdpi}
     * @param isFollowSystemFont Chữ có theo cỡ chữ hệ thống hay không, xem {@link FontScaleCompat}
     */
    private static void setDensity(DisplayMetrics displayMetrics, float density, int densityDpi, float scaledDensity, float xdpi, boolean isFollowSystemFont) {
        if (AutoSizeConfig.getInstance().getUnitsManager().isSupportDP()) {
            displayMetrics.density = density;
            displayMetrics.densityDpi = densityDpi;
        }
        if (AutoSizeConfig.getInstance().getUnitsManager().isSupportSP()) {
            displayMetrics.scaledDensity = scaledDensity;
            FontScaleCompat.apply(displayMetrics, isFollowSystemFont);
        }
        switch (AutoSizeConfig.getInstance().getUnitsManager().getSupportSubunits()) {
            case NONE:
                break;
            case PT:
                displayMetrics.xdpi = xdpi * 72f;
                break;
            case IN:
                displayMetrics.xdpi = xdpi;
                break;
            case MM:
                displayMetrics.xdpi = xdpi * 25.4f;
                break;
            default:
        }
    }

    /**
     * Gán giá trị cho {@link Configuration}
     *
     * @param resources      {@link Resources}
     * @param screenWidthDp  {@link Configuration#screenWidthDp}
     * @param screenHeightDp {@link Configuration#screenHeightDp}
     */
    private static void setScreenSizeDp(Resources resources, int screenWidthDp, int screenHeightDp) {
        if (AutoSizeConfig.getInstance().getUnitsManager().isSupportDP() && AutoSizeConfig.getInstance().getUnitsManager().isSupportScreenSizeDP()) {
            Configuration activityConfiguration = resources.getConfiguration();
            setScreenSizeDp(activityConfiguration, screenWidthDp, screenHeightDp);

            Configuration appConfiguration = AutoSizeConfig.getInstance().getApplication().getResources().getConfiguration();
            setScreenSizeDp(appConfiguration, screenWidthDp, screenHeightDp);
        }
    }

    /**
     * Gán giá trị cho Configuration
     *
     * @param configuration  {@link Configuration}
     * @param screenWidthDp  {@link Configuration#screenWidthDp}
     * @param screenHeightDp {@link Configuration#screenHeightDp}
     */
    private static void setScreenSizeDp(Configuration configuration, int screenWidthDp, int screenHeightDp) {
        configuration.screenWidthDp = screenWidthDp;
        configuration.screenHeightDp = screenHeightDp;
    }

    /**
     * Sửa lỗi co giãn không có tác dụng trên MIUI7 + Android 5.1.1 do MIUI thay đổi framework (và một số rất ít máy dùng bản MIUI đó đã bỏ ART rồi cài XPosed)
     * Nguồn: https://github.com/Firedamp/Rudeness/blob/master/rudeness-sdk/src/main/java/com/bulong/rudeness/RudenessScreenHelper.java#L61:5
     *
     * @param resources {@link Resources}
     * @return {@link DisplayMetrics}, có thể là {@code null}
     */
    private static DisplayMetrics getMetricsOnMiui(Resources resources) {
        if (AutoSizeConfig.getInstance().isMiui() && AutoSizeConfig.getInstance().getTmpMetricsField() != null) {
            try {
                return (DisplayMetrics) AutoSizeConfig.getInstance().getTmpMetricsField().get(resources);
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}
