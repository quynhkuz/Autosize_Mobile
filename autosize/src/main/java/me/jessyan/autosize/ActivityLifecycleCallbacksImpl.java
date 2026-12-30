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
package me.jessyan.autosize;

import android.app.Activity;
import android.app.Application;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import java.lang.ref.WeakReference;

import static me.jessyan.autosize.AutoSizeConfig.DEPENDENCY_ANDROIDX;
import static me.jessyan.autosize.AutoSizeConfig.DEPENDENCY_SUPPORT;

/**
 * ================================================
 * {@link ActivityLifecycleCallbacksImpl} 可用来代替在 BaseActivity 中加入适配代码的传统方式
 * {@link ActivityLifecycleCallbacksImpl} 这种方案类似于 AOP, 面向接口, 侵入性低, 方便统一管理, 扩展性强, 并且也支持适配三方库的 {@link Activity}
 * <p>
 * Created by JessYan on 2018/8/8 14:32
 * <a href="mailto:jess.yan.effort@gmail.com">Contact me</a>
 * <a href="https://github.com/JessYanCoding">Follow me</a>
 * ================================================
 */
public class ActivityLifecycleCallbacksImpl implements Application.ActivityLifecycleCallbacks {
    /**
     * 屏幕适配逻辑策略类
     */
    private AutoAdaptStrategy mAutoAdaptStrategy;
    /**
     * 让 Fragment 支持自定义适配参数
     */
    private FragmentLifecycleCallbacksImpl mFragmentLifecycleCallbacks;
    private FragmentLifecycleCallbacksImplToAndroidx mFragmentLifecycleCallbacksToAndroidx;

    /**
     * 最后一个进行适配的 {@link Activity}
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

        //Activity 中的 setContentView(View) 一定要在 super.onCreate(Bundle); 之后执行
        applyAdapt(activity);
    }

    @Override
    public void onActivityStarted(Activity activity) {
        applyAdapt(activity);
    }

    @Override
    public void onActivityResumed(Activity activity) {
        //透明的 Activity (如插屏广告、激励视频) 关闭后, 下层的 Activity 只会执行 onResume, 不会执行 onStart
        //而 density 已经被上层的 Activity 修改, 所以这里需要重新适配
        if (mLastActivity.get() != activity) {
            applyAdapt(activity);
        }
    }

    /**
     * 系统在 Configuration 改变时会重置所有的 density, 并且可能发生在 {@link Activity} 的 onResume 之后 (如关闭全屏广告时)
     * 所以这里需要重新适配当前的 {@link Activity}
     *
     * @param newConfig 新的 {@link Configuration}
     */
    void onConfigurationChanged(Configuration newConfig) {
        Activity activity = mLastActivity.get();
        if (activity == null || activity.isFinishing()) {
            return;
        }
        if (activity.getResources().getConfiguration().orientation == newConfig.orientation) {
            applyAdapt(activity);
        } else {
            //横竖屏切换时, Activity 的 Configuration 晚于 Application 更新, 如果 Activity 没有被重建, 则等更新后再适配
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
     * 设置屏幕适配逻辑策略类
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
