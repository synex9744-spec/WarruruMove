package kr.warruru.move.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kr.warruru.move.GameLoop
import kr.warruru.move.MovingGame
import kr.warruru.move.Page
import kr.warruru.move.game.Course
import kr.warruru.move.game.Outcome
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MovingDay(game: MovingGame) {
    val page = game.page
    BackHandler(enabled = page != Page.HOME) { game.back() }
    if (page == Page.DRIVE) GameLoop(game, game.serial)
    BoxWithConstraints(Modifier.fillMaxSize().background(plum).windowInsetsPadding(WindowInsets.safeDrawing)) {
        val wide = maxWidth > maxHeight * 1.15f
        val home = page == Page.HOME || page == Page.HELP
        val modal = page == Page.PAUSE || page == Page.RESULT || page == Page.HELP
        val content = if (modal) Modifier.clearAndSetSemantics { } else Modifier
        if (wide) {
            val panelWidth = (maxWidth * .41f).coerceIn(minOf(304.dp, maxWidth * .51f), maxWidth * .51f)
            Row(content.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                Scene(game, home, Modifier.weight(1f).fillMaxHeight())
                Dock(game, home, Modifier.width(panelWidth).verticalScroll(rememberScrollState()))
            }
        } else {
            Column(content.fillMaxSize()) {
                Scene(game, home, Modifier.fillMaxWidth().weight(1f))
                Dock(game, home, Modifier.fillMaxWidth())
            }
        }
        if (modal) PopUp(game)
    }
}

@Composable
private fun Scene(game: MovingGame, home: Boolean, modifier: Modifier) {
    BoxWithConstraints(modifier) {
        Street(Modifier.fillMaxSize(), home) { game.ride }
        if (home) {
            HomeBanner(game)
        } else {
            val compact = maxHeight < 445.dp
            DriveHeader(game, compact)
            RoadNotice(game, Modifier.align(Alignment.TopCenter)
                .padding(top = if (compact) 100.dp else 146.dp), compact)
            if (maxHeight > 460.dp) {
                RouteMap(game, Modifier.align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp).widthIn(max = 510.dp).fillMaxWidth(.88f).height(41.dp))
            }
        }
    }
}

@Composable
private fun Dock(game: MovingGame, home: Boolean, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val narrow = maxWidth < 325.dp
        val layout = Modifier.widthIn(max = 620.dp).fillMaxWidth()
            .padding(horizontal = if (narrow) 10.dp else 21.dp, vertical = 18.dp)
        if (home) CoursePicker(game, layout, narrow) else Dashboard(game, layout)
    }
}

@Composable
private fun HomeBanner(game: MovingGame) {
    Row(Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        RoundButton(if (game.sound) Symbol.SOUND else Symbol.MUTE, game::toggleSound)
        RoundButton(Symbol.HELP, game::help)
    }
    Canvas(Modifier.fillMaxWidth().fillMaxHeight(.52f)) {
        val s = minOf(size.width / 364f, size.height / 252f)
        Ink(drawContext.canvas.nativeCanvas).group(size.width * .5f, size.height * .503f, s, -5f) {
            fun title(y: Float, word: String, color: Int) {
                letters(word, 0f, y + 5f, 62f, 0x42243B, 9f)
                letters(word, 0f, y, 62f, 0x42243B, 8.5f)
                letters(word, 0f, y, 62f, color, 2.4f)
                letters(word, 0f, y, 62f, color)
            }
            title(-5f, "와르르", 0xFFF6DA)
            title(60f, "이삿날", 0xFFAC51)
            for (i in -1..1 step 2) {
                line(108f * i, 4f, 125f * i, -3f, 0x663344, 4f)
                line(109f * i, 17f, 130f * i, 19f, 0x663344, 4f)
                line(106f * i, 30f, 120f * i, 42f, 0x663344, 4f)
            }
        }
    }
}

@Composable
private fun CoursePicker(game: MovingGame, modifier: Modifier, narrow: Boolean) {
    val road = game.course
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            RoundButton(Symbol.PREV) { game.choose(-1) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Label(if (narrow) road.title else "0${road.ordinal + 1}   ${road.title}",
                    if (narrow) 17 else 21, paper, FontWeight.Black)
                Spacer(Modifier.height(3.dp))
                Label("${road.level} · ${road.length.toInt()}m · ${road.limit}초", if (narrow) 12 else 14, pale)
            }
            RoundButton(Symbol.NEXT) { game.choose(1) }
        }
        Spacer(Modifier.height(14.dp))
        if (game.record.score > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Stars(game.record.stars, Modifier.size(66.dp, 19.dp))
                Spacer(Modifier.width(8.dp))
                Label("최고 ${game.record.score}점", 14, butter)
            }
        } else {
            Label("짐 6개 중 3개 이상을 지켜요", 14, butter)
        }
        Spacer(Modifier.height(15.dp))
        Action("출발하기", "start", click = game::prepare)
    }
}

@Composable
private fun Stars(n: Int, modifier: Modifier) {
    Canvas(modifier) {
        val span = size.width / 3f
        val radius = minOf(span, size.height) * .49f
        repeat(3) { j ->
            val path = Path()
            for (i in 0..9) {
                val a = (-90 + i * 36) * PI / 180
                val r = radius * if (i % 2 == 0) 1f else .53f
                val x = span * (j + .5f) + r * cos(a).toFloat()
                val y = size.height * .5f + r * sin(a).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, if (j < n) butter else Color(0xFF765367))
        }
    }
}

@Composable
private fun PopUp(game: MovingGame) {
    // 터치 차단막은 버튼의 부모가 아닌, 카드 뒤에 있는 별도의 형제 레이어다.
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Spacer(Modifier.matchParentSize().background(Color(0xAB211328)).modalBarrier())
        Column(Modifier.padding(18.dp).widthIn(max = 368.dp).fillMaxWidth()
            .background(plum, RoundedCornerShape(26.dp)).verticalScroll(rememberScrollState())
            .padding(23.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(13.dp)) {
            when (game.page) {
                Page.HELP -> {
                    Label("무사히 이사하는 법", 23, butter, FontWeight.Black)
                    Tip("1   페달 하나로 운전해요", "꾹 누르면 가속하고 떼면 감속해요. 처음 페달을 누를 때 시간이 흐릅니다.")
                    Tip("2   언덕 앞에서 손을 떼요", "시속 36km를 넘으면 밧줄이 더 팽팽해져요. 장력이 100% 이상으로 0.3초 이어지면 짐이 떨어져요.")
                    Tip("3   세 개 이상 남기세요", "시간 안에 짐 3개를 배달하면 성공, 5개면 별 두 개예요. 이 코스에서 6개를 ${game.course.par}초 안에 옮기면 별 세 개!")
                    Action("알겠어요", "closeHelp", click = game::home)
                }
                Page.PAUSE -> {
                    Label("잠깐 정차", 25, butter, FontWeight.Black)
                    Label("${game.course.title}   ·   짐 ${game.ride.cargo}개   ·   ${game.ride.remainingMeters}m 남음", 14, pale)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RoundButton(if (game.sound) Symbol.SOUND else Symbol.MUTE, game::toggleSound)
                        Spacer(Modifier.width(12.dp))
                        Label(if (game.sound) "효과음 켜짐" else "효과음 꺼짐", 14, paper)
                    }
                    Action("계속하기", "resume", click = game::resume)
                    Action("처음부터", "restart", secondary = true, click = game::prepare)
                    Action("코스 선택", "home", secondary = true, click = game::home)
                }
                Page.RESULT -> Result(game)
                else -> Unit
            }
        }
    }
}

@Composable
private fun Tip(title: String, body: String) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Label(title, 16)
        Label(body, 14, pale, FontWeight.Normal, lines = 5)
    }
}

@Composable
private fun Result(game: MovingGame) {
    val ride = game.ride
    val won = ride.outcome == Outcome.ARRIVED
    val title = when (ride.outcome) {
        Outcome.ARRIVED -> if (ride.cargo == 6) "완벽한 이사!" else "이사 완료!"
        Outcome.SPILLED -> "와르르! 짐이 쏟아졌어요"
        Outcome.TIMEOUT -> "약속 시간이 지났어요"
        else -> return
    }
    Label(title, 22, butter, FontWeight.Black, lines = 2, center = true)
    if (won) Stars(ride.stars, Modifier.size(165.dp, 45.dp))
    Label("${ride.course.title}   ·   짐 ${ride.cargo}개   ·   ${String.format(Locale.US, "%.2f", ride.seconds)}초", 15, paper)
    if (won) {
        Label("${if (game.improved) "최고 기록!  " else ""}${ride.score}점", 19, butter)
        if (ride.stars < 3) Label("별 셋 목표   짐 6개 · ${ride.course.par}초 이내", 13, pale)
        Action(if (game.course == Course.NIGHT) "첫 코스로" else "다음 코스", "next", click = game::next)
    } else {
        Label(if (ride.outcome == Outcome.TIMEOUT) "평지에서 조금 더 길게 가속해 보세요."
            else "언덕 표지가 나타나면 미리 감속해 보세요.", 14, pale, lines = 2, center = true)
    }
    Action("다시 도전", "retry", won, game::prepare)
    Action("코스 선택", "home", true, game::home)
}
