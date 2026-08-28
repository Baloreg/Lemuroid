/*
 * RetrogradeApplicationComponent.kt
 *
 * Copyright (C) 2017 Retrograde Project
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package com.swordfish.lemuroid.app

import com.swordfish.lemuroid.app.mobile.feature.settings.SettingsManager
import com.swordfish.lemuroid.app.shared.cheevos.CheevosNotificationManager
import com.swordfish.lemuroid.app.shared.cheevos.CheevosTranslator
import com.swordfish.lemuroid.app.shared.library.CoreUpdateWork
import com.swordfish.lemuroid.app.shared.library.LibraryIndexWork
import com.swordfish.lemuroid.app.shared.savesync.SaveSyncWork
import com.swordfish.lemuroid.app.shared.storage.cache.CacheCleanerWork
import com.swordfish.lemuroid.app.tv.CignuroidTVApplicationModule
import com.swordfish.lemuroid.app.tv.channel.ChannelUpdateWork
import com.swordfish.lemuroid.lib.injection.AndroidWorkerInjectionModule
import com.swordfish.lemuroid.lib.injection.PerApp
import com.swordfish.libretrodroid.CheevosNetworkClient
import com.swordfish.libretrodroid.CheevosEventListener
import dagger.Component
import dagger.android.AndroidInjector
import dagger.android.support.AndroidSupportInjectionModule

@Component(
    modules = [
        AndroidSupportInjectionModule::class,
        AndroidWorkerInjectionModule::class,
        CignuroidApplicationModule::class,
        LibraryIndexWork.Module::class,
        SaveSyncWork.Module::class,
        ChannelUpdateWork.Module::class,
        CoreUpdateWork.Module::class,
        CacheCleanerWork.Module::class,
        CignuroidTVApplicationModule::class,
    ],
)
@PerApp
interface CignuroidApplicationComponent : AndroidInjector<CignuroidApplication> {
    fun cheevosNetworkClient(): CheevosNetworkClient
    fun cheevosEventListener(): CheevosEventListener
    fun cheevosNotificationManager(): CheevosNotificationManager
    fun cheevosTranslator(): CheevosTranslator
    fun settingsManager(): SettingsManager

    @Component.Builder
    abstract class Builder : AndroidInjector.Builder<CignuroidApplication>() {
        abstract override fun build(): CignuroidApplicationComponent
    }
}
