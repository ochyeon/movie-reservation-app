package com.example.moviereservation;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class MovieAdapter extends BaseAdapter {
    Context context;
    ArrayList<Movie> movieList;
    ArrayList<Movie> originalMovieList;
    LayoutInflater inflater;
    ActivityResultLauncher<Intent> reservationLauncher;
    MovieStorageManager storageManager;

    public MovieAdapter(Context context, ArrayList<Movie> movieList, ActivityResultLauncher<Intent> reservationLauncher, MovieStorageManager storageManager){
        this.context = context;
        this.movieList = movieList;
        this.originalMovieList = movieList;
        this.reservationLauncher = reservationLauncher;
        this.storageManager = storageManager;
        this.inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    public void updateMovieList(ArrayList<Movie> newMovieList){
        this.movieList = newMovieList;
        notifyDataSetChanged();
    }

    @Override
    public int getCount(){
        return movieList.size();
    }

    @Override
    public Object getItem(int position){
        return movieList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent){
        ViewHolder holder;

        if(convertView == null){
            convertView = inflater.inflate(R.layout.item_movie, parent, false);

            holder = new ViewHolder();
            holder.posterIv = convertView.findViewById(R.id.movie_poster_iv);
            holder.titleTv = convertView.findViewById(R.id.movie_title_tv);
            holder.ratingTv = convertView.findViewById(R.id.movie_rating_tv);
            holder.detailTv = convertView.findViewById(R.id.movie_detail_tv);
            holder.likeIv = convertView.findViewById(R.id.movie_like_iv);
            holder.reserveBtn = convertView.findViewById(R.id.reservation_btn);

            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Movie movie = movieList.get(position);

        holder.posterIv.setImageResource(movie.getPoster());
        holder.titleTv.setText(movie.getTitle());
        holder.ratingTv.setText(movie.getRating());

        // 예매된 영화 : 예매 정보 표시, default :  기본 상세정보 표시
        if (movie.isReserved() && movie.getReservedDate() != null) {
            String reservationInfo = formatReservationInfo(movie);
            holder.detailTv.setText(reservationInfo);
        } else {
            holder.detailTv.setText(movie.getDetail());
        }

        // 좋아요 버튼 설정
        holder.likeIv.setImageResource(movie.isLiked() ? R.drawable.like_on_ic : R.drawable.like_off_ic);

        holder.reserveBtn.setOnClickListener(null);

        holder.likeIv.setOnClickListener(v -> {
            movie.toggleLike();

            ImageView likeIcon = (ImageView) v;
            likeIcon.setImageResource(movie.isLiked() ? R.drawable.like_on_ic : R.drawable.like_off_ic);

            storageManager.saveMovies(originalMovieList);
        });

        // 예매 버튼
        if(movie.isReserved() && movie.getReservedDate() != null){
            String dDay = calculateDDay(movie.getReservedDate());
            holder.reserveBtn.setText(dDay);
            holder.reserveBtn.setEnabled(false);
        }else{
            holder.reserveBtn.setText("예매하기");
            holder.reserveBtn.setEnabled(true);

            holder.reserveBtn.setOnClickListener(v -> {
                Intent intent = new Intent(context, ReservationActivity.class);
                intent.putExtra("poster", movie.poster);
                intent.putExtra("title", movie.title);

                reservationLauncher.launch(intent);
            });
        }

        return convertView;
    }

    // D-Day 계산
    private String calculateDDay(String reservedDate) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            Date reserved = sdf.parse(reservedDate);

            // 오늘 날짜 (시간 제거)
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);

            // 예약 날짜 (시간 제거)
            Calendar reservedCal = Calendar.getInstance();
            reservedCal.setTime(reserved);
            reservedCal.set(Calendar.HOUR_OF_DAY, 0);
            reservedCal.set(Calendar.MINUTE, 0);
            reservedCal.set(Calendar.SECOND, 0);
            reservedCal.set(Calendar.MILLISECOND, 0);

            // 날짜 차이 계산
            long diffInMillis = reservedCal.getTimeInMillis() - today.getTimeInMillis();
            long daysDiff = TimeUnit.MILLISECONDS.toDays(diffInMillis);

            if (daysDiff == 0) {
                return "D-Day";
            } else if (daysDiff > 0) {
                return "D-" + daysDiff;
            } else {
                return "D+" + Math.abs(daysDiff);
            }

        } catch (ParseException e) {
            e.printStackTrace();
            return "예매완료";
        }
    }
    private String formatReservationInfo(Movie movie) {
        try {
            SimpleDateFormat inputFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy.MM.dd", Locale.getDefault());

            // 예매일 가져오기
            String bookingDate = "알 수 없음";
            if (movie.getBookingDate() != null) {
                Date booking = inputFormat.parse(movie.getBookingDate());
                bookingDate = outputFormat.format(booking);
            }

            // 관람일
            Date reserved = inputFormat.parse(movie.getReservedDate());
            String viewingDate = outputFormat.format(reserved);

            return "예매일: " + bookingDate + " | 관람일: " + viewingDate;

        } catch (ParseException e) {
            e.printStackTrace();
            return "예매 완료";
        }
    }

    static class ViewHolder {
        ImageView posterIv;
        TextView titleTv;
        TextView ratingTv;
        TextView detailTv;
        ImageView likeIv;
        Button reserveBtn;
    }
}
