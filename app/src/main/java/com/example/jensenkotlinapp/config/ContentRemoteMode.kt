package com.example.jensenkotlinapp.config

internal enum class ContentRemoteMode {
    Fake,
    Retrofit;

    companion object {
        fun from(value: String): ContentRemoteMode = when (value.lowercase()) {
            "retrofit" -> Retrofit
            else -> Fake
        }
    }
}
