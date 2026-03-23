/*
 *  * Copyright (c)  2021  Shabinder Singh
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

package com.shabinder.common.root.integration

import co.touchlab.stately.ensureNeverFrozen
import co.touchlab.stately.freeze
import com.arkivanov.decompose.*
import com.arkivanov.decompose.router.RouterState
import com.arkivanov.decompose.router.pop
import com.arkivanov.decompose.router.popWhile
import com.arkivanov.decompose.router.push
import com.arkivanov.decompose.router.router
import com.arkivanov.decompose.value.Value
import com.arkivanov.essenty.parcelable.Parcelable
import com.arkivanov.essenty.parcelable.Parcelize
import com.shabinder.common.core_components.analytics.AnalyticsEvent
import com.shabinder.common.core_components.analytics.AnalyticsView
import com.shabinder.common.list.SSPMusicList
import com.shabinder.common.main.SSPMusicMain
import com.shabinder.common.models.Actions
import com.shabinder.common.models.Consumer
import com.shabinder.common.preference.SSPMusicPreference
import com.shabinder.common.root.SSPMusicRoot
import com.shabinder.common.root.SSPMusicRoot.Child
import com.shabinder.common.root.SSPMusicRoot.Dependencies
import com.shabinder.common.root.callbacks.SSPMusicRootCallBacks
import kotlinx.coroutines.flow.MutableStateFlow

internal class SSPMusicRootImpl(
    componentContext: ComponentContext,
    dependencies: Dependencies,
) : SSPMusicRoot, ComponentContext by componentContext, Dependencies by dependencies,
    Actions by dependencies.actions {

    init {
        AnalyticsEvent.AppLaunch.track(analyticsManager)
        instanceKeeper.ensureNeverFrozen()
        Actions.instance = dependencies.actions.freeze()
        appInit.init()
    }

    private val router =
        router<Configuration, Child>(
            initialConfiguration = Configuration.Main,
            handleBackButton = true,
            childFactory = ::createChild
        )

    override val routerState: Value<RouterState<*, Child>> = router.state

    override val toastState = MutableStateFlow("")

    override val callBacks = object : SSPMusicRootCallBacks {
        override fun searchLink(link: String) = onMainOutput(SSPMusicMain.Output.Search(link))
        override fun popBackToHomeScreen() {
            if (router.state.value.activeChild.instance !is Child.Main && router.state.value.backStack.isNotEmpty()) {
                router.popWhile {
                    it !is Configuration.Main
                }
            }
        }

        override fun openPreferenceScreen() {
            router.push(Configuration.Preference)
        }

        override fun showToast(text: String) {
            toastState.value = text
        }
    }

    private fun createChild(
        configuration: Configuration,
        componentContext: ComponentContext,
    ): Child =
        when (configuration) {
            is Configuration.Main -> Child.Main(
                sspMusicMain(
                    componentContext,
                    Consumer(::onMainOutput),
                )
            )

            is Configuration.List -> Child.List(
                sspMusicList(
                    componentContext,
                    configuration.link,
                    Consumer(::onListOutput),
                )
            )

            is Configuration.Preference -> Child.Preference(
                sspMusicPreference(
                    componentContext,
                    Consumer(::onPreferenceOutput),
                )
            )
        }


    private fun sspMusicMain(
        componentContext: ComponentContext,
        output: Consumer<SSPMusicMain.Output>,
    ): SSPMusicMain =
        SSPMusicMain(
            componentContext = componentContext,
            dependencies = object : SSPMusicMain.Dependencies, Dependencies by this {
                override val mainOutput: Consumer<SSPMusicMain.Output> = output
                override val mainAnalytics = object : SSPMusicMain.Analytics {
                    override fun donationDialogVisit() {
                        AnalyticsEvent.DonationDialogOpen.track(analyticsManager)
                    }
                }
            }
        )

    private fun sspMusicList(
        componentContext: ComponentContext,
        link: String,
        output: Consumer<SSPMusicList.Output>
    ): SSPMusicList =
        SSPMusicList(
            componentContext = componentContext,
            dependencies = object : SSPMusicList.Dependencies, Dependencies by this {
                override val link: String = link
                override val listOutput: Consumer<SSPMusicList.Output> = output
                override val listAnalytics = object : SSPMusicList.Analytics {}
            }
        )

    private fun sspMusicPreference(
        componentContext: ComponentContext,
        output: Consumer<SSPMusicPreference.Output>
    ): SSPMusicPreference =
        SSPMusicPreference(
            componentContext = componentContext,
            dependencies = object : SSPMusicPreference.Dependencies, Dependencies by this {
                override val prefOutput: Consumer<SSPMusicPreference.Output> = output
                override val preferenceAnalytics = object : SSPMusicPreference.Analytics {}
            }
        )

    private fun onMainOutput(output: SSPMusicMain.Output) =
        when (output) {
            is SSPMusicMain.Output.Search -> {
                router.push(Configuration.List(link = output.link))
                AnalyticsView.ListScreen.track(analyticsManager)
            }
        }

    private fun onListOutput(output: SSPMusicList.Output): Unit =
        when (output) {
            is SSPMusicList.Output.Finished -> {
                if (router.state.value.activeChild.instance is Child.List && router.state.value.backStack.isNotEmpty()) {
                    router.pop()
                }
                AnalyticsView.HomeScreen.track(analyticsManager)
            }
        }

    private fun onPreferenceOutput(output: SSPMusicPreference.Output): Unit =
        when (output) {
            is SSPMusicPreference.Output.Finished -> {
                if (router.state.value.activeChild.instance is Child.Preference && router.state.value.backStack.isNotEmpty()) {
                    router.pop()
                }
                Unit
            }
        }

    private sealed class Configuration : Parcelable {
        @Parcelize
        object Main : Configuration()

        @Parcelize
        object Preference : Configuration()

        @Parcelize
        data class List(val link: String) : Configuration()
    }
}
