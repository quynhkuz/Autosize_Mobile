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

import com.quynhkuz.autosize.utils.Preconditions;

/**
 * ================================================
 * Quản lý các đơn vị mà AndroidAutoSize hỗ trợ, gồm năm đơn vị (dp, sp, pt, in, mm)
 * dp và sp là hai đơn vị phổ biến, là đơn vị chính của AndroidAutoSize và được hỗ trợ mặc định
 * pt, in, mm là ba đơn vị ít gặp, chỉ chọn được một trong ba làm đơn vị phụ, dùng cùng với dp và sp
 * Đơn vị phụ giúp tránh việc sửa {@link DisplayMetrics#density} gây ảnh hưởng xấu tới các View của hệ thống hoặc thư viện bên thứ ba dùng dp
 * Chọn đơn vị nào thì dùng đơn vị đó trong file layout
 * <p>
 * Có thể tắt hoặc bật lại hai đơn vị chính và một đơn vị phụ bất cứ lúc nào bằng các hàm bên dưới
 * Nếu muốn tránh hoàn toàn việc sửa {@link DisplayMetrics#density} gây ảnh hưởng xấu tới các View của hệ thống hoặc thư viện bên thứ ba dùng dp
 * thì đặt cả {@link #setSupportDP} và {@link #setSupportSP} là {@code false} để ngừng hỗ trợ hai đơn vị chính (sp ít ảnh hưởng tới thư viện bên thứ ba nên có thể không cần tắt)
 * rồi gọi {@link #setSupportSubunits} để chọn một trong ba đơn vị ít gặp làm đơn vị phụ (ba đơn vị cho kết quả như nhau, chọn cái nào cũng được)
 * Sau đó chỉ dùng đơn vị phụ này trong file layout, như vậy sẽ tránh hoàn toàn các vấn đề do sửa {@link DisplayMetrics#density}
 * Lý do là dp và sp rất phổ biến trong các View của hệ thống và thư viện bên thứ ba, còn ba đơn vị kia thì rất ít gặp
 * <p>
 * Created by JessYan on 2018/8/28 10:21
 * ================================================
 */
public class UnitsManager {
    /**
     * Tổng chiều rộng của bản thiết kế, nên dùng đơn vị px. Dùng khi chuyển dự án cũ từ đơn vị chính sang đơn vị phụ hoặc ngược lại
     * Khi dùng đơn vị chính, nên khai báo kích thước thiết kế theo dp trong AndroidManifest, ví dụ 360 * 640
     * Còn với đơn vị phụ, có thể khai báo thẳng kích thước px của bản thiết kế trong AndroidManifest, ví dụ 1080 * 1920
     * Nhưng AndroidManifest chỉ khai báo được một bộ kích thước, và đã dùng cho đơn vị chính
     * Vì vậy khi dự án dùng cả đơn vị phụ và đơn vị chính với kích thước thiết kế khác nhau, cần lưu kích thước của đơn vị phụ trong {@link UnitsManager}
     */
    private float mDesignWidth;
    /**
     * Tổng chiều cao của bản thiết kế, nên dùng đơn vị px. Dùng khi chuyển dự án cũ từ đơn vị chính sang đơn vị phụ hoặc ngược lại
     * Khi dùng đơn vị chính, nên khai báo kích thước thiết kế theo dp trong AndroidManifest, ví dụ 360 * 640
     * Còn với đơn vị phụ, có thể khai báo thẳng kích thước px của bản thiết kế trong AndroidManifest, ví dụ 1080 * 1920
     * Nhưng AndroidManifest chỉ khai báo được một bộ kích thước, và đã dùng cho đơn vị chính
     * Vì vậy khi dự án dùng cả đơn vị phụ và đơn vị chính với kích thước thiết kế khác nhau, cần lưu kích thước của đơn vị phụ trong {@link UnitsManager}
     */
    private float mDesignHeight;
    /**
     * Có hỗ trợ đơn vị dp hay không, mặc định có
     */
    private boolean isSupportDP = true;
    /**
     * Có hỗ trợ đơn vị sp hay không, mặc định có
     */
    private boolean isSupportSP = true;
    /**
     * Đơn vị phụ đang dùng, mặc định không dùng
     */
    private Subunits mSupportSubunits = Subunits.NONE;
    /**
     * Có hỗ trợ sửa ScreenSizeDp hay không, mặc định không
     */
    private boolean isSupportScreenSizeDP = false;

    /**
     * Đặt kích thước bản thiết kế
     *
     * @param designWidth  Tổng chiều rộng của bản thiết kế, nên dùng đơn vị px
     * @param designHeight Tổng chiều cao của bản thiết kế, nên dùng đơn vị px
     * @return {@link UnitsManager}
     * @see #mDesignWidth Xem chú thích của trường này
     * @see #mDesignHeight Xem chú thích của trường này
     */
    public UnitsManager setDesignSize(float designWidth, float designHeight) {
        setDesignWidth(designWidth);
        setDesignHeight(designHeight);
        return this;
    }

    /**
     * Trả về {@link #mDesignWidth}
     *
     * @return {@link #mDesignWidth}
     */
    public float getDesignWidth() {
        return mDesignWidth;
    }

    /**
     * Đặt tổng chiều rộng của bản thiết kế, nên dùng đơn vị px
     *
     * @param designWidth Tổng chiều rộng của bản thiết kế, nên dùng đơn vị px
     * @return {@link UnitsManager}
     * @see #mDesignWidth Xem chú thích của trường này
     */
    public UnitsManager setDesignWidth(float designWidth) {
        Preconditions.checkArgument(designWidth > 0, "designWidth must be > 0");
        mDesignWidth = designWidth;
        return this;
    }

    /**
     * Trả về {@link #mDesignHeight}
     *
     * @return {@link #mDesignHeight}
     */
    public float getDesignHeight() {
        return mDesignHeight;
    }

    /**
     * Đặt tổng chiều cao của bản thiết kế, nên dùng đơn vị px
     *
     * @param designHeight Tổng chiều cao của bản thiết kế, nên dùng đơn vị px
     * @return {@link UnitsManager}
     * @see #mDesignHeight Xem chú thích của trường này
     */
    public UnitsManager setDesignHeight(float designHeight) {
        Preconditions.checkArgument(designHeight > 0, "designHeight must be > 0");
        mDesignHeight = designHeight;
        return this;
    }

    /**
     * Có hỗ trợ đơn vị dp hay không, mặc định có, xem chú thích của lớp {@link UnitsManager}
     *
     * @return {@code true} là có, {@code false} là không
     */
    public boolean isSupportDP() {
        return isSupportDP;
    }

    /**
     * Đặt AndroidAutoSize có hỗ trợ đơn vị dp hay không, mặc định có, xem chú thích của lớp {@link UnitsManager}
     *
     * @param supportDP {@code true} là có, {@code false} là không
     */
    public UnitsManager setSupportDP(boolean supportDP) {
        isSupportDP = supportDP;
        return this;
    }

    /**
     * Có hỗ trợ đơn vị sp hay không, mặc định có, xem chú thích của lớp {@link UnitsManager}
     *
     * @return {@code true} là có, {@code false} là không
     */
    public boolean isSupportSP() {
        return isSupportSP;
    }

    /**
     * Đặt AndroidAutoSize có hỗ trợ đơn vị sp hay không, mặc định có, xem chú thích của lớp {@link UnitsManager}
     *
     * @param supportSP {@code true} là có, {@code false} là không
     */
    public UnitsManager setSupportSP(boolean supportSP) {
        isSupportSP = supportSP;
        return this;
    }

    /**
     * Đơn vị phụ của AndroidAutoSize, mặc định là {@link Subunits#NONE}, tức là không dùng đơn vị phụ, xem chú thích của lớp {@link UnitsManager}
     *
     * @return {@link Subunits}
     */
    public Subunits getSupportSubunits() {
        return mSupportSubunits;
    }

    /**
     * Có hỗ trợ sửa ScreenSizeDp hay không, mặc định không, xem chú thích của lớp {@link UnitsManager}
     *
     * @return {@code true} là có, {@code false} là không
     */
    public boolean isSupportScreenSizeDP() {
        return isSupportScreenSizeDP;
    }

    /**
     * Đặt AndroidAutoSize có hỗ trợ sửa ScreenSizeDp hay không, mặc định không, xem chú thích của lớp {@link UnitsManager}
     *
     * @param supportScreenSizeDP {@code true} là có, {@code false} là không
     */
    public UnitsManager setSupportScreenSizeDP(boolean supportScreenSizeDP) {
        isSupportScreenSizeDP = supportScreenSizeDP;
        return this;
    }

    /**
     * Chọn đơn vị phụ cho AndroidAutoSize, chỉ chọn một trong ba đơn vị ít gặp pt, in, mm, cả ba cho kết quả như nhau
     * Chọn đơn vị nào cũng được
     * Mặc định là {@link Subunits#NONE}, tức là không dùng đơn vị phụ, xem chú thích của lớp {@link UnitsManager}
     *
     * @param supportSubunits {@link Subunits}
     */
    public UnitsManager setSupportSubunits(Subunits supportSubunits) {
        mSupportSubunits = Preconditions.checkNotNull(supportSubunits,
                "The supportSubunits can not be null, use Subunits.NONE instead");
        return this;
    }
}
