package com.example.orri.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.orri.game.input.ClimbingInputSource
import com.example.orri.game.input.TouchInputSource
import com.example.orri.game.model.ClimberState
import com.example.orri.game.model.GameState
import com.example.orri.game.model.HoldGenerator
import com.example.orri.game.model.MountainState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * 클라이밍 게임 ViewModel
 * 
 * 게임 로직을 관리하고 입력을 처리합니다.
 */
class ClimbingGameViewModel(
    private val inputSource: ClimbingInputSource = TouchInputSource()
) : ViewModel() {
    
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()
    
    /** 현재 입력 소스 (UI에서 버튼 이벤트 전달용) */
    val input: ClimbingInputSource = inputSource
    
    // 이동 속도 설정
    private val climbSpeed = 0.08f
    private val horizontalSpeed = 0.05f
    
    // 무한 레벨을 위한 생성 임계값
    private val holdGenerationThreshold = 1.5f
    private var lastGeneratedY = 2f
    
    init {
        initializeGame()
        observeInput()
    }
    
    /**
     * 게임 초기화
     */
    private fun initializeGame() {
        val initialHolds = HoldGenerator.generateInitialHolds()
        _gameState.value = GameState(
            climber = ClimberState(positionY = 0.1f, positionX = 0.5f),
            mountain = MountainState(level = 1, holds = initialHolds),
            score = 0,
            isPlaying = true
        )
        lastGeneratedY = 2f
    }
    
    /**
     * 입력 상태 감지 및 게임 로직 처리
     */
    private fun observeInput() {
        viewModelScope.launch {
            // 왼쪽과 오른쪽 그립 상태를 결합하여 관찰
            combine(
                inputSource.leftGripState,
                inputSource.rightGripState
            ) { leftGrip, rightGrip ->
                Pair(leftGrip, rightGrip)
            }.collect { (leftGrip, rightGrip) ->
                handleGripChange(leftGrip, rightGrip)
            }
        }
    }
    
    /**
     * 그립 상태 변화 처리
     */
    private fun handleGripChange(leftGrip: Boolean, rightGrip: Boolean) {
        val currentState = _gameState.value
        val climber = currentState.climber
        
        // 새로 잡은 손 확인 (이전에 안 잡고 있다가 잡은 경우)
        val newLeftGrip = leftGrip && !climber.isLeftHandGripping
        val newRightGrip = rightGrip && !climber.isRightHandGripping
        
        var newPositionY = climber.positionY
        var newPositionX = climber.positionX
        var newLastMovedHand = climber.lastMovedHand
        
        // 번갈아 가며 잡으면 위로 이동
        if (newLeftGrip && climber.lastMovedHand != true) {
            newPositionY += climbSpeed
            newPositionX = (newPositionX - horizontalSpeed).coerceIn(0.1f, 0.9f)
            newLastMovedHand = true
        } else if (newRightGrip && climber.lastMovedHand != false) {
            newPositionY += climbSpeed
            newPositionX = (newPositionX + horizontalSpeed).coerceIn(0.1f, 0.9f)
            newLastMovedHand = false
        }
        
        // 상태 업데이트
        val newClimber = climber.copy(
            positionY = newPositionY,
            positionX = newPositionX,
            isLeftHandGripping = leftGrip,
            isRightHandGripping = rightGrip,
            lastMovedHand = newLastMovedHand
        )
        
        // 카메라 오프셋 업데이트 (캐릭터가 화면 중앙에 오도록)
        val newCameraOffset = (newPositionY - 0.4f).coerceAtLeast(0f)
        
        // 점수 업데이트
        val newScore = (newPositionY * 100).toInt()
        val newMaxHeight = maxOf(currentState.maxHeight, newPositionY)
        
        // 레벨 업데이트 (일정 높이마다 레벨 증가)
        val newLevel = (newPositionY / 1f).toInt() + 1
        
        // 무한 레벨: 필요시 새 홀드 생성
        var newHolds = currentState.mountain.holds
        if (newPositionY + holdGenerationThreshold > lastGeneratedY) {
            val additionalHolds = HoldGenerator.generateHolds(
                fromY = lastGeneratedY,
                toY = lastGeneratedY + 2f
            )
            newHolds = newHolds + additionalHolds
            lastGeneratedY += 2f
            
            // 화면 아래로 너무 멀리 벗어난 홀드 제거 (메모리 관리)
            newHolds = newHolds.filter { it.y > newCameraOffset - 1f }
        }
        
        _gameState.value = currentState.copy(
            climber = newClimber,
            mountain = currentState.mountain.copy(
                level = newLevel,
                holds = newHolds,
                cameraOffsetY = newCameraOffset
            ),
            score = newScore,
            maxHeight = newMaxHeight
        )
    }
    
    /**
     * 게임 재시작
     */
    fun restartGame() {
        initializeGame()
    }
}
