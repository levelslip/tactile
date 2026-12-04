package com.tactile.volume

import android.app.Activity
import android.os.Bundle

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val volumeController = VolumeController(applicationContext)
        val volumePanelView = findViewById<VolumePanelView>(R.id.volume_panel_view)
        volumePanelView.bind(volumeController, showCloseButton = false)
    }
}
