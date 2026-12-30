# Autosize Mobile

[![JitPack](https://jitpack.io/v/quynhkuz/Autosize_Mobile.svg)](https://jitpack.io/#quynhkuz/Autosize_Mobile)

Thư viện giúp giao diện Android giữ đúng tỉ lệ so với bản thiết kế trên mọi kích thước màn hình. Bạn chỉ cần khai báo kích thước bản thiết kế, sau đó dùng `dp` và `sp` như bình thường.

- Hỗ trợ Android 4.0 (API 14) trở lên, dùng được với cả AndroidX và Support Library.
- Tự khởi động cùng app, không cần gọi hàm khởi tạo.
- Không làm lệch quảng cáo toàn màn hình (interstitial, rewarded).

## Cài đặt

**1.** Thêm JitPack vào `settings.gradle`:

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

**2.** Thêm thư viện vào `app/build.gradle`:

```groovy
dependencies {
    implementation 'com.github.quynhkuz:Autosize_Mobile:v2.0.0'
}
```

Nếu dùng file `.kts`:

```kotlin
maven { url = uri("https://jitpack.io") }
implementation("com.github.quynhkuz:Autosize_Mobile:v2.0.0")
```

### Chuyển từ bản cũ

Từ bản `v2.0.0`, tên package đổi từ `me.jessyan.autosize` thành `com.quynhkuz.autosize`. Nếu app đang dùng bản `v1.2.3` hoặc `me.jessyan:autosize`:

1. Xóa dòng `me.jessyan:autosize` trong `build.gradle`, nếu không hai bản sẽ cùng chạy trong app.
2. Trong Android Studio, nhấn **Ctrl + Shift + R**, thay toàn bộ `me.jessyan.autosize` bằng `com.quynhkuz.autosize`.

Phần khai báo `design_width_in_dp` và `design_height_in_dp` trong Manifest giữ nguyên.

## Bắt đầu

Khai báo kích thước bản thiết kế (đơn vị dp) trong `AndroidManifest.xml`:

```xml
<application>
    <meta-data
        android:name="design_width_in_dp"
        android:value="360" />
    <meta-data
        android:name="design_height_in_dp"
        android:value="640" />
</application>
```

Vậy là xong. Mặc định, giao diện co giãn theo **chiều rộng**: với khai báo ở trên, một View rộng `180dp` luôn chiếm đúng nửa chiều rộng màn hình.

Nếu bản thiết kế tính bằng px, đổi sang dp theo công thức `dp = px / (dpi / 160)`. Ví dụ bản thiết kế 1080 x 1920 px ở 480 dpi là 360 x 640 dp.

## Quảng cáo

Trang quảng cáo toàn màn hình được tự động bỏ qua, không bị co giãn. Khi quảng cáo đóng, trang bên dưới được tính lại kích thước.

Các SDK được nhận diện sẵn gồm AdMob, AppLovin, Unity Ads, ironSource, Meta, Pangle, Mintegral, Vungle, InMobi, Chartboost và một số SDK khác. Danh sách đầy đủ nằm ở `AD_PACKAGES` trong [ExternalAdaptManager.java](autosize/src/main/java/com/quynhkuz/autosize/external/ExternalAdaptManager.java). Hiện mới chạy thử thực tế với AdMob.

Nếu SDK bạn dùng chưa có trong danh sách, thêm Activity quảng cáo của SDK đó:

```java
AutoSizeConfig.getInstance().getExternalAdaptManager()
        .addCancelAdaptOfActivity(TenAdActivity.class);
```

Muốn tắt tính năng tự bỏ qua quảng cáo:

```java
AutoSizeConfig.getInstance().getExternalAdaptManager()
        .setCancelAdaptOfAds(false);
```

## Tùy chỉnh từng màn hình

### Dùng kích thước thiết kế riêng

Cho Activity implement `CustomAdapt`:

```java
public class MyActivity extends AppCompatActivity implements CustomAdapt {

    // true: co giãn theo chiều rộng, false: theo chiều cao
    @Override
    public boolean isBaseOnWidth() {
        return false;
    }

    // Kích thước thiết kế theo chiều đã chọn, trả về 0 để dùng giá trị trong Manifest
    @Override
    public float getSizeInDp() {
        return 667;
    }
}
```

### Không co giãn một màn hình

```java
public class MyActivity extends AppCompatActivity implements CancelAdapt {
}
```

### Fragment

`CustomAdapt` và `CancelAdapt` cũng dùng được cho Fragment, nhưng phải bật trước:

```java
AutoSizeConfig.getInstance().setCustomFragment(true);
```

### Màn hình của thư viện khác

Khi không sửa được code của Activity, khai báo kích thước thiết kế từ bên ngoài:

```java
AutoSizeConfig.getInstance().getExternalAdaptManager()
        .addExternalAdaptInfoOfActivity(OtherActivity.class, new ExternalAdaptInfo(true, 400));
```

## Cấu hình chung

Đặt trong `Application#onCreate()`:

```java
AutoSizeConfig.getInstance()
        .setBaseOnWidth(true)
        .setExcludeFontScale(true)
        .setLog(false);
```

| Hàm | Tác dụng | Mặc định |
| --- | --- | --- |
| `setBaseOnWidth(boolean)` | `true`: co giãn theo chiều rộng, `false`: theo chiều cao | `true` |
| `setUseDeviceSize(boolean)` | Chiều cao màn hình có tính cả thanh trạng thái hay không | `true` |
| `setExcludeFontScale(boolean)` | Không cho cỡ chữ hệ thống ảnh hưởng tới app | `false` |
| `setPrivateFontScale(float)` | Tỉ lệ cỡ chữ riêng của app, `0` là tắt | `0` |
| `setCustomFragment(boolean)` | Cho phép tùy chỉnh từng Fragment | `false` |
| `setLog(boolean)` | In log để kiểm tra | `false` |
| `stop(Activity)` / `restart()` | Tạm dừng / chạy lại thư viện | |

Nếu app chạy nhiều process, gọi thêm trong `Application#onCreate()`:

```java
AutoSize.initCompatMultiProcess(this);
```

## Dùng pt, in hoặc mm thay cho dp

Cách này không thay đổi `dp` và `sp`, nên ít ảnh hưởng tới các thư viện khác. Bạn có thể khai báo thẳng kích thước px của bản thiết kế trong Manifest (ví dụ 1080 và 1920), rồi viết layout bằng đơn vị đã chọn:

```java
AutoSizeConfig.getInstance().getUnitsManager()
        .setSupportDP(false)
        .setSupportSP(false)
        .setSupportSubunits(Subunits.MM);
```

```xml
<!-- Rộng bằng nửa bản thiết kế 1080px -->
<View
    android:layout_width="540mm"
    android:layout_height="200mm" />
```

## Lỗi thường gặp

**Giao diện thỉnh thoảng trở về kích thước cũ**, ví dụ sau khi mở WebView. Thêm vào Activity bị lỗi:

```java
@Override
public Resources getResources() {
    AutoSizeCompat.autoConvertDensityOfGlobal(super.getResources());
    return super.getResources();
}
```

**Báo lỗi không tìm thấy `me.jessyan.autosize`:** app còn `import` theo tên cũ, xem mục [Chuyển từ bản cũ](#chuyển-từ-bản-cũ).

**Chưa xử lý được:** một số máy Samsung chạy Android 14 bị lỗi bàn phím; màn hình gập và Jetpack Compose chưa được hỗ trợ đầy đủ.

## Phát triển thư viện

Cần JDK 17 trở lên.

```bash
./gradlew :autosize:testDebugUnitTest      # chạy test
./gradlew :autosize:assembleRelease        # build file .aar
```

Ra bản mới: đổi `versionName` trong `build.gradle`, commit, rồi tạo tag mới. JitPack sẽ build khi có app dùng tag đó lần đầu.

```bash
git push origin main
git tag v2.0.1
git push origin v2.0.1
```

## Giấy phép

[Apache License 2.0](LICENSE). Phát triển tiếp từ [AndroidAutoSize](https://github.com/JessYanCoding/AndroidAutoSize), Copyright 2018 JessYan. Các thay đổi so với bản gốc: sửa lỗi hiển thị quảng cáo, xoay màn hình và cỡ chữ, đổi tên package, dịch chú thích sang tiếng Việt.
