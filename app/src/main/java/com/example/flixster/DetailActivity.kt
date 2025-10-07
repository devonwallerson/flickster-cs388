package com.example.flixster

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.codepath.asynchttpclient.AsyncHttpClient
import com.codepath.asynchttpclient.callback.JsonHttpResponseHandler
import okhttp3.Headers

private const val TAG = "DetailActivity"

class DetailActivity : AppCompatActivity() {

    private lateinit var movieTitleTv: TextView
    private lateinit var movieOverviewTv: TextView
    private lateinit var moviePosterIv: ImageView
    private lateinit var ratingBar: RatingBar
    private lateinit var releaseDateTv: TextView
    private lateinit var runtimeTv: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        movieTitleTv = findViewById(R.id.movieTitleTv)
        movieOverviewTv = findViewById(R.id.movieOverviewTv)
        moviePosterIv = findViewById(R.id.moviePosterIv)
        ratingBar = findViewById(R.id.ratingBar)
        releaseDateTv = findViewById(R.id.releaseDateTv)
        runtimeTv = findViewById(R.id.runtimeTv)

        val movie = intent.getParcelableExtra<Movie>("MOVIE_EXTRA")
        if (movie != null) {
            movieTitleTv.text = movie.title
            movieOverviewTv.text = movie.overview

            Glide.with(this)
                .load(movie.posterImageUrl)
                .into(moviePosterIv)

            val client = AsyncHttpClient()
            val url = "https://api.themoviedb.org/3/movie/${movie.movieId}?api_key=a07e22bc18f5cb106bfe4cc1f83ad8ed"
            client.get(url, object : JsonHttpResponseHandler() {
                override fun onSuccess(statusCode: Int, headers: Headers?, json: JSON) {
                    Log.d(TAG, "onSuccess")
                    val voteAverage = json.jsonObject.getDouble("vote_average")
                    ratingBar.rating = (voteAverage / 2).toFloat()

                    releaseDateTv.text = "Release Date: ${json.jsonObject.getString("release_date")}"
                    runtimeTv.text = "Runtime: ${json.jsonObject.getInt("runtime")} min"
                }

                override fun onFailure(statusCode: Int, headers: Headers?, response: String?, throwable: Throwable?) {
                    Log.d(TAG, "onFailure $statusCode")
                }
            })
        }
    }
}
