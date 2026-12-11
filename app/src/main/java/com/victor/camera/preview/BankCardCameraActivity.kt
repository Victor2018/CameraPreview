package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import com.victor.camera.preview.databinding.ActBankCardCameraBinding
import com.victor.camera.preview.lib.AbsCameraPreviewActivity
import java.io.File

class BankCardCameraActivity : AbsCameraPreviewActivity() {
    private lateinit var mBinding: ActBankCardCameraBinding

    companion object {
        fun intentStart (context: Context) {
            val intent = Intent(context, BankCardCameraActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun addContentToContainer() {
        mBinding = ActBankCardCameraBinding.inflate(
            LayoutInflater.from(this), contentContainer, true
        )
    }

    override fun handleTakePhotoResult(code: Int, result: String?): Boolean {
        val message = if (code == 0 && result != null) {
            getString(R.string.take_photo_success, File(result).name)
        } else {
            getString(R.string.take_photo_failed, result ?: "")
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        return code == 0
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mBinding.mTvBack.setOnClickListener {
            finish()
        }
        mBinding.mTvTakePhoto.setOnClickListener {
            takePicture()
        }
    }

}