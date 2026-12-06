package com.my.purplevision.ui.components

object PurpleAudio {

    var player: ((String) -> Unit)? = null

    fun click() {
        player?.invoke("click")
    }

    fun open() {
        player?.invoke("click")
    }

    fun toggle(enabled: Boolean) {
        player?.invoke("click")
    }

    fun success() {
        player?.invoke("success")
    }
}
