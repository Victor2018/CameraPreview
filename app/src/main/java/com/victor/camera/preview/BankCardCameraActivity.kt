package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.TextView
import android.widget.Toast
import com.victor.camera.preview.databinding.ActBankCardCameraBinding
import com.victor.camera.preview.lib.AbsCameraPreviewActivity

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
        Toast.makeText(this, result, Toast.LENGTH_SHORT).show()
        return true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        findViewById<TextView>(R.id.mTvBack).setOnClickListener {
            finish()
        }
        findViewById<TextView>(R.id.mTvTakePhoto).setOnClickListener {
            takePicture()
        }
    }

}