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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.quynhkuz.autosize.AutoSizeConfig;
import com.quynhkuz.autosize.utils.Preconditions;

/**
 * ================================================
 * Quản lý thông tin và trạng thái co giãn của thư viện bên thứ ba, lấy qua {@link AutoSizeConfig#getExternalAdaptManager()}, không tự new
 * AndroidAutoSize dùng interface để mỗi {@link Activity} tự khai báo được thông số, nhờ đó mỗi {@link Activity} có thể tùy chỉnh kết quả co giãn
 * Nhưng không sửa được source của thư viện tải từ xa, nên không thể cho {@link Activity} của thư viện đó implement interface
 * {@link ExternalAdaptManager} giải quyết vấn đề này: khi khởi tạo dự án, chỉ cần truyền {@link Activity} của thư viện bên thứ ba vào {@link ExternalAdaptManager}
 * <p>
 * Created by JessYan on 2018/8/10 14:40
 * ================================================
 */
public class ExternalAdaptManager {
    /**
     * Tiền tố package của các SDK quảng cáo phổ biến, dùng để nhận diện {@link Activity} quảng cáo toàn màn hình như interstitial, rewarded
     */
    private static final String[] AD_PACKAGES = {
            "com.google.android.gms.ads.", "com.google.android.libraries.ads.", "com.applovin.",
            "com.unity3d.ads.", "com.unity3d.services.", "com.ironsource.", "com.facebook.ads.",
            "com.bytedance.sdk.openadsdk.", "com.mbridge.msdk.", "com.vungle.", "com.inmobi.ads.",
            "com.chartboost.sdk.", "com.fyber.inneractive.", "com.adcolony.sdk.", "com.anythink.",
            "com.qq.e.", "com.kwad.sdk.", "com.yandex.mobile.ads.", "sg.bigo.ads.", "com.moloco.sdk.",
            "com.startapp.sdk.", "com.my.target.", "com.smaato.sdk.", "com.pubmatic.sdk.", "com.amazon.device.ads."
    };
    private boolean isCancelAdaptOfAds = true;
    private List<String> mCancelAdaptList;
    private Map<String, ExternalAdaptInfo> mExternalAdaptInfos;
    private boolean isRun;

    /**
     * Thêm {@link Activity} của thư viện bên thứ ba không cần co giãn (không chỉ giới hạn ở thư viện bên thứ ba), {@link Activity} đó sẽ không bị co giãn
     * <p>
     * Có thể gọi nối tiếp, ví dụ:
     * {@link ExternalAdaptManager#addCancelAdaptOfActivity(Class)#addCancelAdaptOfActivity(Class)}
     *
     * @param targetClass {@link Activity} class, Fragment class
     */
    public synchronized ExternalAdaptManager addCancelAdaptOfActivity(Class<?> targetClass) {
        Preconditions.checkNotNull(targetClass, "targetClass == null");
        if (!isRun) {
            isRun = true;
        }
        if (mCancelAdaptList == null) {
            mCancelAdaptList = new ArrayList<>();
        }
        mCancelAdaptList.add(targetClass.getCanonicalName());
        return this;
    }

    /**
     * Thêm {@link Activity} của thư viện bên thứ ba cần thông số riêng (không chỉ giới hạn ở thư viện bên thứ ba), {@link Activity} đó sẽ co giãn theo thông số được cung cấp
     * Dùng hàm này khi thông số chung mặc định không đáp ứng được
     * <p>
     * Thường dùng cho Activity của thư viện bên thứ ba, vì kích thước thiết kế của thư viện có thể khác với dự án. Muốn trang của thư viện hiển thị chuẩn
     * thì phải cung cấp kích thước thiết kế của thư viện và chiều làm chuẩn (chiều rộng hay chiều cao)
     * Có thể không biết kích thước thiết kế của trang bên thứ ba, nên phải thử nhiều lần để có kết quả tốt nhất
     * AndroidAutoSize co giãn layout cùng tỉ lệ trên mọi thiết bị, nên chỉ cần tìm được kích thước phù hợp nhất trên một thiết bị
     * thì trang đó cũng hiển thị cùng tỉ lệ trên các thiết bị khác, vậy là đã xong việc co giãn trang của thư viện bên thứ ba
     * Ưu điểm của AndroidAutoSize là co giãn được trang của thư viện bên thứ ba mà không cần sửa source của nó
     * Điều kiện là layout của trang đó dùng dp và sp. Nếu layout dùng toàn px thì AndroidAutoSize không làm gì được
     * <p>
     * Có thể gọi nối tiếp, ví dụ:
     * {@link ExternalAdaptManager#addExternalAdaptInfoOfActivity(Class, ExternalAdaptInfo)#addExternalAdaptInfoOfActivity(Class, ExternalAdaptInfo)}
     *
     * @param targetClass {@link Activity} class, Fragment class
     * @param info        Thông số co giãn {@link ExternalAdaptInfo}
     */
    public synchronized ExternalAdaptManager addExternalAdaptInfoOfActivity(Class<?> targetClass, ExternalAdaptInfo info) {
        Preconditions.checkNotNull(targetClass, "targetClass == null");
        if (!isRun) {
            isRun = true;
        }
        if (mExternalAdaptInfos == null) {
            mExternalAdaptInfos = new HashMap<>(16);
        }
        mExternalAdaptInfos.put(targetClass.getCanonicalName(), info);
        return this;
    }

    /**
     * {@link Activity} này có trong danh sách hủy co giãn hay không. Nếu có thì {@link Activity} đó không bị co giãn
     *
     * @param targetClass {@link Activity} class, Fragment class
     * @return {@code true} là có, {@code false} là không
     */
    public synchronized boolean isCancelAdapt(Class<?> targetClass) {
        Preconditions.checkNotNull(targetClass, "targetClass == null");
        if (mCancelAdaptList == null) {
            return false;
        }
        return mCancelAdaptList.contains(targetClass.getCanonicalName());
    }

    /**
     * {@link Activity} này có thông số co giãn riêng hay không. Nếu có thì co giãn theo thông số đó
     *
     * @param targetClass {@link Activity} class, Fragment class
     * @return Nếu là {@code null} thì {@link Activity} này không có thông số co giãn riêng
     */
    public synchronized ExternalAdaptInfo getExternalAdaptInfoOfActivity(Class<?> targetClass) {
        Preconditions.checkNotNull(targetClass, "targetClass == null");
        if (mExternalAdaptInfos == null) {
            return null;
        }
        return mExternalAdaptInfos.get(targetClass.getCanonicalName());
    }

    /**
     * Có tự hủy co giãn cho trang toàn màn hình của các SDK quảng cáo phổ biến hay không, mặc định là {@code true}
     * WebView trong quảng cáo dùng density thật của thiết bị. Nếu trang quảng cáo bị co giãn, quảng cáo sẽ bị lệch, thừa khoảng trắng hoặc không phủ kín màn hình
     * Nếu đã khai báo thông số cho trang quảng cáo bằng {@link #addExternalAdaptInfoOfActivity(Class, ExternalAdaptInfo)} thì ưu tiên thông số đó
     *
     * @param cancelAdaptOfAds {@code true} là tự hủy, {@code false} là co giãn như các trang khác
     */
    public ExternalAdaptManager setCancelAdaptOfAds(boolean cancelAdaptOfAds) {
        isCancelAdaptOfAds = cancelAdaptOfAds;
        return this;
    }

    /**
     * {@link Activity} này có phải trang quảng cáo cần tự hủy co giãn hay không
     *
     * @param targetClass {@link Activity} class
     * @return {@code true} là cần hủy co giãn
     */
    public boolean isCancelAdaptOfAds(Class<?> targetClass) {
        Preconditions.checkNotNull(targetClass, "targetClass == null");
        if (isCancelAdaptOfAds) {
            for (String adPackage : AD_PACKAGES) {
                if (targetClass.getName().startsWith(adPackage)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Trình quản lý này đã chạy hay chưa
     *
     * @return {@code true} là đã chạy, {@code false} là chưa chạy
     */
    public boolean isRun() {
        return isRun;
    }

    /**
     * Đặt trạng thái chạy của trình quản lý
     *
     * @param run {@code true} là cho chạy, {@code false} là dừng
     */
    public ExternalAdaptManager setRun(boolean run) {
        isRun = run;
        return this;
    }
}
