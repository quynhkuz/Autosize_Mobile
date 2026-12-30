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
package com.quynhkuz.autosize.external;

import android.app.Activity;
import android.os.Parcel;
import android.os.Parcelable;

/**
 * ================================================
 * {@link ExternalAdaptInfo} lưu thông số co giãn cho thư viện bên thứ ba. Mặc định AndroidAutoSize co giãn mọi module trong dự án,
 * kể cả {@link Activity} của thư viện bên thứ ba. Nhưng thông số của thư viện đó có thể khác với dự án, khiến kết quả hiển thị khác xa mong muốn
 * Vì vậy cần cung cấp thông số riêng của thư viện đó cho AndroidAutoSize để co giãn cho đúng
 * <p>
 * Created by JessYan on 2018/8/9 18:19
 * ================================================
 */
public class ExternalAdaptInfo implements Parcelable {
    /**
     * Có co giãn theo chiều rộng hay không (để hiển thị đúng trên các màn hình có tỉ lệ khác nhau, chỉ chọn được chiều rộng hoặc chiều cao làm chuẩn)
     * {@code true} là theo chiều rộng, {@code false} là theo chiều cao
     */
    private boolean isBaseOnWidth;
    /**
     * Kích thước thiết kế, đơn vị dp (có thể không biết kích thước thiết kế của thư viện bên thứ ba, nên phải thử nhiều lần để có kết quả tốt nhất)
     * {@link #sizeInDp} phải dùng cùng {@link #isBaseOnWidth} theo quy tắc sau:
     * Nếu {@link #isBaseOnWidth} là {@code true} thì {@link #sizeInDp} là tổng chiều rộng của bản thiết kế
     * Nếu {@link #isBaseOnWidth} là {@code false} thì {@link #sizeInDp} là tổng chiều cao của bản thiết kế
     * Nếu muốn tiếp tục dùng kích thước thiết kế khai báo trong AndroidManifest thì đặt {@link #sizeInDp} là {@code 0}
     */
    private float sizeInDp;

    public ExternalAdaptInfo(boolean isBaseOnWidth) {
        this.isBaseOnWidth = isBaseOnWidth;
    }

    public ExternalAdaptInfo(boolean isBaseOnWidth, float sizeInDp) {
        this.isBaseOnWidth = isBaseOnWidth;
        this.sizeInDp = sizeInDp;
    }

    public boolean isBaseOnWidth() {
        return isBaseOnWidth;
    }

    public void setBaseOnWidth(boolean baseOnWidth) {
        isBaseOnWidth = baseOnWidth;
    }

    public float getSizeInDp() {
        return sizeInDp;
    }

    public void setSizeInDp(float sizeInDp) {
        this.sizeInDp = sizeInDp;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(this.isBaseOnWidth ? (byte) 1 : (byte) 0);
        dest.writeFloat(this.sizeInDp);
    }

    protected ExternalAdaptInfo(Parcel in) {
        this.isBaseOnWidth = in.readByte() != 0;
        this.sizeInDp = in.readFloat();
    }

    public static final Creator<ExternalAdaptInfo> CREATOR = new Creator<ExternalAdaptInfo>() {
        @Override
        public ExternalAdaptInfo createFromParcel(Parcel source) {
            return new ExternalAdaptInfo(source);
        }

        @Override
        public ExternalAdaptInfo[] newArray(int size) {
            return new ExternalAdaptInfo[size];
        }
    };

    @Override
    public String toString() {
        return "ExternalAdaptInfo{" +
                "isBaseOnWidth=" + isBaseOnWidth +
                ", sizeInDp=" + sizeInDp +
                '}';
    }
}
