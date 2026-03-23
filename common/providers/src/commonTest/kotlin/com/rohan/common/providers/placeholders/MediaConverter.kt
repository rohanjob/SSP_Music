package com.rohan.common.providers.placeholders

import com.rohan.common.core_components.media_converter.MediaConverter
import com.rohan.common.models.AudioQuality
import com.rohan.common.models.event.coroutines.SuspendableEvent

val MediaConverterPlaceholder = object : MediaConverter() {
    override suspend fun convertAudioFile(
        inputFilePath: String,
        outputFilePath: String,
        audioQuality: AudioQuality,
        progressCallbacks: (Long) -> Unit
    ): SuspendableEvent<String, Throwable> = SuspendableEvent.success("")
}