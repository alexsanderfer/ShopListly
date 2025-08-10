package io.alexsander.shoplistly.utils

fun Char.isEmoji(): Boolean {
    val code = this.code
    return when {
        // Intervalos de códigos para emojis
        code in 0x1F600..0x1F64F -> true  // Emoticons
        code in 0x1F300..0x1F5FF -> true  // Misc Symbols and Pictographs
        code in 0x1F680..0x1F6FF -> true  // Transport and Map
        code in 0x2600..0x26FF -> true    // Misc symbols
        code in 0x2700..0x27BF -> true    // Dingbats
        code in 0xFE00..0xFE0F -> true    // Variation Selectors
        code in 0x1F900..0x1F9FF -> true  // Supplemental Symbols and Pictographs
        else -> {
            val type = Character.getType(code)
            type.toByte() == Character.SURROGATE || type.toByte() == Character.OTHER_SYMBOL
        }
    }
}