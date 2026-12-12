package kr.warruru.move.ui

import android.view.MotionEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kr.warruru.move.MovingGame

internal val plum = Color(0xFF352138)
internal val paper = Color(0xFFFFF4D7)
internal val butter = Color(0xFFFFD278)
internal val coral = Color(0xFFFF906C)
internal val pale = Color(0xFFE8CED1)

@OptIn(ExperimentalComposeUiApi::class)
internal fun Modifier.modalBarrier() = pointerInteropFilter { true }

@Composable
internal fun Label(
    text: String, size: Int, color: Color = paper, weight: FontWeight = FontWeight.Bold,
    modifier: Modifier = Modifier, lines: Int = 1, center: Boolean = false
) {
    BasicText(text, modifier, style = TextStyle(
        color = color, fontSize = size.sp, fontWeight = weight, lineHeight = (size * 1.31f).sp,
        textAlign = if (center) TextAlign.Center else TextAlign.Start
    ), maxLines = lines, overflow = TextOverflow.Ellipsis)
}

@Composable
internal fun Action(label: String, tag: String, secondary: Boolean = false, click: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    val bg = if (secondary) Color(0xFF563A52) else butter
    Box(Modifier.fillMaxWidth().height(if (secondary) 48.dp else 59.dp)
        .clip(shape).background(if (secondary) Color(0xFF28172C) else Color(0xFFCF794C))
        .testTag(tag).clickable(role = Role.Button, onClick = click)) {
        Box(Modifier.fillMaxWidth().fillMaxHeight(.93f).clip(shape).background(bg),
            contentAlignment = Alignment.Center) {
            Label(label, if (secondary) 15 else 19, if (secondary) paper else plum, FontWeight.Black)
        }
    }
}

internal enum class Symbol(val description: String) {
    HELP("게임 방법"), PAUSE("일시정지"), SOUND("소리 끄기"), MUTE("소리 켜기"),
    PREV("이전 코스"), NEXT("다음 코스"), CLOSE("닫기")
}

@Composable
internal fun RoundButton(icon: Symbol, click: () -> Unit) {
    Box(Modifier.size(48.dp).clip(CircleShape).background(plum.copy(.91f))
        .testTag(icon.name).semantics { contentDescription = icon.description }
        .clickable(role = Role.Button, onClick = click), contentAlignment = Alignment.Center) {
        if (icon == Symbol.HELP) {
            Label("?", 24, butter, FontWeight.Black)
        } else Canvas(Modifier.size(24.dp)) {
            val s = size.width / 24f
            fun stroke(x: Int, y: Int, xx: Int, yy: Int, w: Float = 2.6f, color: Color = paper) {
                drawLine(color, Offset(x * s, y * s), Offset(xx * s, yy * s), w * s, StrokeCap.Round)
            }
            when (icon) {
                Symbol.PAUSE -> { stroke(8, 5, 8, 19, 4f); stroke(16, 5, 16, 19, 4f) }
                Symbol.PREV, Symbol.NEXT -> {
                    val end = if (icon == Symbol.PREV) 8 else 16
                    stroke(24 - end, 5, end, 12)
                    stroke(end, 12, 24 - end, 19)
                }
                Symbol.CLOSE -> { stroke(6, 6, 18, 18); stroke(6, 18, 18, 6) }
                Symbol.SOUND, Symbol.MUTE -> {
                    stroke(3, 10, 3, 14, 3f); stroke(6, 9, 6, 15, 4f)
                    stroke(9, 7, 9, 17, 3.8f); stroke(11, 5, 11, 19)
                    if (icon == Symbol.SOUND) {
                        stroke(16, 9, 16, 15, 2f, butter)
                        stroke(20, 7, 20, 17, 2f, butter)
                    } else {
                        stroke(16, 10, 21, 15, 2f, coral); stroke(16, 15, 21, 10, 2f, coral)
                    }
                }
                else -> Unit
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun Pedal(game: MovingGame) {
    var pointer by remember { mutableIntStateOf(-1) }
    val pressed = game.pressed
    val shape = RoundedCornerShape(19.dp)
    Box(Modifier.fillMaxWidth().height(69.dp).testTag("pedal").clip(shape)
        .background(Color(0xFFC96343))
        .semantics {
            role = Role.Button
            contentDescription = "가속 페달. 누르면 가속하고 떼면 감속해요"
            onClick("잠깐 가속하기") { game.tapPedal(); true }
        }
        .pointerInteropFilter { e ->
            when (e.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    pointer = e.getPointerId(0)
                    game.pedal(true)
                }
                MotionEvent.ACTION_POINTER_UP -> if (e.getPointerId(e.actionIndex) == pointer) {
                    game.pedal(false)
                    pointer = -1
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    game.pedal(false)
                    pointer = -1
                }
            }
            true
        }
    ) {
        Row(Modifier.padding(top = if (pressed) 5.dp else 0.dp).fillMaxWidth().height(63.dp)
            .clip(shape).background(if (pressed) Color(0xFFFFA758) else butter)
            .padding(horizontal = 9.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Canvas(Modifier.size(25.dp)) {
                val u = size.width / 25
                for (i in 0..1) {
                    val x = (3 + 9 * i) * u
                    drawLine(plum, Offset(x, 5*u), Offset(x + 7*u, 12*u), 3*u, StrokeCap.Round)
                    drawLine(plum, Offset(x, 19*u), Offset(x + 7*u, 12*u), 3*u, StrokeCap.Round)
                }
            }
            Spacer(Modifier.width(10.dp))
            Label(if (pressed) "가속 중  ·  떼면 감속" else "꾹 누르면 가속  ·  떼면 감속", 17, plum, FontWeight.Black)
        }
    }
}
