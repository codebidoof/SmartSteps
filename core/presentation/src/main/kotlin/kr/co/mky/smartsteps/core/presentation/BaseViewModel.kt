package kr.co.mky.smartsteps.core.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 모든 화면의 ViewModel이 상속하는 MVI 기반
 *
 * @param S 화면에 표시할 내용을 모두 담은 상태
 * @param A 화면이 보내는 사용자 액션
 * @param E 한 번만 전달할 이벤트. 이벤트가 없는 화면은 [Nothing]을 쓴다.
 */
abstract class BaseViewModel<S, A, E>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    // 받는 쪽이 없는 동안 보관하고, 전달한 이벤트는 다시 보내지 않는다.
    private val _events = Channel<E>(Channel.BUFFERED)
    val events: Flow<E> = _events.receiveAsFlow()

    abstract fun onAction(action: A)

    protected fun updateState(reducer: (S) -> S) = _state.update(reducer)

    protected fun sendEvent(event: E) {
        viewModelScope.launch { _events.send(event) }
    }
}
