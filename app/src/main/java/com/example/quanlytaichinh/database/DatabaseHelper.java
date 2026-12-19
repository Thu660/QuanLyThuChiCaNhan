package com.example.quanlytaichinh.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.quanlytaichinh.models.User;
import com.example.quanlytaichinh.utils.SecurityUtil;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/*
 * Lớp quản lý CSDL SQLite cho cả nhóm.
 * - TV1 viết phần tạo bảng + các hàm về NGUOI_DUNG (đăng ký, đăng nhập, cập nhật).
 * - TV2 thêm các hàm CRUD cho GIAO_DICH / DANH_MUC vào lớp này.
 * - TV3 thêm các hàm thống kê, nhắc nhở (NHAC_NHO) vào lớp này.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "quanlytaichinh.db";
    private static final int DB_VERSION = 1;

    // ===== Tên bảng và cột =====
    public static final String TB_NGUOI_DUNG = "NGUOI_DUNG";
    public static final String TB_DANH_MUC = "DANH_MUC";
    public static final String TB_GIAO_DICH = "GIAO_DICH";
    public static final String TB_NHAC_NHO = "NHAC_NHO";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Bảng NGUOI_DUNG
        db.execSQL("CREATE TABLE " + TB_NGUOI_DUNG + " ("
                + "ma_nguoi_dung INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ten_dang_nhap TEXT NOT NULL UNIQUE, "
                + "mat_khau_ma_hoa TEXT NOT NULL, "
                + "ma_muoi TEXT NOT NULL, "
                + "ho_va_ten TEXT, "
                + "email TEXT UNIQUE, "
                + "so_dien_thoai TEXT UNIQUE, "
                + "ngay_tao TEXT)");

        // Bảng DANH_MUC
        db.execSQL("CREATE TABLE " + TB_DANH_MUC + " ("
                + "ma_danh_muc INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ma_nguoi_dung INTEGER NOT NULL, "
                + "ten_danh_muc TEXT NOT NULL, "
                + "loai_thu_chi TEXT NOT NULL, "
                + "bieu_tuong TEXT, "
                + "mau_sac TEXT, "
                + "mac_dinh INTEGER DEFAULT 0, "
                + "FOREIGN KEY (ma_nguoi_dung) REFERENCES NGUOI_DUNG(ma_nguoi_dung))");

        // Bảng GIAO_DICH
        db.execSQL("CREATE TABLE " + TB_GIAO_DICH + " ("
                + "ma_giao_dich INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ma_nguoi_dung INTEGER NOT NULL, "
                + "ma_danh_muc INTEGER NOT NULL, "
                + "loai_giao_dich TEXT NOT NULL, "   // "THU" hoặc "CHI"
                + "so_tien INTEGER NOT NULL, "
                + "ngay_giao_dich TEXT NOT NULL, "   // định dạng yyyy-MM-dd
                + "ghi_chu TEXT, "
                + "ngay_tao TEXT, "
                + "FOREIGN KEY (ma_nguoi_dung) REFERENCES NGUOI_DUNG(ma_nguoi_dung), "
                + "FOREIGN KEY (ma_danh_muc) REFERENCES DANH_MUC(ma_danh_muc))");

        // Bảng NHAC_NHO
        db.execSQL("CREATE TABLE " + TB_NHAC_NHO + " ("
                + "ma_nhac_nho INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "ma_nguoi_dung INTEGER NOT NULL, "
                + "tieu_de TEXT NOT NULL, "
                + "noi_dung TEXT, "
                + "thoi_gian_nhac TEXT, "
                + "kieu_lap_lai TEXT, "
                + "trang_thai INTEGER DEFAULT 1, "
                + "FOREIGN KEY (ma_nguoi_dung) REFERENCES NGUOI_DUNG(ma_nguoi_dung))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TB_NHAC_NHO);
        db.execSQL("DROP TABLE IF EXISTS " + TB_GIAO_DICH);
        db.execSQL("DROP TABLE IF EXISTS " + TB_DANH_MUC);
        db.execSQL("DROP TABLE IF EXISTS " + TB_NGUOI_DUNG);
        onCreate(db);
    }

    // =====================================================
    //                  PHẦN CỦA TV1: NGƯỜI DÙNG
    // =====================================================

    // Lấy ngày giờ hiện tại dạng chuỗi
    private String layNgayGioHienTai() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
    }

    // Kiểm tra một giá trị đã tồn tại trong cột chưa (dùng để kiểm tra trùng)
    public boolean daTonTai(String cot, String giaTri) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM " + TB_NGUOI_DUNG + " WHERE " + cot + " = ?",
                new String[]{giaTri});
        boolean ketQua = c.getCount() > 0;
        c.close();
        return ketQua;
    }

    // Đăng ký tài khoản. Trả về mã người dùng mới, -1 nếu lỗi
    public long dangKy(String tenDangNhap, String matKhau, String hoVaTen,
                       String email, String soDienThoai) {
        SQLiteDatabase db = this.getWritableDatabase();

        String maMuoi = SecurityUtil.taoMaMuoi();
        String matKhauMaHoa = SecurityUtil.maHoaMatKhau(matKhau, maMuoi);

        ContentValues values = new ContentValues();
        values.put("ten_dang_nhap", tenDangNhap);
        values.put("mat_khau_ma_hoa", matKhauMaHoa);
        values.put("ma_muoi", maMuoi);
        values.put("ho_va_ten", hoVaTen);
        // Cột có UNIQUE nên nếu để trống phải lưu NULL (tránh trùng chuỗi rỗng)
        if (email.isEmpty()) values.putNull("email");
        else values.put("email", email);
        if (soDienThoai.isEmpty()) values.putNull("so_dien_thoai");
        else values.put("so_dien_thoai", soDienThoai);
        values.put("ngay_tao", layNgayGioHienTai());

        long maMoi = db.insert(TB_NGUOI_DUNG, null, values);
        if (maMoi != -1) {
            themDanhMucMacDinh(db, (int) maMoi);
        }
        return maMoi;
    }

    // Tạo sẵn vài danh mục mặc định cho người dùng mới (TV2 sẽ dùng khi thêm giao dịch)
    private void themDanhMucMacDinh(SQLiteDatabase db, int maNguoiDung) {
        String[][] ds = {
                {"Lương", "THU"}, {"Thưởng", "THU"}, {"Bán đồ cũ", "THU"},
                {"Ăn uống", "CHI"}, {"Đi lại", "CHI"}, {"Tiền điện nước", "CHI"},
                {"Mua sắm", "CHI"}, {"Giải trí", "CHI"}
        };
        for (String[] dm : ds) {
            ContentValues v = new ContentValues();
            v.put("ma_nguoi_dung", maNguoiDung);
            v.put("ten_danh_muc", dm[0]);
            v.put("loai_thu_chi", dm[1]);
            v.put("mac_dinh", 1);
            db.insert(TB_DANH_MUC, null, v);
        }
    }

    // Đăng nhập: cho phép nhập tên đăng nhập, email hoặc số điện thoại
    // Trả về User nếu đúng, null nếu sai
    public User dangNhap(String taiKhoan, String matKhau) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TB_NGUOI_DUNG
                        + " WHERE ten_dang_nhap = ? OR email = ? OR so_dien_thoai = ?",
                new String[]{taiKhoan, taiKhoan, taiKhoan});

        User user = null;
        if (c.moveToFirst()) {
            String maMuoi = c.getString(c.getColumnIndexOrThrow("ma_muoi"));
            String matKhauLuu = c.getString(c.getColumnIndexOrThrow("mat_khau_ma_hoa"));
            String matKhauNhap = SecurityUtil.maHoaMatKhau(matKhau, maMuoi);

            if (matKhauLuu.equals(matKhauNhap)) {
                user = docUser(c);
            }
        }
        c.close();
        return user;
    }

    // Đọc 1 dòng Cursor thành đối tượng User
    private User docUser(Cursor c) {
        User u = new User();
        u.setMaNguoiDung(c.getInt(c.getColumnIndexOrThrow("ma_nguoi_dung")));
        u.setTenDangNhap(c.getString(c.getColumnIndexOrThrow("ten_dang_nhap")));
        u.setHoVaTen(c.getString(c.getColumnIndexOrThrow("ho_va_ten")));
        u.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
        u.setSoDienThoai(c.getString(c.getColumnIndexOrThrow("so_dien_thoai")));
        u.setNgayTao(c.getString(c.getColumnIndexOrThrow("ngay_tao")));
        return u;
    }

    // Lấy thông tin người dùng theo mã
    public User layNguoiDung(int maNguoiDung) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT * FROM " + TB_NGUOI_DUNG + " WHERE ma_nguoi_dung = ?",
                new String[]{String.valueOf(maNguoiDung)});
        User user = null;
        if (c.moveToFirst()) {
            user = docUser(c);
        }
        c.close();
        return user;
    }

    // Kiểm tra email/sđt có bị người KHÁC dùng chưa (dùng khi cập nhật thông tin)
    public boolean biNguoiKhacDung(String cot, String giaTri, int maNguoiDung) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT 1 FROM " + TB_NGUOI_DUNG
                        + " WHERE " + cot + " = ? AND ma_nguoi_dung <> ?",
                new String[]{giaTri, String.valueOf(maNguoiDung)});
        boolean ketQua = c.getCount() > 0;
        c.close();
        return ketQua;
    }

    // Cập nhật họ tên, email, số điện thoại
    public boolean capNhatThongTin(int maNguoiDung, String hoVaTen, String email, String soDienThoai) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("ho_va_ten", hoVaTen);
        if (email.isEmpty()) values.putNull("email");
        else values.put("email", email);
        if (soDienThoai.isEmpty()) values.putNull("so_dien_thoai");
        else values.put("so_dien_thoai", soDienThoai);

        int soDong = db.update(TB_NGUOI_DUNG, values, "ma_nguoi_dung = ?",
                new String[]{String.valueOf(maNguoiDung)});
        return soDong > 0;
    }

    // Kiểm tra mật khẩu hiện tại có đúng không
    public boolean kiemTraMatKhau(int maNguoiDung, String matKhau) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT mat_khau_ma_hoa, ma_muoi FROM " + TB_NGUOI_DUNG
                        + " WHERE ma_nguoi_dung = ?",
                new String[]{String.valueOf(maNguoiDung)});
        boolean dung = false;
        if (c.moveToFirst()) {
            String matKhauLuu = c.getString(0);
            String maMuoi = c.getString(1);
            dung = matKhauLuu.equals(SecurityUtil.maHoaMatKhau(matKhau, maMuoi));
        }
        c.close();
        return dung;
    }

    // Đổi mật khẩu (tạo mã muối mới)
    public boolean doiMatKhau(int maNguoiDung, String matKhauMoi) {
        SQLiteDatabase db = this.getWritableDatabase();
        String maMuoiMoi = SecurityUtil.taoMaMuoi();
        ContentValues values = new ContentValues();
        values.put("ma_muoi", maMuoiMoi);
        values.put("mat_khau_ma_hoa", SecurityUtil.maHoaMatKhau(matKhauMoi, maMuoiMoi));
        int soDong = db.update(TB_NGUOI_DUNG, values, "ma_nguoi_dung = ?",
                new String[]{String.valueOf(maNguoiDung)});
        return soDong > 0;
    }

    // =====================================================
    //   Hàm tổng thu / tổng chi cho màn hình trang chủ
    //   (TV2, TV3 có thể dùng lại hoặc viết hàm riêng)
    // =====================================================
    public long tongTheoLoai(int maNguoiDung, String loai) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(so_tien) FROM " + TB_GIAO_DICH
                        + " WHERE ma_nguoi_dung = ? AND loai_giao_dich = ?",
                new String[]{String.valueOf(maNguoiDung), loai});
        long tong = 0;
        if (c.moveToFirst()) {
            tong = c.getLong(0);   // SUM rỗng sẽ trả về 0
        }
        c.close();
        return tong;
    }

    // =====================================================
    //   TODO TV2: viết các hàm thêm/sửa/xóa/tìm kiếm GIAO_DICH ở đây
    //   TODO TV3: viết các hàm thống kê, thêm/sửa/xóa NHAC_NHO ở đây
    // =====================================================
}
