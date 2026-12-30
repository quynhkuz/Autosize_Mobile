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

/**
 * ================================================
 * Listener theo dõi các sự kiện khi co giãn màn hình
 * <p>
 * Created by JessYan on 2018/10/30 16:29
 * ================================================
 */
public interface onAdaptListener {
    /**
     * Được gọi trước khi co giãn màn hình
     *
     * @param target   Đối tượng cần co giãn (có thể là {@link Activity} hoặc Fragment)
     * @param activity {@link Activity} hiện tại
     */
    void onAdaptBefore(Object target, Activity activity);

    /**
     * Được gọi sau khi co giãn màn hình
     *
     * @param target   Đối tượng cần co giãn (có thể là {@link Activity} hoặc Fragment)
     * @param activity {@link Activity} hiện tại
     */
    void onAdaptAfter(Object target, Activity activity);
}
