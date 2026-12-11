package com.victor.camera.preview.lib

import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import com.victor.camera.preview.lib.util.StatusBarUtil
import java.io.File

/*
 * -----------------------------------------------------------------
 * Copyright (C) 2025-2035, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: AbsCameraPreviewActivity
 * Author: Victor
 * Date: 2026/12/11 09:28
 * Description: 
 * -----------------------------------------------------------------
 */

abstract class AbsCameraPreviewActivity : AppCompatActivity() {
    val TAG = javaClass.simpleName

    abstract fun addContentToContainer()

    abstract fun handleTakePhotoResult(code: Int,result: String?): Boolean

    protected lateinit var contentContainer: FrameLayout

    /**
     * 预览视图
     */
    protected var previewView: PreviewView? = null

    protected var mCameraPreviewHelper: CameraPreviewHelper<String>? = null

    /**
     * 拍照中，防止连点重复拍照
     */
    private var isTakingPicture = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 状态栏/导航栏透明，预览画面铺满至状态栏（画面为深色背景，图标用白色）
        StatusBarUtil.translucentStatusBar(this, true, false, true)
        // 画面允许绘制到屏幕挖孔区域，避免横屏时出现黑边
        StatusBarUtil.extendIntoDisplayCutout(this)
        setContentView(R.layout.activity_camera_preview)
        previewView = findViewById(R.id.previewView)
        contentContainer = findViewById(R.id.mFlSubContainer)

        addContentToContainer()

        mCameraPreviewHelper = CameraPreviewHelper(this, previewView!!, null)
//        mCameraPreviewHelper?.setAnalyzer(CameraAnalyzer())
        mCameraPreviewHelper?.startCamera()
    }
    /**
     * 拍照；照片默认保存到应用外部私有目录
     */
    fun takePicture(photoFileName: String? = null) {
        // 连续点击只响应一次
        if (isTakingPicture) {
            return
        }
        val helper = mCameraPreviewHelper ?: return
        isTakingPicture = true
        val outFile = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            photoFileName ?: "IMG_${System.currentTimeMillis()}.jpg"
        )
        helper.takePicture(outFile,object : CameraScan.OnTakePictureCallback {
            override fun onPictureTaken(outputFileResults: ImageCapture.OutputFileResults) {
                Log.d(TAG, "onPictureTaken-savedUri = ${outputFileResults.savedUri}")
                isTakingPicture = false
                handleTakePhotoResult(0,outFile.absolutePath)
            }

            override fun onPictureTakenError(exception: Exception) {
                Log.e(TAG, "onPictureTakenError", exception)
                isTakingPicture = false
                handleTakePhotoResult(-1,exception.message)
            }
        })
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String?>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        mCameraPreviewHelper?.onRequestPermissionsResult(requestCode, permissions, grantResults)
    }

    override fun onDestroy() {
        mCameraPreviewHelper?.releaseCamera()
        super.onDestroy()
    }

}