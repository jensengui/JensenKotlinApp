package com.example.jensenkotlinapp.config

import com.example.jensenkotlinapp.BuildConfig

object AppConfigProvider {
    fun fromBuildConfig(): AppConfig =
        AppConfig(
            contentRemoteMode = ContentRemoteMode.from(BuildConfig.CONTENT_REMOTE_MODE),
            contentBaseUrl = BuildConfig.CONTENT_BASE_URL,
        )
}
