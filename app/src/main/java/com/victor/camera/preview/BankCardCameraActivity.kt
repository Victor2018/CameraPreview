package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.camera.core.ImageCapture
import com.victor.camera.preview.lib.CameraScan.OnScanResultCallback
import com.victor.camera.preview.lib.CameraScan.OnTakePictureCallback

class BankCardCameraActivity : CameraPreviewActivity(),OnScanResultCallback<String> {

    val TAG = "BankCardCameraActivity"
    override fun addContentToContainer() {
        LayoutInflater.from(this)
            .inflate(R.layout.take_picture, contentContainer, true)
    }

    companion object {
        fun intentStart (context: Context) {
            val intent = Intent(context, BankCardCameraActivity::class.java)
            context.startActivity(intent)
        }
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

    /**
     * 拍照；照片默认保存到应用外部私有目录
     */
    private fun takePicture() {
        mCameraPreviewHelper?.takePicture(object : OnTakePictureCallback {
            override fun onPictureTaken(outputFileResults: ImageCapture.OutputFileResults) {
                Log.d(TAG, "onPictureTaken-savedUri = ${outputFileResults.savedUri}")
                Toast.makeText(this@BankCardCameraActivity, "拍照成功：${outputFileResults.savedUri}", Toast.LENGTH_SHORT).show()
            }

            override fun onPictureTakenError(exception: Exception) {
                Log.e(TAG, "onPictureTakenError", exception)
                Toast.makeText(this@BankCardCameraActivity, "拍照失败：${exception.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

}