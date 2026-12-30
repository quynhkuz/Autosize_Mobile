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
package com.quynhkuz.autosize.internal;

import android.app.Activity;

/**
 * ================================================
 * Nếu một trang không muốn dùng thông số mặc định của AndroidAutoSize, hãy cho {@link Activity} của trang đó implement interface này
 * Implement interface này để tự khai báo các thông số co giãn, từ đó thay đổi kết quả hiển thị
 * <p>
 * Created by JessYan on 2018/8/9 10:25
 * ================================================
 */
public interface CustomAdapt {

    /**
     * Có co giãn theo chiều rộng hay không (để hiển thị đúng trên các màn hình có tỉ lệ khác nhau, chỉ chọn được chiều rộng hoặc chiều cao làm chuẩn)
     *
     * @return {@code true} là theo chiều rộng, {@code false} là theo chiều cao
     */
    boolean isBaseOnWidth();

    /**
     * Trả về kích thước thiết kế, đơn vị dp
     * {@link #getSizeInDp} phải dùng cùng {@link #isBaseOnWidth()} theo quy tắc sau:
     * Nếu {@link #isBaseOnWidth()} trả về {@code true} thì {@link #getSizeInDp} phải trả về tổng chiều rộng của bản thiết kế
     * Nếu {@link #isBaseOnWidth()} trả về {@code false} thì {@link #getSizeInDp} phải trả về tổng chiều cao của bản thiết kế
     * Nếu muốn tiếp tục dùng kích thước thiết kế khai báo trong AndroidManifest thì {@link #getSizeInDp} trả về {@code 0}
     *
     * @return Kích thước thiết kế, đơn vị dp
     */
    float getSizeInDp();
}
