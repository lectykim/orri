package com.example.orri.game.model

import kotlin.random.Random

/**
 * 클라이머(캐릭터) 상태
 */
data class ClimberState(
    /** 캐릭터 Y 위치 (0.0 = 바닥, 1.0 = 화면 상단) */
    val positionY: Float = 0.1f,
    
    /** 캐릭터 X 위치 (0.0 = 왼쪽, 1.0 = 오른쪽) */
    val positionX: Float = 0.5f,
    
    /** 현재 왼손으로 잡고 있는지 */
    val isLeftHandGripping: Boolean = false,
    
    /** 현재 오른손으로 잡고 있는지 */
    val isRightHandGripping: Boolean = false,
    
    /** 마지막으로 움직인 손 (true = 왼손, false = 오른손) */
    val lastMovedHand: Boolean? = null
)

/**
 * 홀드(손잡이) 데이터
 */
data class Hold(
    /** 홀드 ID */
    val id: Int,
    
    /** X 위치 (0.0 ~ 1.0) */
    val x: Float,
    
    /** Y 위치 (절대 좌표, 레벨에 따라 증가) */
    val y: Float,
    
    /** 홀드 타입 (시각적 구분용) */
    val type: HoldType = HoldType.entries.random()
)

/**
 * 홀드 타입
 */
enum class HoldType {
    SMALL,      // 작은 홀드
    MEDIUM,     // 중간 홀드
    LARGE,      // 큰 홀드
    JUG         // 손잡이형 홀드
}

/**
 * 산(벽) 상태
 */
data class MountainState(
    /** 현재 레벨 */
    val level: Int = 1,
    
    /** 현재 화면에 표시되는 홀드들 */
    val holds: List<Hold> = emptyList(),
    
    /** 카메라 Y 오프셋 (스크롤) */
    val cameraOffsetY: Float = 0f
)

/**
 * 전체 게임 상태
 */
data class GameState(
    /** 클라이머 상태 */
    val climber: ClimberState = ClimberState(),
    
    /** 산 상태 */
    val mountain: MountainState = MountainState(),
    
    /** 현재 점수 */
    val score: Int = 0,
    
    /** 최고 높이 도달 기록 */
    val maxHeight: Float = 0f,
    
    /** 게임 진행 중 여부 */
    val isPlaying: Boolean = true,
    
    /** 게임 오버 여부 */
    val isGameOver: Boolean = false
)

/**
 * 홀드 생성기 - 무한 레벨을 위한 절차적 생성
 */
object HoldGenerator {
    private var nextHoldId = 0
    
    /**
     * 특정 높이 범위의 홀드들을 생성
     */
    fun generateHolds(
        fromY: Float,
        toY: Float,
        density: Float = 0.15f // 홀드 간 평균 거리
    ): List<Hold> {
        val holds = mutableListOf<Hold>()
        var currentY = fromY
        
        while (currentY < toY) {
            // 약간의 랜덤성을 가진 Y 간격
            currentY += density * (0.7f + Random.nextFloat() * 0.6f)
            
            if (currentY >= toY) break
            
            // X 위치는 벽 내에서 랜덤하게 (양쪽 여백 확보)
            val x = 0.15f + Random.nextFloat() * 0.7f
            
            holds.add(
                Hold(
                    id = nextHoldId++,
                    x = x,
                    y = currentY,
                    type = HoldType.entries[Random.nextInt(HoldType.entries.size)]
                )
            )
        }
        
        return holds
    }
    
    /**
     * 초기 홀드 생성 (시작 화면)
     */
    fun generateInitialHolds(): List<Hold> {
        nextHoldId = 0
        return generateHolds(0f, 2f, 0.12f)
    }
}
