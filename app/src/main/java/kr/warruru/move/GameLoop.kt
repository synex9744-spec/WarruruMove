package kr.warruru.move

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kr.warruru.move.game.TickClock

/** 일시정지 화면에서는 이 컴포저블을 트리에서 뺀다. 재개할 때 시간 기준점도 새로 잡는다. */
@Composable
fun GameLoop(game: MovingGame, id: Int) {
    LaunchedEffect(game, id, game.ride.ticks) {
        val job = coroutineContext.job
        if (!game.attach(id, job)) return@LaunchedEffect
        val clock = TickClock()
        try {
            while (isActive && game.page == Page.DRIVE && game.serial == id) {
                val now = withFrameNanos { it }
                if (isActive) game.advance(id, clock.advance(now))
            }
        } finally {
            game.detach(id, job, job.isCancelled)
        }
    }
}
