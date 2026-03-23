package com.shabinder.common.models

import com.shabinder.common.translations.Strings

sealed class SSPMusicException(override val message: String) : Exception(message) {

    data class FeatureNotImplementedYet(override val message: String = Strings.featureUnImplemented()) : SSPMusicException(message)
    data class NoInternetException(override val message: String = Strings.checkInternetConnection()) : SSPMusicException(message)

    data class MP3ConversionFailed(
        val extraInfo: String? = null,
        override val message: String = /*${Strings.mp3ConverterBusy()} */"CAUSE:$extraInfo"
    ) : SSPMusicException(message)

    data class GeoLocationBlocked(
        val extraInfo: String? = null,
        override val message: String = "This Content is not Accessible from your Location, try using a VPN! \nCAUSE:$extraInfo"
    ) : SSPMusicException(message)

    data class UnknownReason(
        val exception: Throwable? = null,
        override val message: String = Strings.unknownError()
    ) : SSPMusicException(message)

    data class NoMatchFound(
        val trackName: String? = null,
        override val message: String = "$trackName : ${Strings.noMatchFound()}"
    ) : SSPMusicException(message)

    data class YoutubeLinkNotFound(
        val videoID: String? = null,
        override val message: String = "${Strings.noLinkFound()}: $videoID"
    ) : SSPMusicException(message)

    data class DownloadLinkFetchFailed(
        val errorTrace: String
    ) : SSPMusicException(errorTrace) {
        constructor(
            trackName: String,
            jioSaavnError: Throwable,
            ytMusicError: Throwable,
            errorTrace: String = "${Strings.noLinkFound()}: $trackName," +
                    " \n YtMusic Error's StackTrace: ${ytMusicError.stackTraceToString()} \n " +
                    " \n JioSaavn Error's StackTrace: ${jioSaavnError.stackTraceToString()} \n "
        ): this(errorTrace)
    }

    data class LinkInvalid(
        val link: String? = null,
        override val message: String = "${Strings.linkNotValid()}\n ${link ?: ""}"
    ) : SSPMusicException(message)
}
