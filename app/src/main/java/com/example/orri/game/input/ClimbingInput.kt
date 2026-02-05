package com.example.orri.game.input

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 클라이밍 입력 소스 인터페이스
 * 
 * 하드웨어 모터 연동 시 이 인터페이스를 구현하여
 * 게임 코드 수정 없이 입력 소스를 교체할 수 있습니다.
 * 
 * 예시:
 * - TouchInputSource: 터치 버튼 입력 (현재 구현)
 * - MotorInputSource: 블루투스/USB 모터 입력 (추후 구현)
 */
interface ClimbingInputSource {
    /** 왼쪽 그립 상태 (누르고 있으면 true) */
    val leftGripState: StateFlow<Boolean>
    
    /** 오른쪽 그립 상태 (누르고 있으면 true) */
    val rightGripState: StateFlow<Boolean>
    
    /** 왼쪽 그립을 잡았을 때 호출 */
    fun onLeftGrip()
    
    /** 왼쪽 그립을 놓았을 때 호출 */
    fun onLeftRelease()
    
    /** 오른쪽 그립을 잡았을 때 호출 */
    fun onRightGrip()
    
    /** 오른쪽 그립을 놓았을 때 호출 */
    fun onRightRelease()
}

/**
 * 터치 기반 입력 소스
 * 
 * 화면의 버튼을 터치하여 입력을 처리합니다.
 * 기본 구현으로 하드웨어가 없을 때 사용됩니다.
 */
class TouchInputSource : ClimbingInputSource {
    private val _leftGripState = MutableStateFlow(false)
    override val leftGripState: StateFlow<Boolean> = _leftGripState.asStateFlow()
    
    private val _rightGripState = MutableStateFlow(false)
    override val rightGripState: StateFlow<Boolean> = _rightGripState.asStateFlow()
    
    override fun onLeftGrip() {
        _leftGripState.value = true
    }
    
    override fun onLeftRelease() {
        _leftGripState.value = false
    }
    
    override fun onRightGrip() {
        _rightGripState.value = true
    }
    
    override fun onRightRelease() {
        _rightGripState.value = false
    }
}

/*
 * 하드웨어 모터 입력 소스 예시 (추후 구현)
 * 
 * class MotorInputSource(
 *     private val bluetoothManager: BluetoothManager
 * ) : ClimbingInputSource {
 *     
 *     private val _leftGripState = MutableStateFlow(false)
 *     override val leftGripState: StateFlow<Boolean> = _leftGripState.asStateFlow()
 *     
 *     private val _rightGripState = MutableStateFlow(false)
 *     override val rightGripState: StateFlow<Boolean> = _rightGripState.asStateFlow()
 *     
 *     init {
 *         // 블루투스 연결 및 모터 상태 감지 설정
 *         bluetoothManager.onMotorStateChange { motorId, isGripped ->
 *             when (motorId) {
 *                 LEFT_MOTOR_ID -> _leftGripState.value = isGripped
 *                 RIGHT_MOTOR_ID -> _rightGripState.value = isGripped
 *             }
 *         }
 *     }
 *     
 *     override fun onLeftGrip() { /* 하드웨어에서 직접 감지 */ }
 *     override fun onLeftRelease() { /* 하드웨어에서 직접 감지 */ }
 *     override fun onRightGrip() { /* 하드웨어에서 직접 감지 */ }
 *     override fun onRightRelease() { /* 하드웨어에서 직접 감지 */ }
 * }
 */
