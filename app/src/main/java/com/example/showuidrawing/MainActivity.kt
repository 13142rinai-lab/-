package com.example.showuidrawing

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : Activity() {
    private var imageUri: Uri? = null
    private lateinit var status: TextView
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        imageUri = uri
        status.text = if (uri != null) "已选择参考图片" else "未选择图片"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
        }
        fun label(s: String) = TextView(this).apply { text = s; textSize = 16f; setPadding(0, 14, 0, 8) }
        fun button(s: String, action: () -> Unit) = Button(this).apply { text = s; setOnClickListener { action() } }
        layout.addView(label("SHOWUI · AI 自动绘画"))
        layout.addView(label("混合模式：图像笔画规划 + ShowUI-π 服务端动作规划"))
        layout.addView(button("选择参考图片") { pickImage.launch("image/*") })
        layout.addView(button("开启无障碍绘画权限") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        layout.addView(button("检查无障碍服务") {
            status.text = if (DrawAccessibilityService.instance != null) "无障碍服务已连接" else "尚未启用无障碍服务"
        })
        status = label("状态：等待设置")
        layout.addView(status)
        layout.addView(label("本工程是 Android Studio 源码项目，不是已签名 APK。模型推理需由支持 CUDA 的电脑运行。"))
        setContentView(ScrollView(this).apply { addView(layout) })
    }
}
