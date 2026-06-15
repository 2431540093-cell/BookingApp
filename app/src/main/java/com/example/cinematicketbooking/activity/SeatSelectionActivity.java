package com.example.cinematicketbooking.activity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cinematicketbooking.R;
import com.example.cinematicketbooking.adapter.SeatAdapter;
import com.example.cinematicketbooking.database.DatabaseHelper;
import com.example.cinematicketbooking.model.Seat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SeatSelectionActivity extends AppCompatActivity {

    private RecyclerView rvSeats;
    private Button btnConfirmBooking;
    private TextView tvMovieTitle, tvShowTime, tvSelectedSeats, tvTotalPrice;
    private SeatAdapter seatAdapter;
    private List<Seat> seatList;
    private DatabaseHelper dbHelper;

    private int    movieId;
    private String movieTitle;
    private String showTime;

    private static final int SEAT_PRICE_NORMAL = 90000;
    private static final int SEAT_PRICE_VIP    = 120000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        dbHelper   = DatabaseHelper.getInstance(this);
        movieId    = getIntent().getIntExtra("movie_id", -1);
        movieTitle = getIntent().getStringExtra("movie_title");
        showTime   = getIntent().getStringExtra("show_time");

        tvMovieTitle      = findViewById(R.id.tvMovieTitle);
        tvShowTime        = findViewById(R.id.tvShowTime);
        tvSelectedSeats   = findViewById(R.id.tvSelectedSeats);
        tvTotalPrice      = findViewById(R.id.tvTotalPrice);
        rvSeats           = findViewById(R.id.rvSeats);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        if (movieTitle != null) tvMovieTitle.setText(movieTitle);
        if (showTime   != null) tvShowTime.setText(showTime);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        setupSeats();
        btnConfirmBooking.setOnClickListener(v -> showBuyerInfoDialog());
    }

    private void setupSeats() {
        seatList = new ArrayList<>();
        List<String> reservedLabels = (movieId != -1)
                ? dbHelper.getReservedSeats(movieId, showTime)
                : new ArrayList<>();

        for (int i = 0; i < 80; i++) {
            char   row      = (char) ('A' + (i / 10));
            int    col      = (i % 10) + 1;
            String label    = row + (col + "");
            boolean isVip      = (row == 'F' || row == 'G' || row == 'H');
            boolean isReserved = reservedLabels.contains(label);
            seatList.add(new Seat(label, isReserved, isVip));
        }

        rvSeats.setLayoutManager(new GridLayoutManager(this, 10));
        seatAdapter = new SeatAdapter(seatList, this::onSeatSelectionChanged);
        rvSeats.setAdapter(seatAdapter);
    }

    private void onSeatSelectionChanged() {
        List<String> selected = getSelectedLabels();
        int total = calcTotal();

        if (selected.isEmpty()) {
            tvSelectedSeats.setText("Chưa chọn ghế");
            tvTotalPrice.setText("0đ");
            btnConfirmBooking.setEnabled(false);
            btnConfirmBooking.setAlpha(0.5f);
        } else {
            tvSelectedSeats.setText(String.join(", ", selected));
            tvTotalPrice.setText(formatPrice(total));
            btnConfirmBooking.setEnabled(true);
            btnConfirmBooking.setAlpha(1f);
        }
    }

    /** Bước 1: Hiện form nhập thông tin người mua */
    private void showBuyerInfoDialog() {
        List<String> selected = getSelectedLabels();
        if (selected.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất 1 ghế!", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_buyer_info, null);

        TextView tvSummaryTitle    = dialogView.findViewById(R.id.tvSummaryTitle);
        TextView tvSummaryShowTime = dialogView.findViewById(R.id.tvSummaryShowTime);
        TextView tvSummarySeats    = dialogView.findViewById(R.id.tvSummarySeats);
        TextView tvSummaryTotal    = dialogView.findViewById(R.id.tvSummaryTotal);
        EditText etName            = dialogView.findViewById(R.id.etBuyerName);
        EditText etPhone           = dialogView.findViewById(R.id.etBuyerPhone);
        EditText etEmail           = dialogView.findViewById(R.id.etBuyerEmail);
        Button   btnNext           = dialogView.findViewById(R.id.btnNext);

        tvSummaryTitle.setText(movieTitle);
        tvSummaryShowTime.setText(showTime);
        tvSummarySeats.setText(String.join(", ", selected));
        tvSummaryTotal.setText(formatPrice(calcTotal()));

        // Tự động điền thông tin người dùng nếu đã đăng nhập
        SharedPreferences prefs = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
        int userId = prefs.getInt("user_id", -1);
        if (userId != -1) {
            com.example.cinematicketbooking.model.User user = dbHelper.getUserById(userId);
            if (user != null) {
                etName.setText(user.getFullName());
                etPhone.setText(user.getPhone());
                etEmail.setText(user.getEmail());
            }
        }

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.DialogDark)
                .setView(dialogView)
                .create();
        dialog.show();

        btnNext.setOnClickListener(v -> {
            String name  = etName.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String email = etEmail.getText().toString().trim();

            if (TextUtils.isEmpty(name)) {
                etName.setError("Nhập họ tên"); return;
            }
            if (TextUtils.isEmpty(phone) || phone.length() < 9) {
                etPhone.setError("Số điện thoại không hợp lệ"); return;
            }
            if (TextUtils.isEmpty(email) || !email.contains("@")) {
                etEmail.setError("Email không hợp lệ"); return;
            }
            dialog.dismiss();
            showConfirmDialog(name, phone, email, selected);
        });
    }

    /** Bước 2: Dialog xác nhận thông tin vé */
    private void showConfirmDialog(String name, String phone, String email, List<String> selected) {
        // Parse show_time để lấy ngày/giờ/rạp
        // Format mẫu: "T6, 13/06 · 18:30 · IMAX"
        String[] parts   = showTime.split(" · ");
        String   date    = parts.length > 0 ? parts[0] : showTime;
        String   time    = parts.length > 1 ? parts[1] : "";
        String   theater = parts.length > 2 ? parts[2] : "";

        View v = LayoutInflater.from(this).inflate(R.layout.dialog_confirm_booking, null);
        ((TextView) v.findViewById(R.id.tvConfirmMovie)).setText(movieTitle);
        ((TextView) v.findViewById(R.id.tvConfirmDate)).setText(date);
        ((TextView) v.findViewById(R.id.tvConfirmTime)).setText(time);
        ((TextView) v.findViewById(R.id.tvConfirmTheater)).setText("Rạp CinéPlex · " + theater);
        ((TextView) v.findViewById(R.id.tvConfirmSeats)).setText(String.join(", ", selected));
        ((TextView) v.findViewById(R.id.tvConfirmTotal)).setText(formatPrice(calcTotal()));
        ((TextView) v.findViewById(R.id.tvConfirmName)).setText(name);

        Button btnConfirm = v.findViewById(R.id.btnConfirmFinal);

        AlertDialog dialog = new AlertDialog.Builder(this, R.style.DialogDark)
                .setView(v)
                .create();
        dialog.show();

        btnConfirm.setOnClickListener(btn -> {
            dialog.dismiss();
            saveAndGoToPayment(name, phone, email, selected);
        });
    }

    /** Bước 3: Lưu booking → sang PaymentActivity */
    private void saveAndGoToPayment(String name, String phone, String email, List<String> selected) {
        SharedPreferences prefs  = getSharedPreferences("cinema_prefs", MODE_PRIVATE);
        int               userId = prefs.getInt("user_id", -1);

        String seatsStr = String.join(", ", selected);
        int    total    = calcTotal();

        if (movieId != -1) dbHelper.reserveSeats(movieId, showTime, selected);

        long bookingId = dbHelper.saveBooking(
                userId, movieId,
                movieTitle != null ? movieTitle : "Phim",
                seatsStr, showTime,
                new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault()).format(new java.util.Date()),
                total);

        Intent intent = new Intent(this, PaymentActivity.class);
        intent.putExtra("movie_title", movieTitle);
        intent.putExtra("show_time",   showTime);
        intent.putExtra("seats",       seatsStr);
        intent.putExtra("total",       total);
        intent.putExtra("buyer_name",  name);
        intent.putExtra("buyer_phone", phone);
        intent.putExtra("buyer_email", email);
        intent.putExtra("booking_id",  bookingId);
        startActivity(intent);
        finish();
    }

    // ─── helpers ───────────────────────────────────────────
    private List<String> getSelectedLabels() {
        List<String> labels = new ArrayList<>();
        for (Seat s : seatList) { if (s.isSelected()) labels.add(s.getLabel()); }
        return labels;
    }

    private int calcTotal() {
        int total = 0;
        for (Seat s : seatList) {
            if (s.isSelected()) total += s.isVip() ? SEAT_PRICE_VIP : SEAT_PRICE_NORMAL;
        }
        return total;
    }

    private String formatPrice(int price) {
        return String.format(Locale.getDefault(), "%,d", price).replace(",", ".") + "đ";
    }
}