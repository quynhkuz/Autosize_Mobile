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

import android.content.Context;
import android.content.res.Resources;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.WindowManager;

/**
 * Từ Android 14, khi phóng to chữ hệ thống, sp được quy đổi không tuyến tính qua fontScaleConverter ẩn trong {@link DisplayMetrics}
 * {@link DisplayMetrics#scaledDensity} bị bỏ qua, khiến {@link AutoSizeConfig#setExcludeFontScale(boolean)}
 * và {@link AutoSizeConfig#setPrivateFontScale(float)} không có tác dụng
 * Không truy cập trực tiếp fontScaleConverter được, nhưng hàm public {@link DisplayMetrics#setTo(DisplayMetrics)} sẽ sao chép cả nó
 */
final class FontScaleCompat {
    private static final int ANDROID_14 = 34;

    private FontScaleCompat() {
        throw new IllegalStateException("you can't instantiate me!");
    }

    /**
     * Bỏ hoặc khôi phục cách phóng chữ không tuyến tính của hệ thống, các giá trị khác giữ nguyên
     *
     * @param metrics {@link DisplayMetrics} đã được gán giá trị xong
     * @param isFollowSystemFont {@code true} là khôi phục, {@code false} là bỏ
     */
    static void apply(DisplayMetrics metrics, boolean isFollowSystemFont) {
        if (Build.VERSION.SDK_INT < ANDROID_14) {
            return;
        }
        if (!isFollowSystemFont) {
            if (isNonLinear(metrics)) {
                //DisplayMetrics lấy qua Display không có fontScaleConverter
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
     * Chữ nhỏ và chữ lớn có tỉ lệ phóng khác nhau, nên phải thử hai giá trị để biết sp có được tính theo {@link DisplayMetrics#scaledDensity} hay không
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
