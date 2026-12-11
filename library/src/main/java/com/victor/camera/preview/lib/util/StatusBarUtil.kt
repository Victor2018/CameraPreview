package com.victor.camera.preview.lib.util

import android.R
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.os.Build
import android.util.DisplayMetrics
import android.util.Log
import android.view.*
import android.view.View.NO_ID
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: StatusBarUtil
 * Author: Victor
 * Date: 2022/3/1 18:28
 * Description: 状态栏背景及字体颜色修改工具
 * -----------------------------------------------------------------
 */

object StatusBarUtil {
private const val TAG = "StatusBarUtil"

    fun adaptationNav(activity: Activity?) {
        if (activity == null) {
            return
        }
        val navHeight = getNavigationBarHeight(activity)
        val contentView: View? = getContentView(activity)

        val paddingBottom = contentView?.paddingBottom
        Log.e(TAG,"adaptationNav-paddingBottom = $paddingBottom")
        if (paddingBottom == 0) {
            contentView?.setPadding(0,0,0,navHeight)
        }
    }

    fun getContentView (activity: Activity?): View? {
        var contentView: View? = null

        var decorView = activity?.window?.decorView?.findViewById<View>(R.id.content) as ViewGroup

        if (decorView.childCount > 0) {
            contentView = decorView.getChildAt(0) as ViewGroup
        }
        return contentView
    }

    /**
     * 状态栏/导航栏透明（沉浸式，内容延伸到系统栏下方）
     * 注意：内容会铺到状态栏/导航栏下方，页面布局需自行处理避让
     *
     * @param hideStatusBarBackground  状态栏是否全透明
     * @param statusTextColorBlack     系统栏图标是否深色（浅色背景传 true；相机预览等深色背景传 false 显示白色图标）
     * @param navigationBarTranslucent 导航栏是否也透明
     */
    fun translucentStatusBar(activity: Activity, hideStatusBarBackground: Boolean,
                             statusTextColorBlack: Boolean, navigationBarTranslucent: Boolean) {
        val window = activity.window
        // 让DecorView不再只为系统栏区域布局，内容才会延伸到状态栏/导航栏下方
        // 等价于 androidx.activity 的 enableEdgeToEdge() 的核心处理
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // 系统栏图标明暗：API 23 以下状态栏图标只能白色，API 26 以下导航栏图标只能白色
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = statusTextColorBlack
            isAppearanceLightNavigationBars = statusTextColorBlack
        }

        // statusBarColor/navigationBarColor 在 API 35 起已废弃（强制透明），低版本仍需手动设置
        @Suppress("DEPRECATION")
        run {
            if (hideStatusBarBackground) {
                window.statusBarColor = Color.TRANSPARENT
            }
            if (navigationBarTranslucent) {
                window.navigationBarColor = Color.TRANSPARENT
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // 关闭系统给透明导航栏加的保护蒙层，否则导航栏上会有一层灰色
                    window.isNavigationBarContrastEnforced = false
                }
            }
        }
    }

    fun translucentStatusBar(activity: Activity, hideStatusBarBackground: Boolean, statusTextColorBlack: Boolean) {
        translucentStatusBar(activity, hideStatusBarBackground, statusTextColorBlack, true)
    }

    fun translucentStatusBar(activity: Activity, hideStatusBarBackground: Boolean) {
        translucentStatusBar(activity, hideStatusBarBackground, false, true)
    }


    /**
     * 允许窗口绘制到屏幕挖孔（刘海）区域，避免横屏时挖孔一侧出现黑边
     */
    fun extendIntoDisplayCutout(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val window = activity.window
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
    }

    /**
     * 设置Android状态栏的字体颜色，状态栏为亮色的时候字体和图标是黑色，状态栏为暗色的时候字体和图标为白色
     *
     * @param dark 状态栏字体和图标是否为深色
     */
    private fun setStatusBarFontDark(window: Window, dark: Boolean) {
        // 小米MIUI
        try {
            val clazz = window.javaClass
            val layoutParams = Class.forName("android.view.MiuiWindowManager\$LayoutParams")
            val field = layoutParams.getField("EXTRA_FLAG_STATUS_BAR_DARK_MODE")
            val darkModeFlag = field.getInt(layoutParams)
            val extraFlagField = clazz.getMethod("setExtraFlags", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            if (dark) {    //状态栏亮色且黑色字体
                extraFlagField.invoke(window, darkModeFlag, darkModeFlag)
            } else {       //清除黑色字体
                extraFlagField.invoke(window, 0, darkModeFlag)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 魅族FlymeUI
        try {
            val lp = window.attributes
            val darkFlag = WindowManager.LayoutParams::class.java.getDeclaredField("MEIZU_FLAG_DARK_STATUS_BAR_ICON")
            val meizuFlags = WindowManager.LayoutParams::class.java.getDeclaredField("meizuFlags")
            darkFlag.isAccessible = true
            meizuFlags.isAccessible = true
            val bit = darkFlag.getInt(null)
            var value = meizuFlags.getInt(lp)
            if (dark) {
                value = value or bit
            } else {
                value = value and bit.inv()
            }
            meizuFlags.setInt(lp, value)
            window.attributes = lp
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // android6.0+系统
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (dark) {
                window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            }
        }
    }

    /**
     * 隐藏虚拟按键，并且全屏
     */
    fun hideBottomUIMenu(window: Window?) {
        if (window == null) return
        //隐藏虚拟按键，并且全屏
        if (Build.VERSION.SDK_INT > 11 && Build.VERSION.SDK_INT < 19) { // lower api
            val v = window.decorView
            v.systemUiVisibility = View.GONE
        } else if (Build.VERSION.SDK_INT >= 19) {
            //for new api versions.
            val decorView = window.decorView
            val uiOptions = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_FULLSCREEN)
            decorView.systemUiVisibility = uiOptions
        }
    }

    fun scanForActivity(context: Context?): Activity? {
        if (context == null) return null
        if (context is Activity) {
            return context
        } else if (context is ContextWrapper) {
            return scanForActivity(context.baseContext)
        }
        return null
    }

    /**
     * Get AppCompatActivity from context
     */
    fun getAppCompActivity(context: Context?): AppCompatActivity? {
        if (context == null) return null
        if (context is AppCompatActivity) {
            return context
        } else if (context is ContextThemeWrapper) {
            return getAppCompActivity(context.baseContext)
        }
        return null
    }

    @SuppressLint("RestrictedApi")
    fun showStatusBar(context: Context) {
        val decorView = scanForActivity(context)!!.window.decorView
        var systemUiVisibility = decorView.systemUiVisibility
        val flags = (View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN)
        systemUiVisibility = systemUiVisibility and flags.inv()
        decorView.systemUiVisibility = systemUiVisibility

        val appCompatActivity = getAppCompActivity(context)
        if (appCompatActivity != null) {
            val ab = appCompatActivity.supportActionBar
            if (ab != null && !ab.isShowing) {
                ab.setShowHideAnimationEnabled(false)
                ab.show()
            }
        }
    }

    @SuppressLint("RestrictedApi")
    fun hideStatusBar(context: Context) {
        val appCompatActivity = getAppCompActivity(context)
        if (appCompatActivity != null) {
            val ab = appCompatActivity.supportActionBar
            if (ab != null && ab.isShowing) {
                ab.setShowHideAnimationEnabled(false)
                ab.hide()
            }
        }
        val decorView = scanForActivity(context)!!.window.decorView
        val flags = (View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN)
        decorView.systemUiVisibility = flags
    }

    /**
     * @param context
     * 隐藏底部虚拟按键
     */
    @SuppressLint("RestrictedApi")
    fun hideNavigationBar(context: Context,statusTextColorBlack: Boolean) {
        val appCompatActivity = getAppCompActivity(context)
        if (appCompatActivity != null) {
            val ab = appCompatActivity.supportActionBar
            if (ab != null && ab.isShowing) {
                ab.setShowHideAnimationEnabled(false)
                ab.hide()
            }
        }
        val decorView = scanForActivity(context)!!.window.decorView
        var flags = (View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)

        if (statusTextColorBlack) {
            flags = (View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        }
        decorView.systemUiVisibility = flags
    }

    fun hasNavigationBarShow(activity: Activity): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.JELLY_BEAN_MR1) {
            return false
        }
        val wm =
            activity.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        var outMetrics = DisplayMetrics()
        //获取整个屏幕的高度
        display.getRealMetrics(outMetrics)
        val heightPixels = outMetrics.heightPixels
        val widthPixels = outMetrics.widthPixels
        //获取内容展示部分的高度
        outMetrics = DisplayMetrics()
        display.getMetrics(outMetrics)
        val heightPixelsContent = outMetrics.heightPixels
        val widthPixelsContent = outMetrics.widthPixels
        val h = heightPixels - heightPixelsContent
        val w = widthPixels - widthPixelsContent
        return w > 0 || h > 0 //竖屏和横屏两种情况
    }

    /**
     * 获取导航栏高度
     *
     * @param context
     * @return
     */
    fun getNavigationBarHeight(context: Context): Int {
        return getSystemComponentDimen(context, "navigation_bar_height")
    }
    fun getStatusBarHeight(context: Context): Int {
        return getSystemComponentDimen(context, "status_bar_height")
    }

    fun getSystemComponentDimen(
        context: Context,
        dimenName: String?
    ): Int {
        // 反射手机运行的类：android.R.dimen.status_bar_height.
        var statusHeight = -1
        try {
            val clazz = Class.forName("com.android.internal.R\$dimen")
            val `object` = clazz.newInstance()
            val heightStr = clazz.getField(dimenName!!)[`object`].toString()
            val height = heightStr.toInt()
            //dp->px
            statusHeight = context.resources.getDimensionPixelSize(height)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
        return statusHeight
    }



    // 该方法需要在View完全被绘制出来之后调用，否则判断不了
    //在比如 onWindowFocusChanged（）方法中可以得到正确的结果
    fun isNavigationBarExist(activity: Activity): Boolean {
        var NAVIGATION = "navigationBarBackground"

        var vp: ViewGroup = activity.getWindow().getDecorView() as ViewGroup
        if (vp != null) {
            for (i in 0 until vp.getChildCount()) {
                vp.getChildAt(i).getContext().getPackageName()
                if (vp.getChildAt(i).getId()!= NO_ID &&
                    NAVIGATION.equals(activity.getResources().getResourceEntryName(vp.getChildAt(i).getId()))) {
                    return true
                }
            }
        }
        return false
    }
}