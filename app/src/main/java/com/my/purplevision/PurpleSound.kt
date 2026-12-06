package com.my.purplevision

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

object PurpleSound {

    private var pool: SoundPool? = null
    private val sounds = mutableMapOf<String, Int>()
    private val loaded = mutableSetOf<Int>()

    var enabled = true
    var volume = 0.85f

    fun init(context: Context) {
        if (pool != null) return

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val player = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(attributes)
            .build()

        pool = player

        player.setOnLoadCompleteListener { _, id, status ->
            if (status == 0) {
                loaded.add(id)
                if (id == sounds["startup"]) {
                    play("startup")
                }

            }
        }

        val resources = mapOf(
            "click" to R.raw.pv_click,
            "open" to R.raw.pv_open,
            "enable" to R.raw.pv_enable,
            "disable" to R.raw.pv_disable,
            "success" to R.raw.pv_success,
            "error" to R.raw.pv_error,
            "startup" to R.raw.pv_startup
        )

        resources.forEach { (name, resource) ->
            sounds[name] = player.load(context, resource, 1)
        }
    }

    fun play(name: String) {
        if (!enabled) return
        if (name == "startup") {
            if (!com.my.purplevision.ui.components.PurpleExperience.startup) return
        } else {
            if (!com.my.purplevision.ui.components.PurpleExperience.sounds) return
        }

        val id = sounds[name] ?: return
        if (id !in loaded) return

        val level = com.my.purplevision.ui.components.PurpleExperience.volume.coerceIn(0f, 1f)

        pool?.play(id, level, level, 1, 0, 1f)
    }

    fun release() {
        pool?.release()
        pool = null
        sounds.clear()
        loaded.clear()
    }
}
