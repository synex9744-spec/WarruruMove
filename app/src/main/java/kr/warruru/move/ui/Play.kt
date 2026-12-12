package kr.warruru.move.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kr.warruru.move.MovingGame
import kr.warruru.move.Page
import kr.warruru.move.game.Course
import kr.warruru.move.game.Ride
import kotlin.math.ceil
import kotlin.math.roundToInt

@Composable
internal fun DriveHeader(game: MovingGame) {
    val light = game.course == Course.NIGHT
    val ink = if (light) paper else plum
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Label("와르르 이삿날", 21, ink, FontWeight.Black)
                Label("0${game.course.ordinal + 1}   /   ${game.course.title}", 13, ink)
            }
            RoundButton(Symbol.PAUSE) { game.pause("button") }
        }
        Spacer(Modifier.height(11.dp))
        Status(game)
    }
}

@Composable
private fun Status(game: MovingGame) {
    val stats by remember(game) {
        derivedStateOf { Triple(game.ride.cargo, ceil(game.ride.remaining).toInt(), ceil(game.ride.timeLeft).toInt()) }
    }
    val (cargo, left, clock) = stats
    Row(Modifier.fillMaxWidth().height(53.dp).background(paper.copy(.94f), RoundedCornerShape(16.dp))
        .padding(horizontal = 15.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Label("짐  $cargo / 6", 16, if (cargo < 4) Color(0xFFAB2430) else plum, FontWeight.Black)
        Label("도착까지 ${left}m", 14, plum)
        Label("${clock}초", 16, if (clock <= 8) Color(0xFFAB2430) else plum, FontWeight.Black)
    }
}

@Composable
internal fun RoadNotice(game: MovingGame, modifier: Modifier) {
    val note by remember(game) {
        derivedStateOf {
            val r = game.ride
            when {
                game.page == Page.READY -> "페달을 누르면 출발해요"
                r.dropAge < 1.0 -> listOf("화분", "상자", "소파", "작은 상자").getOrNull(5 - r.cargo)
                    ?.let { "$it 떨어졌다!" }.orEmpty()
                r.tension >= .94 -> "와르르!  속도를 줄여요"
                r.tension >= .73 -> "짐이 기울어요!"
                r.remaining < 13 -> "도착지 앞이에요"
                else -> warning(r)
            }
        }
    }
    if (note.isNotEmpty()) {
        Box(modifier.clipNotice(game.page == Page.READY), contentAlignment = Alignment.Center) {
            Label(note, 14, paper, FontWeight.ExtraBold, Modifier.padding(horizontal = 15.dp, vertical = 8.dp))
        }
    }
}

private fun Modifier.clipNotice(ready: Boolean) =
    background(if (ready) plum else Color(0xFFA03147), RoundedCornerShape(20.dp))

/** 앞바퀴가 다음 정점에 접근할 때까지 남은 거리로 예고한다. */
private fun warning(r: Ride): String {
    val next = r.course.hills.firstOrNull { it.center > r.meters } ?: return ""
    val distance = next.center - r.meters
    if (distance > maxOf(6.0, r.speed * 1.5) || r.speed < 3.0) return ""
    val word = if (next.height > 0) "언덕" else "내리막"
    return "$word  ${ceil(distance).toInt()}m 전방"
}

@Composable
internal fun Dashboard(game: MovingGame, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val display by remember(game) {
            derivedStateOf { (100 * game.ride.tension).roundToInt().coerceIn(0, 100) to game.ride.kmh }
        }
        val (force, kmh) = display
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Label("밧줄 장력", 14, pale)
            Spacer(Modifier.width(9.dp))
            Label("$force%", 18, if (force < 74) butter else coral, FontWeight.Black)
            Spacer(Modifier.weight(1f))
            Label("$kmh km/h", 17, paper, FontWeight.ExtraBold)
        }
        Spacer(Modifier.height(8.dp))
        Canvas(Modifier.fillMaxWidth().height(11.dp)) {
            val width = size.width / 20
            for (i in 0 until 20) {
                val color = when {
                    i * 5 >= force -> Color(0xFF694151)
                    i > 15 -> Color(0xFFFF6C59)
                    i > 10 -> Color(0xFFFFA358)
                    else -> Color(0xFFFFE488)
                }
                drawRoundRect(color, Offset(i * width, 0f), Size(width * .86f, size.height), CornerRadius(2.dp.toPx()))
            }
        }
        Spacer(Modifier.height(18.dp))
        Pedal(game)
    }
}
