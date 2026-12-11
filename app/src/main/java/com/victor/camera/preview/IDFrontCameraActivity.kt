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
import android.view.LayoutInflater
import android.widget.Toast
import com.victor.camera.preview.databinding.ActIdFrontCameraBinding
import com.victor.camera.preview.lib.AbsCameraPreviewActivity

class IDFrontCameraActivity : AbsCameraPreviewActivity() {

    companion object {
        fun intentStart(context: Context) {
            val intent = Intent(context, IDFrontCameraActivity::class.java)
            context.startActivity(intent)
        }
    }

    private lateinit var mBinding: ActIdFrontCameraBinding

    override fun addContentToContainer() {
        mBinding = ActIdFrontCameraBinding.inflate(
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
}
