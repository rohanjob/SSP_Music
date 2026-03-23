/*
 *  * Copyright (c)  2021  Rohan Singh
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  *  You should have received a copy of the GNU General Public License
 *  *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.rohan.common.root

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.RouterState
import com.arkivanov.decompose.value.Value
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.rohan.common.core_components.analytics.AnalyticsManager
import com.rohan.common.core_components.file_manager.FileManager
import com.rohan.common.core_components.preference_manager.PreferenceManager
import com.rohan.common.di.ApplicationInit
import com.rohan.common.list.SSPMusicList
import com.rohan.common.main.SSPMusicMain
import com.rohan.common.models.Actions
import com.rohan.common.models.DownloadStatus
import com.rohan.common.preference.SSPMusicPreference
import com.rohan.common.providers.FetchPlatformQueryResult
import com.rohan.common.root.SSPMusicRoot.Dependencies
import com.rohan.common.root.callbacks.SSPMusicRootCallBacks
import com.rohan.common.root.integration.SSPMusicRootImpl
import com.rohan.database.Database
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

interface SSPMusicRoot {

    val routerState: Value<RouterState<*, Child>>

    val toastState: MutableStateFlow<String>

    val callBacks: SSPMusicRootCallBacks

    sealed class Child {
        data class Main(val component: SSPMusicMain) : Child()
        data class List(val component: SSPMusicList) : Child()
        data class Preference(val component: SSPMusicPreference) : Child()
    }

    interface Dependencies {
        val appInit: ApplicationInit
        val storeFactory: StoreFactory
        val database: Database?
        val fetchQuery: FetchPlatformQueryResult
        val fileManager: FileManager
        val preferenceManager: PreferenceManager
        val analyticsManager: AnalyticsManager
        val downloadProgressFlow: MutableSharedFlow<HashMap<String, DownloadStatus>>
        val actions: Actions
    }
}

@Suppress("FunctionName") // Factory function
fun SSPMusicRoot(componentContext: ComponentContext, dependencies: Dependencies): SSPMusicRoot =
    SSPMusicRootImpl(componentContext, dependencies)
