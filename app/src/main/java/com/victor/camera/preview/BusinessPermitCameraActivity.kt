/*
 * -----------------------------------------------------------------
 * Copyright (C) 2018-2028, by Victor, All rights reserved.
 * -----------------------------------------------------------------
 * File: BusinessLicenseCameraActivity
 * Author: Victor
 * Date: 2026/12/10 16:30
 * Description: 资质信息-经营许可证拍照页（相机蒙层）
 * -----------------------------------------------------------------
 */
package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import androidx.camera.core.ImageCapture
import com.victor.camera.preview.databinding.ActBusinessPermitCameraBinding
import com.victor.camera.preview.lib.AbsCameraPreviewActivity
import com.victor.camera.preview.lib.CameraScan.OnTakePictureCallback

class BusinessPermitCameraActivity : AbsCameraPreviewActivity() {

    companion object {
        fun intentStart(context: Context) {
            val intent = Intent(context, BusinessPermitCameraActivity::class.java)
            context.startActivity(intent)
        }
    }

    private lateinit var mBinding: ActBusinessPermitCameraBinding

    override fun addContentToContainer() {
        mBinding = ActBusinessPermitCameraBinding.inflate(
            LayoutInflater.from(this), contentContainer, true
        )
    }

    override fun handleTakePhotoResult(code: Int, result: String?): Boolean {
        Toast.makeText(this, result, Toast.LENGTH_SHORT).show()
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initView()
    }

    private fun initView() {
        mBinding.mTvBack.setOnClickListener {
            finish()
        }
        mBinding.mIvTakePhoto.setOnClickListener {
            takePicture()
        }
    }

    /**
     * 拍照；照片默认保存到应用外部私有目录
     */
    private fun takePicture() {
        mCameraPreviewHelper?.takePicture(object : OnTakePictureCallback {
            override fun onPictureTaken(outputFileResults: ImageCapture.OutputFileResults) {
                Log.d(TAG, "onPictureTaken-savedUri = ${outputFileResults.savedUri}")
                Toast.makeText(
                    this@BusinessPermitCameraActivity,
                    "拍照成功：${outputFileResults.savedUri}",
                    Toast.LENGTH_SHORT
                ).show()
            }

            override fun onPictureTakenError(exception: Exception) {
                Log.e(TAG, "onPictureTakenError", exception)
                Toast.makeText(
                    this@BusinessPermitCameraActivity,
                    "拍照失败：${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

}
