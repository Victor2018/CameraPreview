package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import com.victor.camera.preview.lib.AbsCameraPreviewActivity

class SimpleCameraPreviewActivity : AbsCameraPreviewActivity() {

    companion object {
        fun intentStart (context: Context) {
            val intent = Intent(context, SimpleCameraPreviewActivity::class.java)
            context.startActivity(intent)
        }
    }

    override fun addContentToContainer() {
    }

    override fun handleTakePhotoResult(code: Int, result: String?): Boolean {
        return false
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

}