package com.rohan.common.providers.utils

import co.touchlab.kermit.Kermit
import com.rohan.common.core_components.utils.createHttpClient
import com.rohan.common.database.getLogger
import com.rohan.common.models.TrackDetails
import com.rohan.common.providers.placeholders.FileManagerPlaceholder
import com.rohan.common.providers.youtube.YoutubeProvider
import com.rohan.common.providers.youtube_music.YoutubeMusic
import com.rohan.common.providers.youtube_to_mp3.requests.YoutubeMp3

object CommonUtils {
    val httpClient by lazy { createHttpClient() }
    val logger by lazy { Kermit(getLogger()) }
    val youtubeProvider by lazy { YoutubeProvider(httpClient, logger, FileManagerPlaceholder) }
    val youtubeMp3 = YoutubeMp3(httpClient, logger)
    val youtubeMusic = YoutubeMusic(logger, httpClient, youtubeProvider, youtubeMp3, FileManagerPlaceholder)

    fun getYTQueryString(trackDetails: TrackDetails) = "${trackDetails.title} - ${trackDetails.artists.joinToString(",")}"
}