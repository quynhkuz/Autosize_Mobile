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
package com.quynhkuz.autosize.unit;

import android.util.DisplayMetrics;

/**
 * ================================================
 * AndroidAutoSize hỗ trợ một số đơn vị ít gặp trên Android làm đơn vị phụ, để tránh việc sửa {@link DisplayMetrics#density}
 * gây ảnh hưởng xấu tới các View của hệ thống hoặc thư viện bên thứ ba dùng dp
 * <p>
 * Created by JessYan on 2018/8/28 10:27
 * ================================================
 */
public enum Subunits {
    /**
     * Không dùng đơn vị phụ
     */
    NONE,
    /**
     * Đơn vị pt
     *
     * @see android.util.TypedValue#COMPLEX_UNIT_PT
     */
    PT,
    /**
     * Đơn vị in
     *
     * @see android.util.TypedValue#COMPLEX_UNIT_IN
     */
    IN,
    /**
     * Đơn vị mm
     *
     * @see android.util.TypedValue#COMPLEX_UNIT_MM
     */
    MM
}
