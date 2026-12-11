package com.victor.camera.preview

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.appcompat.app.AppCompatActivity
import com.victor.camera.preview.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        binding.mBtnCameraPreview.setOnClickListener {
            SimpleCameraPreviewActivity.intentStart(this)
        }
        binding.mBtnBankCardCamera.setOnClickListener {
            BankCardCameraActivity.intentStart(this)
        }
        binding.mBtnLicenseCamera.setOnClickListener {
            BusinessLicenseCameraActivity.intentStart(this)
        }
        binding.mBtnPermitCamera.setOnClickListener {
            BusinessPermitCameraActivity.intentStart(this)
        }
        binding.mBtnIdFrontCamera.setOnClickListener {
            IDFrontCameraActivity.intentStart(this)
        }
        binding.mBtnIdBackCamera.setOnClickListener {
            IDBackCameraActivity.intentStart(this)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        return when (item.itemId) {
            R.id.action_settings -> true
            else -> super.onOptionsItemSelected(item)
        }
    }

}