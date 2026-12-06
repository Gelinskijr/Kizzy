/*
 *
 *  ******************************************************************
 *  *  * Copyright (C) 2022
 *  *  * ServiceModule.kt is part of Kizzy
 *  *  *  and can not be copied and/or distributed without the express
 *  *  * permission of yzziK(Vaibhav)
 *  *  *****************************************************************
 *
 *
 */

package com.my.purplevision.data.di

import com.my.purplevision.data.rpc.PurpleVisionRPC
import com.my.purplevision.domain.interfaces.Logger
import com.my.purplevision.domain.repository.PurpleVisionRepository
import com.my.purplevision.preference.Prefs
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent
import purplevision.gateway.DiscordWebSocket
import purplevision.gateway.DiscordWebSocketImpl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Module
@InstallIn(ServiceComponent::class)
object ServiceModule {
    @Provides
    fun providesDiscordWebsocket(
        logger: Logger
    ): DiscordWebSocket =
        DiscordWebSocketImpl(Prefs[Prefs.TOKEN, ""], logger)

    @Provides
    fun providePurpleVisionRpc(
        purpleVisionRepository: PurpleVisionRepository,
        discordWebSocket: DiscordWebSocket,
        logger: Logger
    ) = PurpleVisionRPC(Prefs[Prefs.TOKEN, ""], purpleVisionRepository, discordWebSocket, logger)

    @Provides
    fun providesCoroutineScope(): CoroutineScope {
        return CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}