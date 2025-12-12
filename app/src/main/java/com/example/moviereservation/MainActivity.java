package com.example.moviereservation;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    ListView list;
    TextView allMovieTv, likedMovieTv, reservedMovieTv, emptyTv;
    EditText searchEt;
    ImageView searchIv, sortIv;
    ArrayList<Movie> movieList = new ArrayList<>();
    MovieAdapter adapter;
    private MovieStorageManager storageManager;
    private int currentMode = 0; // 0 : all, 1 : liked, 2 : reserved
    private int currentSortType = 0; // 0 : 개봉일, 1 : 평점, 3. 가나다

    private ActivityResultLauncher<Intent> reservationLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        storageManager = new MovieStorageManager(this);

        initializeViews();
        initializeMovies();
        setupAdapter();
        setupListeners();
    }

    private void initializeViews(){
        // 상단 탭 텍스트
        allMovieTv = findViewById(R.id.all_movie_list_tv);
        likedMovieTv = findViewById(R.id.liked_movie_list_tv);
        reservedMovieTv = findViewById(R.id.reserved_movie_list_tv);
        emptyTv = findViewById(R.id.empty_list_tv);

        searchEt = findViewById(R.id.search_field_et);
        searchIv = findViewById(R.id.search_iv);
        sortIv = findViewById(R.id.sort_iv);

        list = findViewById(R.id.movie_list_lv);

        // 초기 상태 설정
        setMenuSelected(allMovieTv);
    }

    private void initializeMovies(){
        movieList.add(new Movie("아바타 - 불과 재", R.drawable.poster_avatar, "0.0", "2025-12-17", "2025.12.17 | 3시간 17분 | SF, 액션, 어드벤처", false, false));
        movieList.add(new Movie("주토피아 2", R.drawable.poster_zootopia, "9.18", "2025-11-26", "2025.11.26 | 1시간 48분 | 애니메이션", false, false));
        movieList.add(new Movie("극장판 주술회전 : 시부야사변 X 사멸회유", R.drawable.poster_jujutsu, "6.39", "2025-12-03", "2025.12.03 | 1시간 27분 | 애니메이션", false, false));
        movieList.add(new Movie("극장판 체인소 맨 - 레제편", R.drawable.poster_chain, "9.26", "2025.09.24", "2025.09.24 | 1시간 40분 | 액션, 애니메이션, 어드벤처", false, false));
        movieList.add(new Movie("위키드 - 포 굿", R.drawable.poster_wicked, "7.51", "2025.11.19", "2025.11.19 | 2시간 17분 | 판타지, 뮤지컬, 어드벤처", false, false));
        movieList.add(new Movie("샤이닝", R.drawable.poster_shinning, "8.44", "2025.12.10", "2025.12.10 | 2시간 25분 | 공포(호러), 미스터리", false, false));
        movieList.add(new Movie("프레디의 피자가게 2", R.drawable.poster_freddy, "8.79", "2025.12.03", "2025.12.03 | 1시간 44분 | 공포(호러), 스릴러", false, false));
        movieList.add(new Movie("더 러닝 맨", R.drawable.poster_runningman, "0.0", "2025.12.10", "2025.12.10 | 2시간 12분 | 액션", false, false));
        movieList.add(new Movie("나우 유 씨 미 3", R.drawable.poster_seeme, "7.75", "2025.11.12","2025.11.12 | 1시간 52분 | 범죄, 액션", false, false));
        movieList.add(new Movie("바늘을 든 소녀", R.drawable.poster_needlegirl, "0.0", "2025.12.10", "2025.12.10 | 2시간 3분 | 드라마", false, false));

        storageManager.loadMovies(movieList);
    }

    private void setupAdapter() {
        reservationLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String reservedTitle = result.getData().getStringExtra("reservedTitle");
                        String reservedDate = result.getData().getStringExtra("reservedDate");
                        String bookingDate = result.getData().getStringExtra("bookingDate");

                        for (Movie movie : movieList) {
                            if (movie.getTitle().equals(reservedTitle)) {
                                movie.setReserved(true);
                                movie.setReservedDate(reservedDate);
                                movie.setBookingDate(bookingDate);
                                break;
                            }
                        }
                        storageManager.saveMovies(movieList);
                        refreshCurrentView();
                    }
                }
        );

        adapter = new MovieAdapter(this, movieList, reservationLauncher, storageManager);
        list.setAdapter(adapter);
        refreshCurrentView();
    }

    private void setupListeners() {
        // 탭 이동
        allMovieTv.setOnClickListener(v -> {
            currentMode = 0;
            setMenuSelected(allMovieTv);
            refreshCurrentView();
        });

        likedMovieTv.setOnClickListener(v -> {
            currentMode = 1;
            setMenuSelected(likedMovieTv);
            refreshCurrentView();
        });

        reservedMovieTv.setOnClickListener(v -> {
            currentMode = 2;
            setMenuSelected(reservedMovieTv);
            refreshCurrentView();
        });

        // 실시간 검색
        searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateMovieListView();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // 검색 버튼 (포커스 이동)
        searchIv.setOnClickListener(v -> {
            if (searchEt.getText().toString().trim().isEmpty()) {
                searchEt.requestFocus();
            } else {
                // 검색어가 있으면 검색어 초기화
                searchEt.setText("");
                searchEt.clearFocus();
            }
        });

        // 정렬 버튼
        sortIv.setOnClickListener(v -> showSortDialog());
    }

    private void showSortDialog() {
        String[] options = {"개봉일순 (최신순)", "평점순 (높은순)", "가나다순"};

        new AlertDialog.Builder(this)
                .setTitle("정렬 기준 선택")
                .setSingleChoiceItems(options, currentSortType, (dialog, which) -> {
                    currentSortType = which;
                    sortAndRefresh();
                    dialog.dismiss();
                })
                .setNegativeButton("취소", null)
                .show();
    }

    private void updateMovieListView() {
        filterAndSort();
    }
    private void sortAndRefresh() {
        filterAndSort();
    }

    private void filterAndSort(){
        String keyword = searchEt.getText().toString().trim().toLowerCase();
        ArrayList<Movie> filtered = new ArrayList<>();

        for (Movie m : movieList) {
            // 현재 모드 필터링
            boolean passes = (currentMode==0) || (currentMode==1 && m.isLiked()) || (currentMode==2 && m.isReserved());
            if(!passes) continue;
            if(keyword.isEmpty() || m.getTitle().toLowerCase().contains(keyword) || m.getDetail().toLowerCase().contains(keyword))
                filtered.add(m);
        }
        switch(currentSortType){
            case 0: filtered.sort((a,b)->b.getReleaseDate().compareTo(a.getReleaseDate())); break;
            case 1: filtered.sort((a,b)->{
                float diff = Float.parseFloat(b.getRating()) - Float.parseFloat(a.getRating());
                return diff!=0 ? (diff>0?1:-1) : a.getTitle().compareTo(b.getTitle());
            }); break;
            case 2: filtered.sort((a,b)->a.getTitle().compareTo(b.getTitle())); break;
        }

        list.setVisibility(filtered.isEmpty()? View.GONE:View.VISIBLE);
        emptyTv.setVisibility(filtered.isEmpty()? View.VISIBLE:View.GONE);
        if(filtered.isEmpty()){
            String msg = "표시할 영화가 없습니다";
            if(!keyword.isEmpty()) msg="검색 결과가 없습니다";
            else if(currentMode==1) msg="찜한 영화가 없습니다";
            else if(currentMode==2) msg="예매한 영화가 없습니다";
            emptyTv.setText(msg);
        }

        adapter.updateMovieList(filtered);
    }

    private void refreshCurrentView() {
        updateMovieListView();
    }

    private void setMenuSelected(TextView selected) {
        // 모든 메뉴 기본값
        allMovieTv.setBackgroundResource(R.drawable.menu_default_pill);
        likedMovieTv.setBackgroundResource(R.drawable.menu_default_pill);
        reservedMovieTv.setBackgroundResource(R.drawable.menu_default_pill);

        allMovieTv.setTextColor(getColor(R.color.menu_default));
        likedMovieTv.setTextColor(getColor(R.color.menu_default));
        reservedMovieTv.setTextColor(getColor(R.color.menu_default));

        // 선택된 메뉴 강조
        selected.setBackgroundResource(R.drawable.menu_selected_pill);
        selected.setTextColor(getColor(R.color.white));
    }
}