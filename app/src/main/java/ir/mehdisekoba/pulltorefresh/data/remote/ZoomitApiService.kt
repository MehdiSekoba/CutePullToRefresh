package ir.mehdisekoba.pulltorefresh.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET

interface ZoomitApiService {

    @GET("feed/")
    suspend fun getFeed(): ResponseBody
}