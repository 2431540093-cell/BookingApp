package com.example.cinematicketbooking.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.cinematicketbooking.model.Booking;
import com.example.cinematicketbooking.model.Movie;
import com.example.cinematicketbooking.model.Showtime;
import com.example.cinematicketbooking.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * DatabaseHelper - Quản lý SQLite database cho app CinéPlex
 * Bảng users         : thông tin tài khoản người dùng
 * Bảng movies        : danh sách phim (đang chiếu & sắp chiếu)
 * Bảng bookings      : lịch sử đặt vé
 * Bảng reserved_seats: ghế đã được đặt theo (movie_id, show_time)
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME    = "cineplex.db";
    private static final int    DATABASE_VERSION = 4; // Tăng version để thêm bảng showtimes

    // ==================== TABLE: users ====================
    public static final String TABLE_USERS       = "users";
    public static final String COL_USER_ID       = "id";
    public static final String COL_USER_EMAIL    = "email";
    public static final String COL_USER_PASSWORD = "password";
    public static final String COL_USER_NAME     = "full_name";
    public static final String COL_USER_PHONE    = "phone";

    // ==================== TABLE: movies ====================
    public static final String TABLE_MOVIES       = "movies";
    public static final String COL_MOVIE_ID       = "id";
    public static final String COL_MOVIE_TITLE    = "title";
    public static final String COL_MOVIE_IMAGE = "image_name"; // Lưu tên file ảnh (không bao gồm đuôi .png/.jpg)
    public static final String COL_MOVIE_GENRE    = "genre";
    public static final String COL_MOVIE_RATING   = "rating";
    public static final String COL_MOVIE_DURATION = "duration";
    public static final String COL_MOVIE_PRICE    = "price";
    public static final String COL_MOVIE_COMING   = "is_coming_soon"; // 0 = đang chiếu, 1 = sắp chiếu
    public static final String COL_MOVIE_DESC     = "description";
    public static final String COL_MOVIE_DIRECTOR = "director";
    public static final String COL_MOVIE_CAST     = "cast_list";

    // ==================== TABLE: bookings ====================
    public static final String TABLE_BOOKINGS       = "bookings";
    public static final String COL_BOOKING_ID       = "id";
    public static final String COL_BOOKING_USER_ID  = "user_id";
    public static final String COL_BOOKING_MOVIE_ID = "movie_id";
    public static final String COL_BOOKING_MOVIE    = "movie_title";
    public static final String COL_BOOKING_SEATS    = "seats";
    public static final String COL_BOOKING_DATE     = "booking_date";
    public static final String COL_BOOKING_SHOWTIME = "show_time";
    public static final String COL_BOOKING_TOTAL    = "total_price";

    // ==================== TABLE: reserved_seats ====================
    public static final String TABLE_RESERVED     = "reserved_seats";
    public static final String COL_RES_ID         = "id";
    public static final String COL_RES_MOVIE_ID   = "movie_id";
    public static final String COL_RES_SHOW_TIME  = "show_time";
    public static final String COL_RES_SEAT_LABEL = "seat_label";

    // ==================== TABLE: showtimes ====================
    public static final String TABLE_SHOWTIMES    = "showtimes";
    public static final String COL_SHOW_ID        = "id";
    public static final String COL_SHOW_MOVIE_ID  = "movie_id";
    public static final String COL_SHOW_TIME      = "time_string";

    // Singleton
    private static DatabaseHelper instance;
    private final Context mContext;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.mContext = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        createTables(db);
        seedData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SHOWTIMES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVED);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOVIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void createTables(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_EMAIL    + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_NAME     + " TEXT, " +
                COL_USER_PHONE    + " TEXT" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_MOVIES + " (" +
                COL_MOVIE_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MOVIE_TITLE    + " TEXT NOT NULL, " +
                COL_MOVIE_GENRE    + " TEXT, " +
                COL_MOVIE_RATING   + " REAL DEFAULT 0, " +
                COL_MOVIE_DURATION + " TEXT, " +
                COL_MOVIE_PRICE    + " TEXT, " +
                COL_MOVIE_COMING   + " INTEGER DEFAULT 0, " +
                COL_MOVIE_DESC     + " TEXT, " +
                COL_MOVIE_DIRECTOR + " TEXT, " +
                COL_MOVIE_CAST     + " TEXT, " +
                COL_MOVIE_IMAGE    + " TEXT" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_BOOKINGS + " (" +
                COL_BOOKING_ID       + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_BOOKING_USER_ID  + " INTEGER NOT NULL, " +
                COL_BOOKING_MOVIE_ID + " INTEGER, " +
                COL_BOOKING_MOVIE    + " TEXT NOT NULL, " +
                COL_BOOKING_SEATS    + " TEXT NOT NULL, " +
                COL_BOOKING_DATE     + " TEXT NOT NULL, " +
                COL_BOOKING_SHOWTIME + " TEXT, " +
                COL_BOOKING_TOTAL    + " INTEGER NOT NULL, " +
                "FOREIGN KEY(" + COL_BOOKING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + ")" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_RESERVED + " (" +
                COL_RES_ID         + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_RES_MOVIE_ID   + " INTEGER NOT NULL, " +
                COL_RES_SHOW_TIME  + " TEXT NOT NULL, " +
                COL_RES_SEAT_LABEL + " TEXT NOT NULL" +
                ")");

        db.execSQL("CREATE TABLE " + TABLE_SHOWTIMES + " (" +
                COL_SHOW_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SHOW_MOVIE_ID  + " INTEGER NOT NULL, " +
                COL_SHOW_TIME      + " TEXT NOT NULL" +
                ")");
    }

    // ==================== SEED DATA ====================
    private void seedData(SQLiteDatabase db) {
        // Tài khoản mẫu
        insertUser(db, "admin@gmail.com",         "123456",    "Admin CinéPlex",        "0901234567");
        insertUser(db, "lengoctrinh@gmail.com",    "12345678",  "Lê Ngọc Trinh",         "0912345678");
        insertUser(db, "gianghi0702@gmail.com",    "1234567",   "Trần Đàm Gia Nghi",     "0923456789");
        insertUser(db, "thanhtruc07@gmail.com",    "123456789", "Phạm Thị Thanh Trúc",   "0986539733");

        // ---- PHIM ĐANG CHIẾU ----
        long m1 = insertMovie(db,
                "Ma Xó", "Tâm Linh, Kinh Dị",
                8.8f, "1g 42p", "100.000đ", false,
                "Các siêu anh hùng Marvel đối mặt với mối đe dọa chưa từng có — Doctor Doom quyết định thay thế thực tại bằng vương quốc Latveria.",
                "Joe Russo, Anthony Russo",
                "Robert Downey Jr., Chris Evans, Scarlett Johansson",
                "poster_maxo");

        long m2 = insertMovie(db,
                "Doraemon: Nobita và lâu đài dưới đáy biển", "Hoạt Hình, Phiêu Lưu",
                8.4f, "1g 41p", "70.000đ", false,
                "Bước vào kì nghỉ hè, Nobita và các bạn tranh cãi chí chóe về địa điểm cắm trại...",
                "Tetsuo Yajima",
                " Wasabi Mizuta, Megumi Oohara, Yumi Kakazu, Subaru Kimura, Tomokazu Seki",
                "poster_doraemon");

        long m3 = insertMovie(db,
                "Siêu quậy Marsupilami", "Hài, Gia Đình, Hoạt Hình",
                7.8f, "1g 39p", "100.000đ", false,
                "Để cứu lấy công việc, David Ticoule chấp nhận vận chuyển một kiện hàng bí ẩn từ Nam Mỹ về Pháp. Anh đưa con trai Léo và vợ cũ Tess đi cùng, vô tình kéo họ vào một phi vụ nguy hiểm mà chính anh cũng chưa kịp hiểu rõ.",
                "Philippe Lacheau",
                "Philippe Lacheau, Jamel Debbouze, Tarek Boudali",
                "poster_sieuquay");

        long m4 = insertMovie(db,
                "Tạm biệt Gohan", "Gia Đình",
                9.2f, "2g 10p", "90.000đ", false,
                "Suốt mười năm đằng đẵng, chú chó hoang lông trắng với chiếc mũi đỏ mang tên 'GOHAN' cứ thế phiêu dạt giữa cuộc đời.",
                "Chayanop Boonprakob - Baz Poonpiriya - Atta Hemwadee",
                "  Yasushi Kitajima, Poe Mamhe Thar, Jinjett Wattanasin, Tontawan Tantivejakul",
                "poster_gohan");

        long m5 = insertMovie(db,
                "Nhà Không Bán", "Tâm Lý, Gia Đình",
                8.0f, "1g 52p", "90.000đ", false,
                "Câu chuyện cảm động về một gia đình ba thế hệ cùng nhau giữ lại ngôi nhà cũ trước sức ép của đô thị hóa.",
                "Nguyễn Quang Dũng",
                "Hồng Ánh, Trấn Thành, NSND Lê Khanh",
                "poster_nhakhongban");

        // ---- PHIM SẮP CHIẾU ----
        insertMovie(db,
                "BTS World Tour Arirang", "Âm Nhạc",
                0f, "3g 20p", "120.000đ", true,
                "Hành trình được tiếp tục. Sau thời gian dài vắng bóng của 7 thành viên.",
                "Gia Nghi",
                "BTS",
                "poster_bts");

        insertMovie(db,
                "Deadpool & Wolverine 2", "Hành Động, Hài",
                0f, "2g 30p", "130.000đ", true,
                "Wade Wilson và Logan tiếp tục cuộc phiêu lưu xuyên đa vũ trụ, lần này đối mặt với phiên bản tối của chính họ.",
                "Shawn Levy",
                "Ryan Reynolds, Hugh Jackman, Emma Corrin",
                "poster_deadpool");

        insertMovie(db,
                "F1: The Movie", "Thể Thao, Hành Động",
                0f, "2g 20p", "130.000đ", true,
                "Câu chuyện về một tay đua F1 huyền thoại trở lại đường đua sau 20 năm để cứu đội đua trẻ đang trên bờ vực sụp đổ.",
                "Joseph Kosinski",
                "Brad Pitt, Damson Idris, Kerry Condon",
                "poster_f1");

        // ---- SEED SUẤT CHIẾU (format: "Ngày · Giờ · Loại") ----
        // Mỗi phim có đủ các suất để hiển thị
        String[] showtimesArr = {
                "T6, 13/06 · 10:00 · IMAX",
                "T6, 13/06 · 13:30 · 2D",
                "T6, 13/06 · 16:00 · IMAX",
                "T6, 13/06 · 18:30 · IMAX",
                "T6, 13/06 · 21:00 · 2D",
                "T7, 14/06 · 09:30 · 2D",
                "T7, 14/06 · 12:00 · IMAX",
                "T7, 14/06 · 15:30 · IMAX",
                "T7, 14/06 · 19:00 · 2D",
                "T7, 14/06 · 21:30 · IMAX",
        };

        long[] movies = {m1, m2, m3, m4, m5};
        for (long mId : movies) {
            for (String st : showtimesArr) {
                insertShowtime(db, mId, st);
            }
        }

        // Seed ghế đặt sẵn cho từng phim + suất chiếu
        seedReservedSeats(db, m1, showtimesArr[3], new String[]{"A1","A3","A5","B2","B4","C7","C8","D1","D9","E3","E5"});
        seedReservedSeats(db, m1, showtimesArr[4], new String[]{"A2","B3","B5","C1","C4","D6","D8","E2","F1","F5"});
        seedReservedSeats(db, m1, showtimesArr[6], new String[]{"A1","B2","C3","D4","E5"});

        seedReservedSeats(db, m2, showtimesArr[3], new String[]{"A4","A6","B1","B7","C2","C9","D3","D5","E4","E8"});
        seedReservedSeats(db, m2, showtimesArr[7], new String[]{"B2","C3","D4","E1"});

        seedReservedSeats(db, m3, showtimesArr[0], new String[]{"B2","B6","C3","C5","D2","D7","E1","E6","E9"});
        seedReservedSeats(db, m3, showtimesArr[5], new String[]{"A1","A2","B3","C4"});

        seedReservedSeats(db, m4, showtimesArr[3], new String[]{"A7","A9","B4","C6","D4","E7","F3","F7"});
        seedReservedSeats(db, m4, showtimesArr[8], new String[]{"A1","B2","C3"});

        seedReservedSeats(db, m5, showtimesArr[3], new String[]{"A2","A8","B3","B9","C4","D3","D8","E5"});
        seedReservedSeats(db, m5, showtimesArr[6], new String[]{"B1","C2","D3","E4"});
    }

    private void insertShowtime(SQLiteDatabase db, long movieId, String time) {
        ContentValues v = new ContentValues();
        v.put(COL_SHOW_MOVIE_ID, movieId);
        v.put(COL_SHOW_TIME, time);
        db.insert(TABLE_SHOWTIMES, null, v);
    }

    private long insertMovie(SQLiteDatabase db, String title, String genre, float rating,
                             String duration, String price, boolean comingSoon,
                             String desc, String director, String cast, String imageName) {
        ContentValues v = new ContentValues();
        v.put(COL_MOVIE_TITLE,    title);
        v.put(COL_MOVIE_GENRE,    genre);
        v.put(COL_MOVIE_RATING,   rating);
        v.put(COL_MOVIE_DURATION, duration);
        v.put(COL_MOVIE_PRICE,    price);
        v.put(COL_MOVIE_COMING,   comingSoon ? 1 : 0);
        v.put(COL_MOVIE_DESC,     desc);
        v.put(COL_MOVIE_DIRECTOR, director);
        v.put(COL_MOVIE_CAST,     cast);
        v.put(COL_MOVIE_IMAGE,    imageName);
        return db.insert(TABLE_MOVIES, null, v);
    }

    private void insertUser(SQLiteDatabase db, String email, String pwd, String name, String phone) {
        ContentValues v = new ContentValues();
        v.put(COL_USER_EMAIL,    email);
        v.put(COL_USER_PASSWORD, pwd);
        v.put(COL_USER_NAME,     name);
        v.put(COL_USER_PHONE,    phone);
        db.insert(TABLE_USERS, null, v);
    }

    private void seedReservedSeats(SQLiteDatabase db, long movieId, String showTime, String[] seats) {
        for (String seat : seats) {
            ContentValues v = new ContentValues();
            v.put(COL_RES_MOVIE_ID,   movieId);
            v.put(COL_RES_SHOW_TIME,  showTime);
            v.put(COL_RES_SEAT_LABEL, seat);
            db.insert(TABLE_RESERVED, null, v);
        }
    }

    // ==================== MOVIE OPERATIONS ====================

    public long addMovie(String title, String genre, float rating, String duration, String price,
                         boolean comingSoon, String desc, String director, String cast, String imageName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_MOVIE_TITLE,    title);
        v.put(COL_MOVIE_GENRE,    genre);
        v.put(COL_MOVIE_RATING,   rating);
        v.put(COL_MOVIE_DURATION, duration);
        v.put(COL_MOVIE_PRICE,    price);
        v.put(COL_MOVIE_COMING,   comingSoon ? 1 : 0);
        v.put(COL_MOVIE_DESC,     desc);
        v.put(COL_MOVIE_DIRECTOR, director);
        v.put(COL_MOVIE_CAST,     cast);
        v.put(COL_MOVIE_IMAGE,    imageName);
        long result = db.insert(TABLE_MOVIES, null, v);
        db.close();
        return result;
    }

    public boolean updateMovie(int id, String title, String genre, float rating, String duration, String price,
                               boolean comingSoon, String desc, String director, String cast, String imageName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_MOVIE_TITLE,    title);
        v.put(COL_MOVIE_GENRE,    genre);
        v.put(COL_MOVIE_RATING,   rating);
        v.put(COL_MOVIE_DURATION, duration);
        v.put(COL_MOVIE_PRICE,    price);
        v.put(COL_MOVIE_COMING,   comingSoon ? 1 : 0);
        v.put(COL_MOVIE_DESC,     desc);
        v.put(COL_MOVIE_DIRECTOR, director);
        v.put(COL_MOVIE_CAST,     cast);
        v.put(COL_MOVIE_IMAGE,    imageName);
        int result = db.update(TABLE_MOVIES, v, COL_MOVIE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public boolean deleteMovie(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_MOVIES, COL_MOVIE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_MOVIES, null, null, null, null, null, COL_MOVIE_ID + " DESC");
        while (c.moveToNext()) {
            movies.add(cursorToMovie(c));
        }
        c.close();
        db.close();
        return movies;
    }

    public List<Movie> getNowShowingMovies() {
        return getMoviesByStatus(0);
    }

    public List<Movie> getComingSoonMovies() {
        return getMoviesByStatus(1);
    }

    private List<Movie> getMoviesByStatus(int comingSoon) {
        List<Movie> movies = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_MOVIES, null,
                COL_MOVIE_COMING + "=?", new String[]{comingSoon + ""},
                null, null, COL_MOVIE_ID + " ASC");
        while (c.moveToNext()) {
            movies.add(cursorToMovie(c));
        }
        c.close();
        db.close();
        return movies;
    }

    public Movie getMovieById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_MOVIES, null,
                COL_MOVIE_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);
        Movie movie = null;
        if (c.moveToFirst()) movie = cursorToMovie(c);
        c.close();
        db.close();
        return movie;
    }

    private Movie cursorToMovie(Cursor c) {
        int    id       = c.getInt(c.getColumnIndexOrThrow(COL_MOVIE_ID));
        String title    = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_TITLE));
        String genre    = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_GENRE));
        float  rating   = c.getFloat(c.getColumnIndexOrThrow(COL_MOVIE_RATING));
        String duration = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_DURATION));
        String price    = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_PRICE));
        boolean coming  = c.getInt(c.getColumnIndexOrThrow(COL_MOVIE_COMING)) == 1;
        String desc     = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_DESC));
        String director = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_DIRECTOR));
        String cast     = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_CAST));
        String imageName = c.getString(c.getColumnIndexOrThrow(COL_MOVIE_IMAGE));

        // Chuyển từ tên file (String) sang Resource ID (int)
        int resId = mContext.getResources().getIdentifier(imageName, "drawable", mContext.getPackageName());
        if (resId == 0) {
            resId = com.example.cinematicketbooking.R.mipmap.ic_launcher;
        }

        return new Movie(id, title, genre, rating, duration, price,
                resId, coming, desc, director, cast);
    }

    // ==================== SEAT & SHOWTIME OPERATIONS ====================

    /**
     * Lấy danh sách suất chiếu của một phim
     */
    public List<String> getShowTimesForMovie(int movieId) {
        List<String> times = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_SHOWTIMES,
                new String[]{COL_SHOW_TIME},
                COL_SHOW_MOVIE_ID + "=?",
                new String[]{String.valueOf(movieId)},
                null, null, COL_SHOW_TIME + " ASC");
        while (c.moveToNext()) {
            times.add(c.getString(0));
        }
        c.close();
        db.close();
        return times;
    }

    public List<Showtime> getShowtimeObjectsForMovie(int movieId) {
        List<Showtime> times = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_SHOWTIMES,
                null,
                COL_SHOW_MOVIE_ID + "=?",
                new String[]{String.valueOf(movieId)},
                null, null, COL_SHOW_TIME + " ASC");
        while (c.moveToNext()) {
            times.add(new Showtime(
                    c.getInt(c.getColumnIndexOrThrow(COL_SHOW_ID)),
                    c.getInt(c.getColumnIndexOrThrow(COL_SHOW_MOVIE_ID)),
                    c.getString(c.getColumnIndexOrThrow(COL_SHOW_TIME))
            ));
        }
        c.close();
        db.close();
        return times;
    }

    public long addShowtime(int movieId, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_SHOW_MOVIE_ID, movieId);
        v.put(COL_SHOW_TIME, time);
        long id = db.insert(TABLE_SHOWTIMES, null, v);
        db.close();
        return id;
    }

    public boolean deleteShowtime(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SHOWTIMES, COL_SHOW_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    /**
     * Lấy danh sách ghế đã đặt của một suất chiếu cụ thể
     */
    public List<String> getReservedSeats(int movieId, String showTime) {
        List<String> reserved = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_RESERVED,
                new String[]{COL_RES_SEAT_LABEL},
                COL_RES_MOVIE_ID + "=? AND " + COL_RES_SHOW_TIME + "=?",
                new String[]{String.valueOf(movieId), showTime},
                null, null, null);
        while (c.moveToNext()) {
            reserved.add(c.getString(0));
        }
        c.close();
        db.close();
        return reserved;
    }

    /**
     * Đặt ghế: lưu vào reserved_seats
     */
    public void reserveSeats(int movieId, String showTime, List<String> seats) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            for (String seat : seats) {
                ContentValues v = new ContentValues();
                v.put(COL_RES_MOVIE_ID,   movieId);
                v.put(COL_RES_SHOW_TIME,  showTime);
                v.put(COL_RES_SEAT_LABEL, seat);
                db.insert(TABLE_RESERVED, null, v);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    // ==================== USER OPERATIONS ====================

    public boolean registerUser(String email, String password, String fullName, String phone) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_USER_EMAIL,    email);
        v.put(COL_USER_PASSWORD, password);
        v.put(COL_USER_NAME,     fullName);
        v.put(COL_USER_PHONE,    phone);
        long result = db.insert(TABLE_USERS, null, v);
        db.close();
        return result != -1;
    }

    public int loginUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);
        int userId = -1;
        if (c.moveToFirst()) userId = c.getInt(0);
        c.close();
        db.close();
        return userId;
    }

    public boolean isEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID},
                COL_USER_EMAIL + "=?", new String[]{email}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    // ==================== BOOKING OPERATIONS ====================

    public long saveBooking(int userId, int movieId, String movieTitle,
                            String seats, String showTime, String bookingDate, int totalPrice) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COL_BOOKING_USER_ID,  userId);
        v.put(COL_BOOKING_MOVIE_ID, movieId);
        v.put(COL_BOOKING_MOVIE,    movieTitle);
        v.put(COL_BOOKING_SEATS,    seats);
        v.put(COL_BOOKING_SHOWTIME, showTime);
        v.put(COL_BOOKING_DATE,     bookingDate);
        v.put(COL_BOOKING_TOTAL,    totalPrice);
        long result = db.insert(TABLE_BOOKINGS, null, v);
        db.close();
        return result;
    }

    /** Backward-compat overload */
    public long saveBooking(int userId, String movieTitle, String seats,
                            String bookingDate, int totalPrice) {
        return saveBooking(userId, -1, movieTitle, seats, "", bookingDate, totalPrice);
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKINGS, null, null, null, null, null, COL_BOOKING_ID + " DESC");
        while (c.moveToNext()) {
            list.add(cursorToBooking(c));
        }
        c.close();
        db.close();
        return list;
    }

    public List<Booking> getBookingsByUserId(int userId) {
        List<Booking> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKINGS, null, COL_BOOKING_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, COL_BOOKING_ID + " DESC");
        while (c.moveToNext()) {
            list.add(cursorToBooking(c));
        }
        c.close();
        db.close();
        return list;
    }

    public Booking getBookingById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKINGS, null, COL_BOOKING_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Booking booking = null;
        if (c.moveToFirst()) booking = cursorToBooking(c);
        c.close();
        db.close();
        return booking;
    }

    private Booking cursorToBooking(Cursor c) {
        return new Booking(
                c.getInt(c.getColumnIndexOrThrow(COL_BOOKING_ID)),
                c.getInt(c.getColumnIndexOrThrow(COL_BOOKING_USER_ID)),
                c.getInt(c.getColumnIndexOrThrow(COL_BOOKING_MOVIE_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_BOOKING_MOVIE)),
                c.getString(c.getColumnIndexOrThrow(COL_BOOKING_SEATS)),
                c.getString(c.getColumnIndexOrThrow(COL_BOOKING_DATE)),
                c.getString(c.getColumnIndexOrThrow(COL_BOOKING_SHOWTIME)),
                c.getInt(c.getColumnIndexOrThrow(COL_BOOKING_TOTAL))
        );
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null, null, null, null, null, COL_USER_ID + " ASC");
        while (c.moveToNext()) {
            list.add(cursorToUser(c));
        }
        c.close();
        db.close();
        return list;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, null, COL_USER_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        User user = null;
        if (c.moveToFirst()) user = cursorToUser(c);
        c.close();
        db.close();
        return user;
    }

    public boolean deleteUser(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_USERS, COL_USER_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    private User cursorToUser(Cursor c) {
        return new User(
                c.getInt(c.getColumnIndexOrThrow(COL_USER_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_USER_EMAIL)),
                c.getString(c.getColumnIndexOrThrow(COL_USER_PASSWORD)),
                c.getString(c.getColumnIndexOrThrow(COL_USER_NAME)),
                c.getString(c.getColumnIndexOrThrow(COL_USER_PHONE))
        );
    }
}