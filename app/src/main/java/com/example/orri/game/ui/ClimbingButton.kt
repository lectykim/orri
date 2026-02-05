package com.example.orri.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.orri.game.input.ClimbingInputSource

/**
 * 클라이밍 버튼 컴포넌트
 * 
 * 왼쪽/오른쪽 그립 버튼으로, 터치하면 캐릭터가 등반합니다.
 * ClimbingInputSource 인터페이스와 연동되어 하드웨어 교체가 용이합니다.
 * 
 * @param isLeft 왼쪽 버튼 여부
 * @param inputSource 입력 소스 (터치 또는 하드웨어)
 * @param modifier Modifier
 */
@Composable
fun ClimbingButton(
    isLeft: Boolean,
    inputSource: ClimbingInputSource,
    modifier: Modifier = Modifier,
    buttonColor: Color = if (isLeft) Color(0xFF4CAF50) else Color(0xFF2196F3)
) {
    val gripState by if (isLeft) {
        inputSource.leftGripState.collectAsState()
    } else {
        inputSource.rightGripState.collectAsState()
    }
    
    val baseColor = buttonColor
    val pressedColor = baseColor.copy(alpha = 0.6f)
    val currentColor = if (gripState) pressedColor else baseColor
    
    Box(
        modifier = modifier
            .size(100.dp)
            .shadow(
                elevation = if (gripState) 2.dp else 8.dp,
                shape = CircleShape
            )
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        currentColor.copy(alpha = 0.9f),
                        currentColor.copy(alpha = 0.7f)
                    )
                )
            )
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        // 버튼 누름
                        if (isLeft) {
                            inputSource.onLeftGrip()
                        } else {
                            inputSource.onRightGrip()
                        }
                        
                        // 버튼 뗌 (릴리즈 대기)
                        tryAwaitRelease()
                        
                        if (isLeft) {
                            inputSource.onLeftRelease()
                        } else {
                            inputSource.onRightRelease()
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = if (isLeft) "L" else "R",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
