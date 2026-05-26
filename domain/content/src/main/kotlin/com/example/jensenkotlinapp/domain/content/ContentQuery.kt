package com.example.jensenkotlinapp.domain.content

data class ContentQuery(
    val keyword: String = "",
    val page: Int = 1,
    val pageSize: Int = 20,
)
