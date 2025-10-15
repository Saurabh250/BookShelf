package com.example.bookshelf.APICalls

import com.google.gson.annotations.SerializedName

data class AllBookDataModel(
    @SerializedName("id") var id: String? = null,
    @SerializedName("image") var image: String? = null,
    @SerializedName("score") var score: Double? = null,
    @SerializedName("popularity") var popularity: Int? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("publishedChapterDate") var publishedChapterDate: Int? = null
)
