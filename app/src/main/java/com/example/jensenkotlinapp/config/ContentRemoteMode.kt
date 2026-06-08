package com.example.jensenkotlinapp.config

/**
 * 内容远程数据源的模式选择。
 *
 * Fake：使用 FakeContentRemoteDataSource，返回内置中文示例数据。
 * Retrofit：使用 RetrofitContentRemoteDataSource + 真实/Mock 后端。
 * 当前默认值为 Fake（未对接真实公网 API）。
 */
enum class ContentRemoteMode {
    Fake,
    Retrofit,
    ;

    companion object {
        fun from(value: String): ContentRemoteMode =
            when (value.lowercase()) {
                "retrofit" -> Retrofit
                else -> Fake
            }
    }
}
