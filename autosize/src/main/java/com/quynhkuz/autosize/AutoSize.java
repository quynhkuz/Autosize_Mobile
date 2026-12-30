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
import android.app.Dialog;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.net.Uri;
import android.util.DisplayMetrics;
import android.view.View;

import java.util.Locale;

import com.quynhkuz.autosize.external.ExternalAdaptInfo;
import com.quynhkuz.autosize.external.ExternalAdaptManager;
import com.quynhkuz.autosize.internal.CancelAdapt;
import com.quynhkuz.autosize.internal.CustomAdapt;
import com.quynhkuz.autosize.utils.AutoSizeLog;
import com.quynhkuz.autosize.utils.Preconditions;

/**
 * ================================================
 * Các hàm cốt lõi để co giãn màn hình của AndroidAutoSize, dựa trên <a href="https://mp.weixin.qq.com/s/d9QCoBP6kV9VSWvVldVVwA">giải pháp chính thức của Toutiao</a>
 * Chỉ cần áp dụng cho một {@link Activity}, mọi Fragment, {@link Dialog} trong {@link Activity} đó và
 * các {@link View} tự viết đều được co giãn theo. Nếu không muốn co giãn một trang, hãy cho {@link Activity} đó implement {@link CancelAdapt}
 * <p>
 * Không giải pháp nào hoàn hảo, hãy cân nhắc giữa chi phí và lợi ích để chọn cách phù hợp nhất, rồi chấp nhận hạn chế của nó hoặc tự cải tiến
 * Cảm ơn đội kỹ thuật Toutiao, Zhang Hongyang và những người khác đã đóng góp cho việc co giãn màn hình trên Android
 * <p>
 * Created by JessYan on 2018/8/8 19:20
 * ================================================
 */
public final class AutoSize {
    private AutoSize() {
        throw new IllegalStateException("you can't instantiate me!");
    }

    /**
     * Kiểm tra AndroidAutoSize đã được khởi tạo chưa
     *
     * @return {@code false} nếu AndroidAutoSize chưa được khởi tạo, {@code true} nếu đã khởi tạo
     */
    public static boolean checkInit() {
        return AutoSizeConfig.getInstance().getInitDensity() != -1;
    }

    /**
     * AndroidAutoSize tự khởi tạo khi {@link InitProvider} được tạo, và {@link AutoSizeConfig#init(Application)}
     * chỉ được gọi một lần, gọi lại sẽ báo lỗi. Vì vậy {@link AutoSizeConfig#init(Application)} không để public và bên ngoài không gọi được
     * Tuy nhiên có phản hồi rằng trong một số trường hợp đặc biệt, {@link InitProvider} không được tạo bình thường nên AndroidAutoSize chưa khởi tạo xong
     * Hàm static này giúp khởi tạo AndroidAutoSize trong những trường hợp đó, chỉ cần gọi trong {@link Application#onCreate()}
     *
     * @param application {@link Application}
     */
    public static void checkAndInit(Application application) {
        if (!checkInit()) {
            AutoSizeConfig.getInstance()
                    .setLog(true)
                    .init(application)
                    .setUseDeviceSize(false);
        }
    }

    /**
     * Co giãn theo thông số mặc định của AndroidAutoSize (thuộc tính Meta trong AndroidManifest)
     *
     * @param activity {@link Activity}
     */
    public static void autoConvertDensityOfGlobal(Activity activity) {
        if (AutoSizeConfig.getInstance().isBaseOnWidth()) {
            autoConvertDensityBaseOnWidth(activity, AutoSizeConfig.getInstance().getDesignWidthInDp());
        } else {
            autoConvertDensityBaseOnHeight(activity, AutoSizeConfig.getInstance().getDesignHeightInDp());
        }
    }

    /**
     * Co giãn theo thông số riêng của {@link Activity} hoặc Fragment
     *
     * @param activity    {@link Activity}
     * @param customAdapt {@link Activity} hoặc Fragment phải implement {@link CustomAdapt}
     */
    public static void autoConvertDensityOfCustomAdapt(Activity activity, CustomAdapt customAdapt) {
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
        autoConvertDensity(activity, sizeInDp, customAdapt.isBaseOnWidth());
    }

    /**
     * Co giãn {@link Activity} hoặc Fragment của thư viện bên thứ ba theo thông số riêng
     *
     * @param activity          {@link Activity}
     * @param externalAdaptInfo Thông số co giãn cho {@link Activity} hoặc Fragment của thư viện bên thứ ba, dùng cùng với {@link ExternalAdaptManager#addExternalAdaptInfoOfActivity(Class, ExternalAdaptInfo)}
     */
    public static void autoConvertDensityOfExternalAdaptInfo(Activity activity, ExternalAdaptInfo externalAdaptInfo) {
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
        autoConvertDensity(activity, sizeInDp, externalAdaptInfo.isBaseOnWidth());
    }

    /**
     * Co giãn theo chiều rộng
     *
     * @param activity        {@link Activity}
     * @param designWidthInDp Tổng chiều rộng của bản thiết kế
     */
    public static void autoConvertDensityBaseOnWidth(Activity activity, float designWidthInDp) {
        autoConvertDensity(activity, designWidthInDp, true);
    }

    /**
     * Co giãn theo chiều cao
     *
     * @param activity         {@link Activity}
     * @param designHeightInDp Tổng chiều cao của bản thiết kế
     */
    public static void autoConvertDensityBaseOnHeight(Activity activity, float designHeightInDp) {
        autoConvertDensity(activity, designHeightInDp, false);
    }

    /**
     * Phần cốt lõi của giải pháp Toutiao: dựa vào thiết bị hiện tại để tự tính và thay đổi ba giá trị {@link DisplayMetrics#density},
     * {@link DisplayMetrics#scaledDensity} và {@link DisplayMetrics#densityDpi}. Ngoài ra còn thay đổi {@link DisplayMetrics#xdpi}
     * để hỗ trợ các đơn vị {@code pt}, {@code in}, {@code mm}
     *
     * @param activity      {@link Activity}
     * @param sizeInDp      Kích thước thiết kế, đơn vị dp. Nếu {@param isBaseOnWidth} là {@code true},
     *                      {@param sizeInDp} là tổng chiều rộng của bản thiết kế. Nếu {@param isBaseOnWidth} là {@code false},
     *                      {@param sizeInDp} là tổng chiều cao của bản thiết kế
     * @param isBaseOnWidth {@code true} là co giãn theo chiều rộng, {@code false} là co giãn theo chiều cao
     * @see <a href="https://mp.weixin.qq.com/s/d9QCoBP6kV9VSWvVldVVwA">Giải pháp co giãn màn hình chính thức của Toutiao</a>
     */
    public static void autoConvertDensity(Activity activity, float sizeInDp, boolean isBaseOnWidth) {
        Preconditions.checkNotNull(activity, "activity == null");
        Preconditions.checkMainThread();
        AutoSizeConfig.getInstance().correctScreenSize(activity);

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

        setDensity(activity, targetDensity, targetDensityDpi, targetScaledDensity, targetXdpi
                , !config.isExcludeFontScale() && config.getPrivateFontScale() <= 0);
        setScreenSizeDp(activity, targetScreenWidthDp, targetScreenHeightDp);

        AutoSizeLog.d(String.format(Locale.ENGLISH, "The %s has been adapted! \n%s Info: isBaseOnWidth = %s, %s = %f, %s = %f, targetDensity = %f, targetScaledDensity = %f, targetDensityDpi = %d, targetXdpi = %f, targetScreenWidthDp = %d, targetScreenHeightDp = %d"
                , activity.getClass().getName(), activity.getClass().getSimpleName(), isBaseOnWidth, isBaseOnWidth ? "designWidthInDp"
                        : "designHeightInDp", sizeInDp, isBaseOnWidth ? "designWidthInSubunits" : "designHeightInSubunits", subunitsDesignSize
                , targetDensity, targetScaledDensity, targetDensityDpi, targetXdpi, targetScreenWidthDp, targetScreenHeightDp));
    }

    /**
     * Hủy co giãn
     *
     * @param activity {@link Activity}
     */
    public static void cancelAdapt(Activity activity) {
        Preconditions.checkMainThread();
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
        setDensity(activity, AutoSizeConfig.getInstance().getInitDensity()
                , AutoSizeConfig.getInstance().getInitDensityDpi()
                , AutoSizeConfig.getInstance().getInitScaledDensity()
                , initXdpi, true);
        setScreenSizeDp(activity
                , AutoSizeConfig.getInstance().getInitScreenWidthDp()
                , AutoSizeConfig.getInstance().getInitScreenHeightDp());
    }

    /**
     * Khi app có nhiều process và cần co giãn ở tất cả các process, hãy gọi {@link #initCompatMultiProcess} lúc khởi tạo app
     * Nên tạo {@link Application} riêng rồi gọi trong {@link Application#onCreate()} hàm {@link #initCompatMultiProcess}
     *
     * @param context {@link Context}
     */
    public static void initCompatMultiProcess(Context context) {
        context.getContentResolver().query(Uri.parse("content://" + context.getPackageName() + ".autosize-init-provider"), null, null, null, null);
    }

    /**
     * Gán giá trị cho các {@link DisplayMetrics}
     *
     * @param activity      {@link Activity}
     * @param density       {@link DisplayMetrics#density}
     * @param densityDpi    {@link DisplayMetrics#densityDpi}
     * @param scaledDensity {@link DisplayMetrics#scaledDensity}
     * @param xdpi          {@link DisplayMetrics#xdpi}
     * @param isFollowSystemFont Chữ có theo cỡ chữ hệ thống hay không, xem {@link FontScaleCompat}
     */
    private static void setDensity(Activity activity, float density, int densityDpi, float scaledDensity, float xdpi, boolean isFollowSystemFont) {
        DisplayMetrics activityDisplayMetrics = activity.getResources().getDisplayMetrics();
        setDensity(activityDisplayMetrics, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);
        DisplayMetrics appDisplayMetrics = AutoSizeConfig.getInstance().getApplication().getResources().getDisplayMetrics();
        setDensity(appDisplayMetrics, density, densityDpi, scaledDensity, xdpi, isFollowSystemFont);

        //Tương thích với MIUI
        DisplayMetrics activityDisplayMetricsOnMIUI = getMetricsOnMiui(activity.getResources());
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
     * @param activity       {@link Activity}
     * @param screenWidthDp  {@link Configuration#screenWidthDp}
     * @param screenHeightDp {@link Configuration#screenHeightDp}
     */
    private static void setScreenSizeDp(Activity activity, int screenWidthDp, int screenHeightDp) {
        if (AutoSizeConfig.getInstance().getUnitsManager().isSupportDP() && AutoSizeConfig.getInstance().getUnitsManager().isSupportScreenSizeDP()) {
            Configuration activityConfiguration = activity.getResources().getConfiguration();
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
