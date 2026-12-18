package kr.warruru.move

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

enum class Cue(val file: Int) {
    CLICK(R.raw.click), WARN(R.raw.warn), DROP(R.raw.drop), WIN(R.raw.win), LOSE(R.raw.lose)
}

class GameSounds(context: Context) {
    private val pool = SoundPool.Builder().setMaxStreams(3).setAudioAttributes(
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
    ).build()
    private val ids = Cue.entries.associateWith { pool.load(context, it.file, 1) }
    fun play(cue: Cue) { pool.play(ids.getValue(cue), .78f, .78f, 1, 0, 1f) }
    private val track = android.media.MediaPlayer.create(context, R.raw.music)?.apply {
        isLooping = true
        setVolume(.46f, .46f)
    }

    fun music(enabled: Boolean, rewind: Boolean) {
        track?.apply {
            if (enabled) {
                if (!isPlaying) start()
            } else {
                if (isPlaying) pause()
                if (rewind && currentPosition > 0) seekTo(0)
            }
        }
    }

    fun close() {
        track?.release()
        pool.release()
    }
}
