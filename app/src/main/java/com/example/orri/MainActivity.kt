package com.example.orri

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.orri.game.ClimbingGameViewModel
import com.example.orri.game.ui.GameScreen
import com.example.orri.ui.theme.ORRITheme

class MainActivity : ComponentActivity() {
    
    private val gameViewModel: ClimbingGameViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 전체 화면 모드 설정 (시스템 바 숨기기)
        enableEdgeToEdge()
        hideSystemBars()
        
        setContent {
            ORRITheme {
                GameScreen(
                    viewModel = gameViewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
    
    private fun hideSystemBars() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}