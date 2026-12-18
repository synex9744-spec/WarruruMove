package kr.warruru.move

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.Job
import kr.warruru.move.game.Course
import kr.warruru.move.game.Delivery
import kr.warruru.move.game.Outcome
import kr.warruru.move.game.Ride

enum class Page { HOME, HELP, READY, DRIVE, PAUSE, RESULT }

data class Best(val score: Int = 0, val stars: Int = 0)

/** 주행 상태는 여기 한 곳에서만 바뀐다. 저장하는 값은 코스별 최고 기록과 사용자 설정뿐이다. */
class MovingGame(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("warruru", 0)
    private val audio = GameSounds(app)
    var sound by mutableStateOf(prefs.getBoolean("sound", true))
        private set
    private var screen by mutableStateOf(Page.HOME)
    var page: Page
        get() = screen
        private set(value) {
            screen = value
            syncMusic()
        }

    private var active = false
    fun foreground(value: Boolean) {
        active = value
        syncMusic()
    }

    private fun syncMusic() {
        audio.music(active && sound && page == Page.DRIVE,
            page != Page.DRIVE && page != Page.PAUSE)
    }

    var course by mutableStateOf(Course.entries.getOrElse(prefs.getInt("route", 0)) { Course.ALLEY })
        private set
    var ride by mutableStateOf(Ride(course))
        private set
    var pressed by mutableStateOf(false)
        private set
    var serial by mutableIntStateOf(0)
        private set
    var record by mutableStateOf(readBest())
        private set
    var improved by mutableStateOf(false)
        private set
    private var currentJob: Job? = null
    private var lastWarning = -1000
    private var pulse = 0
    private var previouslyReady = false

    private fun readBest() = Best(prefs.getInt("best_v2_${course.name}", 0),
        prefs.getInt("stars_v2_${course.name}", 0))

    private fun play(cue: Cue) {
        if (sound) audio.play(cue)
    }

    fun toggleSound() {
        sound = !sound
        syncMusic()
        prefs.edit { putBoolean("sound", sound) }
        play(Cue.CLICK)
    }

    fun choose(change: Int) {
        if (page != Page.HOME) return
        course = Course.entries[Math.floorMod(course.ordinal + change, Course.entries.size)]
        prefs.edit { putInt("route", course.ordinal) }
        record = readBest()
        ride = Ride(course)
        play(Cue.CLICK)
    }

    fun help() { if (page == Page.HOME) page = Page.HELP }

    fun home() {
        stopInput()
        currentJob?.cancel()
        page = Page.HOME
        ride = Ride(course)
        play(Cue.CLICK)
    }

    fun prepare() {
        stopInput()
        currentJob?.cancel()
        ride = Ride(course)
        improved = false
        lastWarning = -1000
        page = Page.READY
        trace("READY")
        play(Cue.CLICK)
    }

    fun next() {
        if (page != Page.RESULT || ride.outcome != Outcome.ARRIVED) return
        page = Page.HOME
        choose(1)
        prepare()
    }

    fun pedal(down: Boolean) {
        if (page != Page.READY && page != Page.DRIVE) return
        if (down && page == Page.READY) {
            serial++
            page = Page.DRIVE
        }
        // 짧은 접근성 가속 도중 실제 터치가 시작되면 남은 자동 해제를 지운다.
        pulse = 0
        if (pressed == down) return
        pressed = down
        trace(if (down) "GAS" else "BRAKE")
    }

    /** 접근성 클릭이나 키보드 선택도 짧은 가속으로 변환한다. */
    fun tapPedal() {
        pedal(true)
        if (pressed) pulse = Delivery.HZ / 2
    }

    private fun stopInput() {
        pressed = false
        pulse = 0
    }

    fun pause(reason: String) {
        if (page != Page.DRIVE && page != Page.READY) return
        previouslyReady = page == Page.READY
        stopInput()
        page = Page.PAUSE
        trace("PAUSE reason=$reason")
        currentJob?.cancel()
    }

    fun resume() {
        if (page != Page.PAUSE) return
        if (!previouslyReady) serial++
        page = if (previouslyReady) Page.READY else Page.DRIVE
        trace("RESUME")
    }

    fun back() {
        when (page) {
            Page.READY, Page.DRIVE -> pause("back")
            Page.PAUSE -> resume()
            Page.HELP, Page.RESULT -> home()
            Page.HOME -> Unit
        }
    }

    fun attach(id: Int, job: Job): Boolean {
        if (id != serial || page != Page.DRIVE) return false
        currentJob?.cancel()
        currentJob = job
        trace("START", id)
        return true
    }

    fun detach(id: Int, job: Job, cancelled: Boolean) {
        if (currentJob === job) currentJob = null
        trace("STOP cancelled=$cancelled", id)
    }

    fun advance(id: Int, count: Int) {
        if (id != serial || page != Page.DRIVE || count == 0) return
        val old = ride
        var next = old
        repeat(count) {
            if (next.outcome == Outcome.DRIVING) {
                next = Delivery.step(next, pressed)
                if (pulse > 0 && --pulse == 0) pressed = false
            }
        }
        ride = next
        if (next.cargo != old.cargo) {
            trace("DROP")
            play(Cue.DROP)
        } else if (next.tension >= 0.8 && old.tension < 0.8 && next.ticks - lastWarning > Delivery.HZ * 2) {
            lastWarning = next.ticks
            play(Cue.WARN)
        }
        if (next.ticks / Delivery.HZ != old.ticks / Delivery.HZ) trace("TICK")
        if (next.outcome != Outcome.DRIVING) finish(next)
    }

    private fun finish(result: Ride) {
        stopInput()
        page = Page.RESULT
        if (result.outcome == Outcome.ARRIVED) {
            improved = result.score > record.score
            record = Best(maxOf(record.score, result.score), maxOf(record.stars, result.stars))
            prefs.edit {
                putInt("best_v2_${course.name}", record.score)
                putInt("stars_v2_${course.name}", record.stars)
            }
            play(Cue.WIN)
        } else {
            play(Cue.LOSE)
        }
        trace("FINISH result=${result.outcome} score=${result.score} stars=${result.stars}")
    }

    fun trace(event: String, id: Int = serial) {
        Log.d("Warruru", "$event id=$id route=${course.name} page=$page tick=${ride.ticks} " +
            "mm=${(ride.meters * 1000).toInt()} cargo=${ride.cargo} kmh=${ride.kmh} gas=$pressed")
    }

    override fun onCleared() {
        currentJob?.cancel()
        audio.close()
    }
}
