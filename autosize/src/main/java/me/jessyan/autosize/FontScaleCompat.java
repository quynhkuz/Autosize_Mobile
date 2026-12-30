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
package me.jessyan.autosize;

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.WindowManager;

/**
 * 从 Android 14 开始, 当系统字体放大时, sp 会通过 {@link DisplayMetrics} 中隐藏的 fontScaleConverter 进行非线性换算
 * {@link DisplayMetrics#scaledDensity} 会被忽略, 导致 {@link AutoSizeConfig#setExcludeFontScale(boolean)}
 * 和 {@link AutoSizeConfig#setPrivateFontScale(float)} 失效
 * fontScaleConverter 不能直接访问, 但公开方法 {@link DisplayMetrics#setTo(DisplayMetrics)} 会一并复制它
 */
final class FontScaleCompat {
    private static final int ANDROID_14 = 34;

    private FontScaleCompat() {
        throw new IllegalStateException("you can't instantiate me!");
    }

    /**
     * 移除或恢复系统的非线性字体缩放, 其他值保持不变
     *
     * @param metrics 已经完成赋值的 {@link DisplayMetrics}
     * @param isFollowSystemFont {@code true} 为恢复, {@code false} 为移除
     */
    static void apply(DisplayMetrics metrics, boolean isFollowSystemFont) {
        if (Build.VERSION.SDK_INT < ANDROID_14) {
            return;
        }
        if (!isFollowSystemFont) {
            if (isNonLinear(metrics)) {
                //通过 Display 获取的 DisplayMetrics 不含 fontScaleConverter
                DisplayMetrics source = new DisplayMetrics();
                ((WindowManager) AutoSizeConfig.getInstance().getApplication().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getMetrics(source);
                replaceConverter(metrics, source);
            }
        } else if (isNonLinear(Resources.getSystem().getDisplayMetrics()) && !isNonLinear(metrics)) {
            DisplayMetrics source = new DisplayMetrics();
            source.setTo(Resources.getSystem().getDisplayMetrics());
            replaceConverter(metrics, source);
        }
    }

    /**
     * 小字号和大字号的缩放比例不同, 所以需要取两个值来判断 sp 是否由 {@link DisplayMetrics#scaledDensity} 决定
     */
    private static boolean isNonLinear(DisplayMetrics metrics) {
        return isNonLinear(metrics, 8) || isNonLinear(metrics, 100);
    }

    private static boolean isNonLinear(DisplayMetrics metrics, float sp) {
        float linear = sp * metrics.scaledDensity;
        return Math.abs(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, sp, metrics) - linear) > linear * 0.001f;
    }

    private static void replaceConverter(DisplayMetrics metrics, DisplayMetrics source) {
        source.widthPixels = metrics.widthPixels;
        source.heightPixels = metrics.heightPixels;
        source.density = metrics.density;
        source.densityDpi = metrics.densityDpi;
        source.scaledDensity = metrics.scaledDensity;
        source.xdpi = metrics.xdpi;
        source.ydpi = metrics.ydpi;
        metrics.setTo(source);
    }
}
