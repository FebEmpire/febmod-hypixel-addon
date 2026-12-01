package com.feb.addon.config

import com.feb.mod.api.render.ColorUtils
import java.awt.Color

object ESPConfig {
    val blue = ColorUtils.fromHex("#334F8F")
    val Februari10Color = ColorUtils.fromHex("#210FEB")
    val th3w4rd3nscolor = ColorUtils.fromHex("#9E65C2")
    val diegocolor = ColorUtils.fromHex("#5D0002")
    val oblongbootcolor = ColorUtils.fromHex("#BC96E6")
    val maikcolor = ColorUtils.fromHex("#000000")

    var activeColor: Color = blue

    fun setColor(color: Color) {
        activeColor = color
    }
}
