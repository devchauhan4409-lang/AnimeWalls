package com.animewalls.app.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Query

interface SafebooruApi {

    @GET("index.php?page=dapi&s=post&q=index&json=1")
    suspend fun fetchPostsRaw(
        @Query("tags") tags: String,
        @Query("limit") limit: Int = 24,
        @Query("pid") pageIndex: Int = 0
    ): ResponseBody

    companion object {
        const val BASE_URL = "https://safebooru.org/"
    }
}
