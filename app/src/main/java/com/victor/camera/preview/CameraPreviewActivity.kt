package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.victor.camera.preview.lib.AnalyzeResult
import com.victor.camera.preview.lib.CameraPreviewHelper
import com.victor.camera.preview.lib.CameraScan.OnScanResultCallback
import com.victor.camera.preview.lib.CameraScan.OnTakePictureCallback

class CameraPreviewActivity : AppCompatActivity(),OnScanResultCallback<String> {

    companion object {
        fun intentStart (context: Context) {
            val intent = Intent(context, CameraPreviewActivity::class.java)
            context.startActivity(intent)
        }
    }

    val  TAG = "QrCodeScanActivity"

    /**
     * 预览视图
     */
    protected var previewView: PreviewView? = null

    protected var mCameraPreviewHelper: CameraPreviewHelper<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_camera_preview)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        previewView = findViewById(R.id.previewView)

        mCameraPreviewHelper = CameraPreviewHelper(this,previewView!!,this)
        mCameraPreviewHelper?.setAnalyzer(TestAnalyzer())
        mCameraPreviewHelper?.startCamera()

        findViewById<Button>(R.id.btnTakePicture).setOnClickListener {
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
                Toast.makeText(this@CameraPreviewActivity, "拍照成功：${outputFileResults.savedUri}", Toast.LENGTH_SHORT).show()
            }

            override fun onPictureTakenError(exception: Exception) {
                Log.e(TAG, "onPictureTakenError", exception)
                Toast.makeText(this@CameraPreviewActivity, "拍照失败：${exception.message}", Toast.LENGTH_SHORT).show()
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

    override fun onScanResultCallback(result: AnalyzeResult<String>) {
        Log.e(TAG,"onScanResultCallback-result.imageData = ${result.imageData}")
    }
}