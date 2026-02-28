package com.example.campgroundexplorer

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
data class CampgroundResponse(
    val data: List<Campground>?
)

@Parcelize
@Serializable
data class Campground(
    val name: String?,
    val description: String?,
    val latLong: String?,
    val images: List<CampgroundImage>?
) : Parcelable {
    val imageUrl: String?
        get() = images?.firstOrNull()?.url
}

@Parcelize
@Serializable
data class CampgroundImage(
    val url: String?,
    val title: String?
) : Parcelable
