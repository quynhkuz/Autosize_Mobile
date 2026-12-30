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

import java.util.Locale;

import com.quynhkuz.autosize.external.ExternalAdaptInfo;
import com.quynhkuz.autosize.internal.CancelAdapt;
import com.quynhkuz.autosize.internal.CustomAdapt;
import com.quynhkuz.autosize.utils.AutoSizeLog;

/**
 * ================================================
 * Chiến lược co giãn màn hình mặc định, có thể đổi bằng {@link AutoSizeConfig#init(Application, boolean, AutoAdaptStrategy)}
 * và {@link AutoSizeConfig#setAutoAdaptStrategy(AutoAdaptStrategy)}
 *
 * @see AutoAdaptStrategy
 * Created by JessYan on 2018/8/9 15:57
 * ================================================
 */
public class DefaultAutoAdaptStrategy implements AutoAdaptStrategy {
    @Override
    public void applyAdapt(Object target, Activity activity) {

        //Kiểm tra đã bật chế độ co giãn cho thư viện bên thứ ba chưa. Nếu không gọi hàm nào của ExternalAdaptManager thì đoạn code dưới đây không chạy
        if (AutoSizeConfig.getInstance().getExternalAdaptManager().isRun()) {
            if (AutoSizeConfig.getInstance().getExternalAdaptManager().isCancelAdapt(target.getClass())) {
                AutoSizeLog.w(String.format(Locale.ENGLISH, "%s canceled the adaptation!", target.getClass().getName()));
                AutoSize.cancelAdapt(activity);
                return;
            } else {
                ExternalAdaptInfo info = AutoSizeConfig.getInstance().getExternalAdaptManager()
                        .getExternalAdaptInfoOfActivity(target.getClass());
                if (info != null) {
                    AutoSizeLog.d(String.format(Locale.ENGLISH, "%s used %s for adaptation!", target.getClass().getName(), ExternalAdaptInfo.class.getName()));
                    AutoSize.autoConvertDensityOfExternalAdaptInfo(activity, info);
                    return;
                }
            }
        }

        //Không được co giãn trang toàn màn hình của SDK quảng cáo (interstitial, rewarded...), nếu không quảng cáo sẽ bị lệch
        if (target instanceof Activity && AutoSizeConfig.getInstance().getExternalAdaptManager().isCancelAdaptOfAds(target.getClass())) {
            AutoSizeLog.w(String.format(Locale.ENGLISH, "%s is an ad, canceled the adaptation!", target.getClass().getName()));
            AutoSize.cancelAdapt(activity);
            return;
        }

        //Nếu target implement CancelAdapt nghĩa là không muốn co giãn, mọi hiệu ứng co giãn đều bị hủy
        if (target instanceof CancelAdapt) {
            AutoSizeLog.w(String.format(Locale.ENGLISH, "%s canceled the adaptation!", target.getClass().getName()));
            AutoSize.cancelAdapt(activity);
            return;
        }

        //Nếu target implement CustomAdapt nghĩa là target muốn tự khai báo thông số để thay đổi kết quả co giãn
        if (target instanceof CustomAdapt) {
            AutoSizeLog.d(String.format(Locale.ENGLISH, "%s implemented by %s!", target.getClass().getName(), CustomAdapt.class.getName()));
            AutoSize.autoConvertDensityOfCustomAdapt(activity, (CustomAdapt) target);
        } else {
            AutoSizeLog.d(String.format(Locale.ENGLISH, "%s used the global configuration.", target.getClass().getName()));
            AutoSize.autoConvertDensityOfGlobal(activity);
        }
    }
}
