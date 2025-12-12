package com.example.moviereservation;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ReservationActivity extends AppCompatActivity {

    private TextView yearTv, monthTv, dayTv, selectDateTv;
    private int selectedYear, selectedMonth, selectedDay;
    private ImageView posterIv, returnBtn;
    private Button reserveBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        initializeViews();
        setupDefaultDate();
        setupDatePicker();
        setupReserveButton();

        returnBtn = findViewById(R.id.return_btn);
        returnBtn.setOnClickListener(v -> finish());
    }

    private void initializeViews(){
        yearTv = findViewById(R.id.reserve_year_tv);
        monthTv = findViewById(R.id.reserve_month_tv);
        dayTv = findViewById(R.id.reserve_day_tv);
        posterIv = findViewById(R.id.reserve_poster_iv);
        selectDateTv = findViewById(R.id.select_date_tv);
        reserveBtn = findViewById(R.id.reserve_btn);

        posterIv.setImageResource(getIntent().getIntExtra("poster", 0));
    }

    private void setupDefaultDate(){
        // 기본값 = 오늘 날짜
        Calendar calendar = Calendar.getInstance();

        selectedYear = calendar.get(Calendar.YEAR);
        selectedMonth = calendar.get(Calendar.MONTH) + 1;
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH);

        yearTv.setText(String.valueOf(selectedYear));
        monthTv.setText(String.valueOf(selectedMonth));
        dayTv.setText(String.valueOf(selectedDay));

        updateDateDisplay();
    }


    // 달력 아이콘 or 날짜 텍스트 클릭 시 동작
    private void setupDatePicker(){
        selectDateTv.setOnClickListener(v -> showDatePickerDialog());

        yearTv.setOnClickListener(v -> showDatePickerDialog());
        monthTv.setOnClickListener(v -> showDatePickerDialog());
        dayTv.setOnClickListener(v -> showDatePickerDialog());
    }

    private void showDatePickerDialog(){
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selectedYear = year;
                        selectedMonth = month + 1;
                        selectedDay = dayOfMonth;

                        updateDateDisplay();
                    }
                }, selectedYear, selectedMonth - 1, selectedDay
        );

        // 오늘보다 전 날짜는 선택 불가
        Calendar minDate = Calendar.getInstance();
        datePickerDialog.getDatePicker().setMinDate(minDate.getTimeInMillis());

        // 최대 날짜 : 한 달
        Calendar maxDate = Calendar.getInstance();
        maxDate.add(Calendar.MONTH, 1);
        datePickerDialog.getDatePicker().setMaxDate(maxDate.getTimeInMillis());

        datePickerDialog.show();
    }

    private void updateDateDisplay(){
        yearTv.setText(String.valueOf(selectedYear));
        monthTv.setText(String.valueOf(selectedMonth));
        dayTv.setText(String.valueOf(selectedDay));
    }

    private void setupReserveButton(){
        reserveBtn.setOnClickListener(v -> {
            // 중복 클릭 방지
            reserveBtn.setEnabled(false);

            String movieDate = selectedYear + "년 " + selectedMonth + "월 " + selectedDay + "일";
            String movieTitle = getIntent().getStringExtra("title");
            Calendar today = Calendar.getInstance();

            // YYYY-MM-DD 형식으로 날짜 저장
            String reservedDateFormat = String.format("%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay);
            String bookingDateFormat = String.format("%04d-%02d-%02d", today.get(Calendar.YEAR), today.get(Calendar.MONTH) + 1, today.get(Calendar.DAY_OF_MONTH));

            new androidx.appcompat.app.AlertDialog.Builder(ReservationActivity.this)
                    .setTitle("\"" + movieTitle + "\"" + " 예매가 완료되었습니다!")
                    .setMessage("예매 날짜 : " + movieDate)
                    .setPositiveButton("확인", (dialog, which) -> {
                        dialog.dismiss();

                        Intent resultIntent = new Intent();
                        resultIntent.putExtra("reservedTitle", movieTitle);
                        resultIntent.putExtra("reservedDate", reservedDateFormat);
                        resultIntent.putExtra("bookingDate", bookingDateFormat);
                        setResult(RESULT_OK, resultIntent);

                        finish();
                    })
                    .setCancelable(false)
                    .show();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}
