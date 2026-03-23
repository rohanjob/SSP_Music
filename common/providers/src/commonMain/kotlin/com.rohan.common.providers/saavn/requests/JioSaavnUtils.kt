package com.rohan.common.providers.saavn.requests

import com.rohan.common.utils.unescape

expect suspend fun decryptURL(url: String): String

internal fun String.format(): String {
    return this.unescape()
        .replace("&quot;", "'")
        .replace("&amp;", "&")
        .replace("&#039;", "'")
        .replace("&copy;", "©")
}
