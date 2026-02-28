package com.example.campgroundexplorer

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.campgroundexplorer.databinding.ActivityMainBinding
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers.IO
import kotlinx.coroutines.launch
import okhttp3.*
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val campgrounds = mutableListOf<Campground>()
    private lateinit var campgroundAdapter: CampgroundAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        campgroundAdapter = CampgroundAdapter(campgrounds)
        binding.campgroundRecyclerView.adapter = campgroundAdapter
        binding.campgroundRecyclerView.layoutManager = LinearLayoutManager(this)

        // Step 7: Load cached items from database
        lifecycleScope.launch {
            (application as CampgroundApplication).db.campgroundDao().getAll().collect { databaseList ->
                val mappedList = databaseList.map { entity ->
                    Campground(
                        entity.name,
                        entity.description,
                        entity.latLong,
                        listOf(CampgroundImage(entity.imageUrl, null))
                    )
                }
                campgrounds.clear()
                campgrounds.addAll(mappedList)
                campgroundAdapter.notifyDataSetChanged()
            }
        }

        fetchCampgrounds()
    }

    private fun fetchCampgrounds() {
        val client = OkHttpClient()
        // Note: Using a public API key for the lab purpose if apikey.properties is empty
        val url = "https://developer.nps.gov/api/v1/campgrounds?limit=20&api_key=DEMO_KEY"
        val request = Request.Builder().url(url).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("MainActivity", "Failed to fetch campgrounds", e)
            }

            override fun onResponse(call: Call, response: Response) {
                // Use response.use to ensure the body is closed
                response.use { resp ->
                    val bodyString = resp.body()?.string()
                    if (bodyString != null) {
                        try {
                            val parsedJson = Gson().fromJson(bodyString, CampgroundResponse::class.java)
                            
                            // Step 5 & 6: Update database with fresh data
                            parsedJson.data?.let { list ->
                                lifecycleScope.launch(IO) {
                                    (application as CampgroundApplication).db.campgroundDao().deleteAll()
                                    (application as CampgroundApplication).db.campgroundDao().insertAll(list.map {
                                        CampgroundEntity(
                                            name = it.name,
                                            description = it.description,
                                            latLong = it.latLong,
                                            imageUrl = it.imageUrl
                                        )
                                    })
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("MainActivity", "Error parsing JSON", e)
                        }
                    }
                }
            }
        })
    }
}
