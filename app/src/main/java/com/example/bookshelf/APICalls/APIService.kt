package com.example.bookshelf.APICalls

import retrofit2.http.GET

interface APIService {
    @GET("b/CNGI")
    suspend fun getAllBooks(): List<AllBookDataModel>
}