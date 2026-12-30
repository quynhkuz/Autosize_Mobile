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
import android.util.DisplayMetrics;

/**
 * ================================================
 * Chiến lược co giãn màn hình, có thể đổi bằng {@link AutoSizeConfig#init(Application, boolean, AutoAdaptStrategy)}
 * và {@link AutoSizeConfig#setAutoAdaptStrategy(AutoAdaptStrategy)}
 *
 * @see DefaultAutoAdaptStrategy
 * Created by JessYan on 2018/8/9 15:13
 * ================================================
 */
public interface AutoAdaptStrategy {

    /**
     * Bắt đầu co giãn màn hình
     *
     * @param target   Đối tượng cần co giãn (có thể là {@link Activity} hoặc Fragment)
     * @param activity {@link Activity} hiện tại, cần có để sửa {@link DisplayMetrics#density}
     */
    void applyAdapt(Object target, Activity activity);
}
