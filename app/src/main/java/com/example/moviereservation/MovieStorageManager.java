package com.example.moviereservation;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;

public class MovieStorageManager {
    private static final String PREF_NAME = "MoviePreferences";
    private static final String KEY_MOVIES = "movies";

    private SharedPreferences preferences;
    private Gson gson;

    public MovieStorageManager(Context context){
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void saveMovies(ArrayList<Movie> movieList){
        ArrayList<MovieData> dataList = new ArrayList<>();
        for (Movie movie : movieList) {
            dataList.add(new MovieData(
                    movie.getTitle(),
                    movie.isLiked(),
                    movie.isReserved(),
                    movie.getReservedDate(),
                    movie.getBookingDate()
            ));
        }
        preferences.edit().putString(KEY_MOVIES, gson.toJson(dataList)).apply();
    }

    public void loadMovies(ArrayList<Movie> movieList) {
        String json = preferences.getString(KEY_MOVIES, null);

        if (json != null) {
            Type type = new TypeToken<ArrayList<MovieData>>(){}.getType();
            ArrayList<MovieData> dataList = gson.fromJson(json, type);

            // 저장된 데이터를 영화 리스트에 적용
            for (MovieData data : dataList) {
                for (Movie movie : movieList) {
                    if (movie.getTitle().equals(data.title)) {
                        movie.setLiked(data.isLiked);
                        movie.setReserved(data.isReserved);
                        movie.setReservedDate(data.reservedDate);
                        movie.setBookingDate(data.bookingDate);
                        break;
                    }
                }
            }
        }
    }

    public void clearAllData() {
        preferences.edit().clear().apply();
    }

    private static class MovieData {
        String title;
        boolean isLiked;
        boolean isReserved;
        String reservedDate;
        String bookingDate;

        MovieData(String title, boolean isLiked, boolean isReserved,
                  String reservedDate, String bookingDate) {
            this.title = title;
            this.isLiked = isLiked;
            this.isReserved = isReserved;
            this.reservedDate = reservedDate;
            this.bookingDate = bookingDate;
        }
    }
}
