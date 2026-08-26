package com.victor.camera.preview

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.FrameLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.view.PreviewView
import com.victor.camera.preview.lib.AnalyzeResult
import com.victor.camera.preview.lib.CameraPreviewHelper
import com.victor.camera.preview.lib.CameraScan.OnScanResultCallback

abstract class CameraPreviewActivity : AppCompatActivity(),OnScanResultCallback<String> {

    private val  TAG = "CameraPreviewActivity"

    companion object {
        fun intentStart (context: Context) {
            val intent = Intent(context, CameraPreviewActivity::class.java)
            context.startActivity(intent)
        }
    }

    abstract fun addContentToContainer()

    protected lateinit var contentContainer: FrameLayout
    /**
     * 预览视图
     */
    protected var previewView: PreviewView? = null

    protected var mCameraPreviewHelper: CameraPreviewHelper<String>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_camera_preview)
        StatusBarUtil.translucentStatusBar(this,true,false,true)
        previewView = findViewById(R.id.previewView)
        contentContainer = findViewById(R.id.mFlSubContainer)

        addContentToContainer()

        mCameraPreviewHelper = CameraPreviewHelper(this,previewView!!,this)
        mCameraPreviewHelper?.setAnalyzer(TestAnalyzer())
        mCameraPreviewHelper?.startCamera()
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