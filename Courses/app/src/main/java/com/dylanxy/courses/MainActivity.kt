package com.dylanxy.courses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.dylanxy.courses.ui.CoursesApp
import com.dylanxy.courses.ui.theme.CoursesTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 内容延伸到系统栏下方，状态栏区域的避让交给 CoursesApp 里的 Scaffold/TopAppBar
        enableEdgeToEdge()
        setContent {
            // 应用主题 + 主界面；Scaffold 放在 CoursesApp 内部，
            // 这里不要再套一层，避免内边距重复
            CoursesTheme {
                CoursesApp()
            }
        }
    }
}
