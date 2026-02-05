package com.example.orri.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.orri.game.ClimbingGameViewModel
import com.example.orri.game.model.GameState
import com.example.orri.game.model.Hold
import com.example.orri.game.model.HoldType

// 게임 색상 팔레트
private val SkyGradientTop = Color(0xFF1a237e)
private val SkyGradientBottom = Color(0xFF7c4dff)
private val MountainColor = Color(0xFF5d4037)
private val MountainHighlight = Color(0xFF8d6e63)
private val ClimberColor = Color(0xFFFFEB3B)
private val ClimberOutline = Color(0xFFF57F17)

/**
 * 메인 게임 화면
 */
@Composable
fun GameScreen(
    viewModel: ClimbingGameViewModel,
    modifier: Modifier = Modifier
) {
    val gameState by viewModel.gameState.collectAsState()
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SkyGradientTop, SkyGradientBottom)
                )
            )
    ) {
        // 게임 캔버스 (산, 홀드, 캐릭터)
        GameCanvas(
            gameState = gameState,
            modifier = Modifier.fillMaxSize()
        )
        
        // UI 오버레이
        GameUI(
            gameState = gameState,
            viewModel = viewModel
        )
    }
}

/**
 * 게임 캔버스 - 산, 홀드, 캐릭터 렌더링
 */
@Composable
private fun GameCanvas(
    gameState: GameState,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val cameraOffset = gameState.mountain.cameraOffsetY
        
        // 산(벽) 그리기
        drawMountain(canvasWidth, canvasHeight)
        
        // 홀드 그리기
        gameState.mountain.holds.forEach { hold ->
            drawHold(hold, cameraOffset, canvasWidth, canvasHeight)
        }
        
        // 캐릭터 그리기
        drawClimber(gameState, cameraOffset, canvasWidth, canvasHeight)
    }
}

/**
 * 산(벽) 그리기
 */
private fun DrawScope.drawMountain(canvasWidth: Float, canvasHeight: Float) {
    // 벽 영역 (화면 중앙 60%)
    val wallLeft = canvasWidth * 0.2f
    val wallRight = canvasWidth * 0.8f
    val wallWidth = wallRight - wallLeft
    
    // 벽 배경
    drawRect(
        color = MountainColor,
        topLeft = Offset(wallLeft, 0f),
        size = Size(wallWidth, canvasHeight)
    )
    
    // 벽 하이라이트 (왼쪽 가장자리)
    drawRect(
        color = MountainHighlight,
        topLeft = Offset(wallLeft, 0f),
        size = Size(wallWidth * 0.05f, canvasHeight)
    )
}

/**
 * 홀드 그리기
 */
private fun DrawScope.drawHold(
    hold: Hold,
    cameraOffset: Float,
    canvasWidth: Float,
    canvasHeight: Float
) {
    val wallLeft = canvasWidth * 0.2f
    val wallWidth = canvasWidth * 0.6f
    
    // 홀드 위치 계산 (카메라 오프셋 적용)
    val screenY = canvasHeight - ((hold.y - cameraOffset) * canvasHeight * 0.5f + canvasHeight * 0.1f)
    val screenX = wallLeft + hold.x * wallWidth
    
    // 화면 밖이면 그리지 않음
    if (screenY < -50f || screenY > canvasHeight + 50f) return
    
    // 홀드 크기 (타입에 따라)
    val holdSize = when (hold.type) {
        HoldType.SMALL -> 15f
        HoldType.MEDIUM -> 22f
        HoldType.LARGE -> 30f
        HoldType.JUG -> 35f
    }
    
    // 홀드 색상
    val holdColor = when (hold.type) {
        HoldType.SMALL -> Color(0xFFE91E63)
        HoldType.MEDIUM -> Color(0xFF9C27B0)
        HoldType.LARGE -> Color(0xFF3F51B5)
        HoldType.JUG -> Color(0xFF009688)
    }
    
    // 홀드 그림자
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = holdSize + 3f,
        center = Offset(screenX + 2f, screenY + 2f)
    )
    
    // 홀드 본체
    drawCircle(
        color = holdColor,
        radius = holdSize,
        center = Offset(screenX, screenY)
    )
    
    // 홀드 하이라이트
    drawCircle(
        color = Color.White.copy(alpha = 0.3f),
        radius = holdSize * 0.5f,
        center = Offset(screenX - holdSize * 0.2f, screenY - holdSize * 0.2f)
    )
}

/**
 * 캐릭터 그리기
 */
private fun DrawScope.drawClimber(
    gameState: GameState,
    cameraOffset: Float,
    canvasWidth: Float,
    canvasHeight: Float
) {
    val climber = gameState.climber
    val wallLeft = canvasWidth * 0.2f
    val wallWidth = canvasWidth * 0.6f
    
    // 캐릭터 위치 계산
    val screenY = canvasHeight - ((climber.positionY - cameraOffset) * canvasHeight * 0.5f + canvasHeight * 0.1f)
    val screenX = wallLeft + climber.positionX * wallWidth
    
    val bodySize = 25f
    val headSize = 18f
    
    // 캐릭터 몸통 (그림자)
    drawCircle(
        color = Color.Black.copy(alpha = 0.3f),
        radius = bodySize + 2f,
        center = Offset(screenX + 3f, screenY + 3f)
    )
    
    // 캐릭터 몸통
    drawCircle(
        color = ClimberColor,
        radius = bodySize,
        center = Offset(screenX, screenY)
    )
    
    // 캐릭터 테두리
    drawCircle(
        color = ClimberOutline,
        radius = bodySize,
        center = Offset(screenX, screenY),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
    )
    
    // 캐릭터 머리
    drawCircle(
        color = ClimberColor,
        radius = headSize,
        center = Offset(screenX, screenY - bodySize - headSize * 0.5f)
    )
    drawCircle(
        color = ClimberOutline,
        radius = headSize,
        center = Offset(screenX, screenY - bodySize - headSize * 0.5f),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
    )
    
    // 팔 그리기 (잡고 있는 상태 표시)
    val armLength = 35f
    val armY = screenY - bodySize * 0.5f
    
    // 왼팔
    val leftArmEndX = screenX - armLength
    val leftArmEndY = if (climber.isLeftHandGripping) armY - 15f else armY + 10f
    drawLine(
        color = ClimberOutline,
        start = Offset(screenX - bodySize * 0.5f, armY),
        end = Offset(leftArmEndX, leftArmEndY),
        strokeWidth = 6f
    )
    
    // 오른팔
    val rightArmEndX = screenX + armLength
    val rightArmEndY = if (climber.isRightHandGripping) armY - 15f else armY + 10f
    drawLine(
        color = ClimberOutline,
        start = Offset(screenX + bodySize * 0.5f, armY),
        end = Offset(rightArmEndX, rightArmEndY),
        strokeWidth = 6f
    )
}

/**
 * 게임 UI 오버레이
 */
@Composable
private fun GameUI(
    gameState: GameState,
    viewModel: ClimbingGameViewModel
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 상단: 점수 및 레벨
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // 레벨
            Column {
                Text(
                    text = "LEVEL",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
                Text(
                    text = "${gameState.mountain.level}",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // 점수
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "SCORE",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 12.sp
                )
                Text(
                    text = "${gameState.score}",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // 하단: 컨트롤 버튼
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // 왼쪽 버튼
            ClimbingButton(
                isLeft = true,
                inputSource = viewModel.input,
                buttonColor = Color(0xFF4CAF50)
            )
            
            // 가이드 텍스트
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "번갈아 누르세요!",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp
                )
                Text(
                    text = "L ↔ R",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            
            // 오른쪽 버튼
            ClimbingButton(
                isLeft = false,
                inputSource = viewModel.input,
                buttonColor = Color(0xFF2196F3)
            )
        }
    }
}
