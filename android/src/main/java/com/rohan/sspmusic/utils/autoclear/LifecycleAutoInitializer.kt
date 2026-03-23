package com.rohan.sspmusic.utils.autoclear

import androidx.lifecycle.DefaultLifecycleObserver

interface LifecycleAutoInitializer<T> : DefaultLifecycleObserver {
    var value: T?
}
