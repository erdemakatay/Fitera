package com.fitera.app.util

import java.util.Locale

private val NameWord = Regex("""[^\s\-'’]+""")

fun String.asPersonName(locale: Locale): String = NameWord.replace(this) { word ->
    word.value.lowercase(locale).replaceFirstChar { it.titlecase(locale) }
}
