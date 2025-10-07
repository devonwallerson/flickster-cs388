package com.example.flixster

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import okhttp3.Headers

private const val TAG = "MainActivity"
private const val UPCOMING_URL = "https://api.themoviedb.org/3/movie/upcoming?api_key=a07e22bc18f5cb106bfe4cc1f83ad8ed"
private const val POPULAR_URL = "https://api.themoviedb.org/3/movie/popular?api_key=a07e22bc18f5cb106bfe4cc1f83ad8ed"

class MainActivity : AppCompatActivity() {

    private val upcomingMovies = mutableListOf<Movie>()
    private val popularMovies = mutableListOf<Movie>()
    private lateinit var upcomingMoviesRv: RecyclerView
    private lateinit var popularMoviesRv: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        upcomingMoviesRv = findViewById(R.id.upcomingMoviesRv)
        popularMoviesRv = findViewById(R.id.popularMoviesRv)

        val upcomingMovieAdapter = MovieAdapter(this, upcomingMovies)
        val popularMovieAdapter = MovieAdapter(this, popularMovies)

        upcomingMoviesRv.adapter = upcomingMovieAdapter
        upcomingMoviesRv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        popularMoviesRv.adapter = popularMovieAdapter
        popularMoviesRv.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)

        val client = AsyncHttpClient()
        client.get(UPCOMING_URL, object : JsonHttpResponseHandler() {
            override fun onFailure(
                statusCode: Int,
                headers: Headers?,
                response: String?,
                throwable: Throwable?
            ) {
                Log.e(TAG, "Upcoming movies onFailure $statusCode")
            }

            override fun onSuccess(statusCode: Int, headers: Headers?, json: JSON) {
                Log.i(TAG, "Upcoming movies onSuccess: JSON data $json")
                try {
                    val movieJsonArray = json.jsonObject.getJSONArray("results")
                    upcomingMovies.addAll(Movie.fromJsonArray(movieJsonArray))
                    upcomingMovieAdapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Log.e(TAG, "JSON Exception", e)
                }
            }
        })

        client.get(POPULAR_URL, object : JsonHttpResponseHandler() {
            override fun onFailure(
                statusCode: Int,
                headers: Headers?,
                response: String?,
                throwable: Throwable?
            ) {
                Log.e(TAG, "Popular movies onFailure $statusCode")
            }

            override fun onSuccess(statusCode: Int, headers: Headers?, json: JSON) {
                Log.i(TAG, "Popular movies onSuccess: JSON data $json")
                try {
                    val movieJsonArray = json.jsonObject.getJSONArray("results")
                    popularMovies.addAll(Movie.fromJsonArray(movieJsonArray))
                    popularMovieAdapter.notifyDataSetChanged()
                } catch (e: Exception) {
                    Log.e(TAG, "JSON Exception", e)
                }
            }
        })
    }
}
