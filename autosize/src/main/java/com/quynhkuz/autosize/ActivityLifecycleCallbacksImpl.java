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
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;

import static com.quynhkuz.autosize.AutoSizeConfig.DEPENDENCY_ANDROIDX;
import static com.quynhkuz.autosize.AutoSizeConfig.DEPENDENCY_SUPPORT;

/**
 * ================================================
 * {@link ActivityLifecycleCallbacksImpl} thay cho cách truyền thống là chèn code co giãn vào BaseActivity
 * {@link ActivityLifecycleCallbacksImpl} hoạt động tương tự AOP: ít can thiệp vào code của app, dễ quản lý tập trung, dễ mở rộng, và co giãn được cả {@link Activity} của thư viện bên thứ ba
 * <p>
 * Created by JessYan on 2018/8/8 14:32
 * ================================================
 */
public class ActivityLifecycleCallbacksImpl implements Application.ActivityLifecycleCallbacks {
    /**
     * Chiến lược co giãn màn hình
     */
    private AutoAdaptStrategy mAutoAdaptStrategy;
    /**
     * Cho phép Fragment tự khai báo thông số co giãn
     */
    private FragmentLifecycleCallbacksImpl mFragmentLifecycleCallbacks;
    private FragmentLifecycleCallbacksImplToAndroidx mFragmentLifecycleCallbacksToAndroidx;

    /**
     * {@link Activity} được co giãn gần nhất
     */
    private WeakReference<Activity> mLastActivity = new WeakReference<>(null);
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private boolean isPendingAdapt;

    public ActivityLifecycleCallbacksImpl(AutoAdaptStrategy autoAdaptStrategy) {
        if (DEPENDENCY_ANDROIDX) {
            mFragmentLifecycleCallbacksToAndroidx = new FragmentLifecycleCallbacksImplToAndroidx(autoAdaptStrategy);
        } else if (DEPENDENCY_SUPPORT){
            mFragmentLifecycleCallbacks = new FragmentLifecycleCallbacksImpl(autoAdaptStrategy);
        }
        mAutoAdaptStrategy = autoAdaptStrategy;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        if (AutoSizeConfig.getInstance().isCustomFragment()) {
            if (mFragmentLifecycleCallbacksToAndroidx != null && activity instanceof androidx.fragment.app.FragmentActivity) {
                ((androidx.fragment.app.FragmentActivity) activity).getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacksToAndroidx, true);
            } else if (mFragmentLifecycleCallbacks != null && activity instanceof android.support.v4.app.FragmentActivity) {
                ((android.support.v4.app.FragmentActivity) activity).getSupportFragmentManager().registerFragmentLifecycleCallbacks(mFragmentLifecycleCallbacks, true);
            }
        }

        //Trong Activity, setContentView(View) phải được gọi sau super.onCreate(Bundle);
        applyAdapt(activity);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        applyAdapt(activity);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        //Khi Activity trong suốt (như quảng cáo interstitial, rewarded) đóng lại, Activity bên dưới chỉ chạy onResume, không chạy onStart
        //Lúc đó density đã bị Activity phía trên thay đổi, nên phải co giãn lại ở đây
        if (mLastActivity.get() != activity) {
            applyAdapt(activity);
        }
    }

    /**
     * Hệ thống đặt lại toàn bộ density khi Configuration thay đổi, và việc này có thể xảy ra sau onResume của {@link Activity} (ví dụ khi đóng quảng cáo toàn màn hình)
     * Vì vậy phải co giãn lại {@link Activity} hiện tại ở đây
     *
     * @param newConfig {@link Configuration} mới
     */
    void onConfigurationChanged(Configuration newConfig) {
        Activity activity = mLastActivity.get();
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (activity.getResources().getConfiguration().orientation == newConfig.orientation) {
            applyAdapt(activity);
        } else {
            //Khi xoay màn hình, Configuration của Activity cập nhật sau Application. Nếu Activity không bị tạo lại thì chờ cập nhật xong mới co giãn
            isPendingAdapt = true;
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    Activity current = mLastActivity.get();
                    if (isPendingAdapt && current != null && !current.isFinishing() && !AutoSizeConfig.getInstance().isStop()) {
                        applyAdapt(current);
                    }
                }
            });
        }
    }

    private void applyAdapt(Activity activity) {
        isPendingAdapt = false;
        mLastActivity = new WeakReference<>(activity);
        if (mAutoAdaptStrategy != null) {
            mAutoAdaptStrategy.applyAdapt(activity, activity);
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {

    }

    @Override
    public void onActivityStopped(Activity activity) {

    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

    }

    @Override
    public void onActivityDestroyed(Activity activity) {

    }

    /**
     * Đặt chiến lược co giãn màn hình
     *
     * @param autoAdaptStrategy {@link AutoAdaptStrategy}
     */
    public void setAutoAdaptStrategy(AutoAdaptStrategy autoAdaptStrategy) {
        mAutoAdaptStrategy = autoAdaptStrategy;
        if (mFragmentLifecycleCallbacksToAndroidx != null) {
            mFragmentLifecycleCallbacksToAndroidx.setAutoAdaptStrategy(autoAdaptStrategy);
        } else if (mFragmentLifecycleCallbacks != null) {
            mFragmentLifecycleCallbacks.setAutoAdaptStrategy(autoAdaptStrategy);
        }
    }
}
