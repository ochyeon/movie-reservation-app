package com.example.moviereservation;

public class Movie {
    String title;
    int poster;
    String rating; // 평점(10점 만점)
    private String releaseDate; // 정렬용 날짜 (YYYY-MM-DD)
    String detail; // 개봉일, 런타임, 장르
    boolean isLiked; // 찜
    boolean isReserved; // 예약
    String reservedDate;
    String bookingDate;

    public Movie(String title, int poster, String rating, String releaseDate, String detail, Boolean isLiked, Boolean isReserved){
        this.title = title;
        this.poster = poster;
        this.rating = rating;
        this.releaseDate = releaseDate;
        this.detail = detail;
        this.isLiked = isLiked;
        this.isReserved = isReserved;
    }

    // Getter
    public String getTitle(){return title;}
    public int getPoster(){return poster;}
    public String getRating(){return rating;}
    public String getReleaseDate(){return releaseDate;}
    public String getDetail(){return detail;}
    public boolean isLiked(){return isLiked;}
    public boolean isReserved(){return isReserved;}
    public String getReservedDate(){return reservedDate;}
    public String getBookingDate(){return bookingDate;}


    // Setter
    public void setTitle(String title){this.title = title;}
    public void setPoster(int poster){this.poster = poster;}
    public void setRating(String rating){this.rating = rating;}
    public void setReleaseDate(String releaseDate){this.releaseDate = releaseDate;}
    public void setDetail(String detail){this.detail = detail;}
    public void setLiked(boolean liked){isLiked = liked;}
    public void setReserved(boolean reserved){isReserved = reserved;}
    public void setReservedDate(String reservedDate){this.reservedDate = reservedDate;}
    public void setBookingDate(String bookingDate){this.bookingDate = bookingDate;}

    public void toggleLike(){
        this.isLiked = !this.isLiked;
    }
}
