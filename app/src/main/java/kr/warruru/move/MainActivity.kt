package kr.warruru.move

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import kr.warruru.move.ui.MovingDay

class MainActivity : ComponentActivity() {
    private val game by viewModels<MovingGame>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0),
            navigationBarStyle = SystemBarStyle.dark(0)
        )
        setContent { MovingDay(game) }
    }

    override fun onPause() {
        // 프레임 요청이 끊기는 순간에도 취소가 실행되도록 생명 주기에서 먼저 처리한다.
        game.foreground(false)
        game.pause("background")
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        game.foreground(true)
        game.trace("FOREGROUND")
    }
}
