package database;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

public class DatabaseManager {

    private static final String URL = "jdbc:mysql://localhost:3306/ql_ktx";
    private static final String USER = "root";
    private static final String PASSWORD = "290712";

    // Hàm lấy kết nối mới (Sửa lỗi logic đóng connection static)
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ===================== TOA NHA =====================

    public static List<ToaNha> getAllToaNha() {
        List<ToaNha> list = new ArrayList<>();
        String sql = "SELECT * FROM toa_nha ORDER BY ma_toa";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                ToaNha t = new ToaNha();
                t.setMaToa(rs.getString("ma_toa"));
                t.setTenToa(rs.getString("ten_toa"));
                t.setSoTang(rs.getInt("so_tang"));
                t.setSoPhong(rs.getInt("so_phong"));
                t.setLoaiToa(rs.getString("loai_toa"));
                list.add(t);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean insertToaNha(ToaNha t) {
        String sql = "INSERT INTO toa_nha (ma_toa, ten_toa, so_tang, loai_toa) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, t.getMaToa());
            pstmt.setString(2, t.getTenToa());
            pstmt.setInt(3, t.getSoTang());
            pstmt.setString(4, t.getLoaiToa());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateToaNha(ToaNha t) {
        String sql = "UPDATE toa_nha SET ten_toa = ?, so_tang = ?, loai_toa = ? WHERE ma_toa = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, t.getTenToa());
            pstmt.setInt(2, t.getSoTang());
            pstmt.setString(3, t.getLoaiToa());
            pstmt.setString(4, t.getMaToa());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteToaNha(String maToa) {
        String sql = "DELETE FROM toa_nha WHERE ma_toa = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maToa);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== PHONG =====================

    public static List<Phong> getAllPhong() {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT * FROM phong ORDER BY ma_phong";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Phong p = new Phong();
                p.setMaPhong(rs.getString("ma_phong"));
                p.setMaToa(rs.getString("ma_toa"));
                p.setSoTang(rs.getInt("so_tang"));
                p.setLoaiPhong(rs.getString("loai_phong"));
                p.setSoGiuongToiDa(rs.getInt("so_giuong_toi_da"));
                p.setSoGiuongHienTai(rs.getInt("so_giuong_hien_tai"));
                p.setGiaThue(rs.getBigDecimal("gia_thue"));
                p.setTinhTrang(rs.getString("tinh_trang"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Phong> getPhongByToa(String maToa) {
        List<Phong> list = new ArrayList<>();
        String sql = "SELECT * FROM phong WHERE ma_toa = ? ORDER BY ma_phong";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maToa);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Phong p = new Phong();
                p.setMaPhong(rs.getString("ma_phong"));
                p.setMaToa(rs.getString("ma_toa"));
                p.setSoTang(rs.getInt("so_tang"));
                p.setLoaiPhong(rs.getString("loai_phong"));
                p.setSoGiuongToiDa(rs.getInt("so_giuong_toi_da"));
                p.setSoGiuongHienTai(rs.getInt("so_giuong_hien_tai"));
                p.setGiaThue(rs.getBigDecimal("gia_thue"));
                p.setTinhTrang(rs.getString("tinh_trang"));
                list.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean insertPhong(Phong p) {
        String sql = "INSERT INTO phong (ma_phong, ma_toa, so_tang, loai_phong, so_giuong_toi_da, gia_thue) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, p.getMaPhong());
            pstmt.setString(2, p.getMaToa());
            pstmt.setInt(3, p.getSoTang());
            pstmt.setString(4, p.getLoaiPhong());
            pstmt.setInt(5, p.getSoGiuongToiDa());
            pstmt.setBigDecimal(6, p.getGiaThue());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updatePhong(Phong p) {
        String sql = "UPDATE phong SET ma_toa = ?, so_tang = ?, loai_phong = ?, so_giuong_toi_da = ?, gia_thue = ?, tinh_trang = ? WHERE ma_phong = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, p.getMaToa());
            pstmt.setInt(2, p.getSoTang());
            pstmt.setString(3, p.getLoaiPhong());
            pstmt.setInt(4, p.getSoGiuongToiDa());
            pstmt.setBigDecimal(5, p.getGiaThue());
            pstmt.setString(6, p.getTinhTrang());
            pstmt.setString(7, p.getMaPhong());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deletePhong(String maPhong) {
        String sql = "DELETE FROM phong WHERE ma_phong = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maPhong);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== SINH VIEN =====================

    public static List<SinhVien> getAllSinhVien() {
        List<SinhVien> list = new ArrayList<>();
        // SQL mới: Kết nối sv -> hợp đồng -> giường -> phòng -> tòa
        String sql = "SELECT sv.*, p.ma_phong, t.ten_toa " +
                "FROM sinh_vien sv " +
                "LEFT JOIN hop_dong hd ON sv.mssv = hd.mssv AND hd.trang_thai = 'Đang ở' " +
                "LEFT JOIN giuong g ON hd.ma_giuong = g.ma_giuong " +
                "LEFT JOIN phong p ON g.ma_phong = p.ma_phong " +
                "LEFT JOIN toa_nha t ON p.ma_toa = t.ma_toa " +
                "ORDER BY sv.mssv";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                SinhVien sv = new SinhVien();
                sv.setMssv(rs.getString("mssv"));
                sv.setHo(rs.getString("ho"));
                sv.setTen(rs.getString("ten"));
                sv.setTenDem(rs.getString("ten_dem"));
                sv.setGioiTinh(rs.getString("gioi_tinh"));
                sv.setQueQuan(rs.getString("que_quan"));
                sv.setDienUuTien(rs.getString("dien_uu_tien"));

                // Gán thông tin vị trí (nếu có, nếu không sẽ là null)
                sv.setMaPhong(rs.getString("ma_phong"));
                sv.setTenToa(rs.getString("ten_toa"));

                list.add(sv);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static SinhVien getSinhVienByMSSV(String mssv) {
        String sql = "SELECT * FROM sinh_vien WHERE mssv = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mssv);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                SinhVien sv = new SinhVien();
                sv.setMssv(rs.getString("mssv"));
                sv.setHo(rs.getString("ho"));
                sv.setTen(rs.getString("ten"));
                sv.setTenDem(rs.getString("ten_dem"));
                sv.setGioiTinh(rs.getString("gioi_tinh"));
                sv.setQueQuan(rs.getString("que_quan"));
                sv.setDienUuTien(rs.getString("dien_uu_tien"));
                return sv;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean insertSinhVien(SinhVien sv) {
        String sql = "INSERT INTO sinh_vien (mssv, ho, ten, ten_dem, gioi_tinh, que_quan, dien_uu_tien) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sv.getMssv());
            pstmt.setString(2, sv.getHo());
            pstmt.setString(3, sv.getTen());
            pstmt.setString(4, sv.getTenDem());
            pstmt.setString(5, sv.getGioiTinh());
            pstmt.setString(6, sv.getQueQuan());
            pstmt.setString(7, sv.getDienUuTien());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateSinhVien(SinhVien sv) {
        String sql = "UPDATE sinh_vien SET ho = ?, ten = ?, ten_dem = ?, gioi_tinh = ?, que_quan = ?, dien_uu_tien = ? WHERE mssv = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, sv.getHo());
            pstmt.setString(2, sv.getTen());
            pstmt.setString(3, sv.getTenDem());
            pstmt.setString(4, sv.getGioiTinh());
            pstmt.setString(5, sv.getQueQuan());
            pstmt.setString(6, sv.getDienUuTien());
            pstmt.setString(7, sv.getMssv());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteSinhVien(String mssv) {
        String sql = "DELETE FROM sinh_vien WHERE mssv = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mssv);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== GIUONG =====================

    public static List<Giuong> getGiuongByPhong(String maPhong) {
        List<Giuong> list = new ArrayList<>();
        String sql = "SELECT * FROM giuong WHERE ma_phong = ? ORDER BY ma_giuong";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maPhong);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Giuong g = new Giuong();
                g.setMaGiuong(rs.getString("ma_giuong"));
                g.setMaPhong(rs.getString("ma_phong"));
                g.setTrangThai(rs.getString("trang_thai"));
                list.add(g);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Giuong> getGiuongTrong(String maPhong) {
        List<Giuong> list = new ArrayList<>();
        String sql = "SELECT * FROM giuong WHERE ma_phong = ? AND trang_thai = 'Trống' ORDER BY ma_giuong";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maPhong);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Giuong g = new Giuong();
                g.setMaGiuong(rs.getString("ma_giuong"));
                g.setMaPhong(rs.getString("ma_phong"));
                g.setTrangThai(rs.getString("trang_thai"));
                list.add(g);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean insertGiuong(Giuong g) {
        String sql = "INSERT INTO giuong (ma_giuong, ma_phong, trang_thai) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, g.getMaGiuong());
            pstmt.setString(2, g.getMaPhong());
            pstmt.setString(3, g.getTrangThai() != null ? g.getTrangThai() : "Trống");

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== HOP DONG =====================

    public static List<HopDong> getAllHopDong() {
        List<HopDong> list = new ArrayList<>();
        String sql = "SELECT * FROM hop_dong ORDER BY ma_hop_dong DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                HopDong hd = new HopDong();
                hd.setMaHopDong(rs.getInt("ma_hop_dong"));
                hd.setMssv(rs.getString("mssv"));
                hd.setMaGiuong(rs.getString("ma_giuong"));
                hd.setNgayBatDau(rs.getDate("ngay_bat_dau").toLocalDate());
                if (rs.getDate("ngay_ket_thuc") != null) {
                    hd.setNgayKetThuc(rs.getDate("ngay_ket_thuc").toLocalDate());
                }
                hd.setTienCoc(rs.getBigDecimal("tien_coc"));
                hd.setTrangThai(rs.getString("trang_thai"));
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static HopDong getHopDongDangOByMSSV(String mssv) {
        String sql = "SELECT * FROM hop_dong WHERE mssv = ? AND trang_thai = 'Đang ở'";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, mssv);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                HopDong hd = new HopDong();
                hd.setMaHopDong(rs.getInt("ma_hop_dong"));
                hd.setMssv(rs.getString("mssv"));
                hd.setMaGiuong(rs.getString("ma_giuong"));
                hd.setNgayBatDau(rs.getDate("ngay_bat_dau").toLocalDate());
                if (rs.getDate("ngay_ket_thuc") != null) {
                    hd.setNgayKetThuc(rs.getDate("ngay_ket_thuc").toLocalDate());
                }
                hd.setTienCoc(rs.getBigDecimal("tien_coc"));
                hd.setTrangThai(rs.getString("trang_thai"));
                return hd;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean insertHopDong(HopDong hd) {
        // BƯỚC KIỂM TRA: Nếu sinh viên đã có hợp đồng 'Đang ở', không cho tạo mới
        if (getHopDongDangOByMSSV(hd.getMssv()) != null) {
            System.out.println("Lỗi: Sinh viên này đã có giường trong ký túc xá!");
            return false;
        }

        String sql = "INSERT INTO hop_dong (mssv, ma_giuong, ngay_bat_dau, ngay_ket_thuc, tien_coc, trang_thai) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // ... giữ nguyên phần set tham số cũ ...
            pstmt.setString(1, hd.getMssv());
            pstmt.setString(2, hd.getMaGiuong());
            pstmt.setDate(3, Date.valueOf(hd.getNgayBatDau()));
            if (hd.getNgayKetThuc() != null) pstmt.setDate(4, Date.valueOf(hd.getNgayKetThuc()));
            else pstmt.setNull(4, Types.DATE);
            pstmt.setBigDecimal(5, hd.getTienCoc());
            pstmt.setString(6, hd.getTrangThai() != null ? hd.getTrangThai() : "Đang ở");

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateHopDongTrangThai(int maHopDong, String trangThai) {
        String sql = "UPDATE hop_dong SET trang_thai = ? WHERE ma_hop_dong = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, trangThai);
            pstmt.setInt(2, maHopDong);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean isPhongCoNo(String maPhong) {
        // Kiểm tra xem phòng này có hóa đơn nào trạng thái 'Chưa thanh toán' không
        String sql = "SELECT COUNT(*) FROM hoa_don WHERE ma_phong = ? AND trang_thai_thanh_toan = 'Chưa thanh toán'";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, maPhong);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // Nếu số lượng > 0 nghĩa là đang nợ
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    // ===================== HOA DON =====================

    public static List<HoaDon> getAllHoaDon() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM hoa_don ORDER BY thang_nam DESC, ma_hoa_don DESC";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHoaDon(rs.getInt("ma_hoa_don"));
                hd.setMaPhong(rs.getString("ma_phong"));
                hd.setThangNam(rs.getDate("thang_nam").toLocalDate());
                hd.setChiSoDienCu(rs.getInt("chi_so_dien_cu"));
                hd.setChiSoDienMoi(rs.getInt("chi_so_dien_moi"));
                hd.setChiSoNuocCu(rs.getInt("chi_so_nuoc_cu"));
                hd.setChiSoNuocMoi(rs.getInt("chi_so_nuoc_moi"));
                hd.setDonGiaDien(rs.getBigDecimal("don_gia_dien"));
                hd.setDonGiaNuoc(rs.getBigDecimal("don_gia_nuoc"));
                hd.setTienPhong(rs.getBigDecimal("tien_phong"));
                hd.setTongTien(rs.getBigDecimal("tong_tien"));
                hd.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                hd.setHinhThucThanhToan(rs.getString("hinh_thuc_thanh_toan"));
                if (rs.getDate("ngay_thanh_toan") != null) {
                    hd.setNgayThanhToan(rs.getDate("ngay_thanh_toan").toLocalDate());
                }
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<HoaDon> getHoaDonByPhong(String maPhong) {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM hoa_don WHERE ma_phong = ? ORDER BY thang_nam DESC";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maPhong);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                HoaDon hd = new HoaDon();
                hd.setMaHoaDon(rs.getInt("ma_hoa_don"));
                hd.setMaPhong(rs.getString("ma_phong"));
                hd.setThangNam(rs.getDate("thang_nam").toLocalDate());
                hd.setChiSoDienCu(rs.getInt("chi_so_dien_cu"));
                hd.setChiSoDienMoi(rs.getInt("chi_so_dien_moi"));
                hd.setChiSoNuocCu(rs.getInt("chi_so_nuoc_cu"));
                hd.setChiSoNuocMoi(rs.getInt("chi_so_nuoc_moi"));
                hd.setDonGiaDien(rs.getBigDecimal("don_gia_dien"));
                hd.setDonGiaNuoc(rs.getBigDecimal("don_gia_nuoc"));
                hd.setTienPhong(rs.getBigDecimal("tien_phong"));
                hd.setTongTien(rs.getBigDecimal("tong_tien"));
                hd.setTrangThaiThanhToan(rs.getString("trang_thai_thanh_toan"));
                hd.setHinhThucThanhToan(rs.getString("hinh_thuc_thanh_toan"));
                if (rs.getDate("ngay_thanh_toan") != null) {
                    hd.setNgayThanhToan(rs.getDate("ngay_thanh_toan").toLocalDate());
                }
                list.add(hd);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean insertHoaDon(HoaDon hd) {
        String sql = "INSERT INTO hoa_don (ma_phong, thang_nam, chi_so_dien_cu, chi_so_dien_moi, chi_so_nuoc_cu, chi_so_nuoc_moi, tien_phong) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, hd.getMaPhong());
            pstmt.setDate(2, Date.valueOf(hd.getThangNam()));
            pstmt.setInt(3, hd.getChiSoDienCu());
            pstmt.setInt(4, hd.getChiSoDienMoi());
            pstmt.setInt(5, hd.getChiSoNuocCu());
            pstmt.setInt(6, hd.getChiSoNuocMoi());
            pstmt.setBigDecimal(7, hd.getTienPhong());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateHoaDonThanhToan(int maHoaDon, String hinhThuc) {
        String sql = "UPDATE hoa_don SET trang_thai_thanh_toan = 'Đã thanh toán', hinh_thuc_thanh_toan = ?, ngay_thanh_toan = CURRENT_DATE WHERE ma_hoa_don = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, hinhThuc);
            pstmt.setInt(2, maHoaDon);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== THIET BI =====================

    public static List<ThietBi> getThietBiByPhong(String maPhong) {
        List<ThietBi> list = new ArrayList<>();
        String sql = "SELECT * FROM thiet_bi WHERE ma_phong = ? ORDER BY ma_thiet_bi";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, maPhong);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                ThietBi tb = new ThietBi();
                tb.setMaThietBi(rs.getInt("ma_thiet_bi"));
                tb.setMaPhong(rs.getString("ma_phong"));
                tb.setTenThietBi(rs.getString("ten_thiet_bi"));
                tb.setTinhTrang(rs.getString("tinh_trang"));
                list.add(tb);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean insertThietBi(ThietBi tb) {
        String sql = "INSERT INTO thiet_bi (ma_phong, ten_thiet_bi, tinh_trang) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tb.getMaPhong());
            pstmt.setString(2, tb.getTenThietBi());
            pstmt.setString(3, tb.getTinhTrang() != null ? tb.getTinhTrang() : "Tốt");

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean updateThietBi(ThietBi tb) {
        String sql = "UPDATE thiet_bi SET ten_thiet_bi = ?, tinh_trang = ? WHERE ma_thiet_bi = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tb.getTenThietBi());
            pstmt.setString(2, tb.getTinhTrang());
            pstmt.setInt(3, tb.getMaThietBi());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean deleteThietBi(int maThietBi) {
        String sql = "DELETE FROM thiet_bi WHERE ma_thiet_bi = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, maThietBi);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ===================== BAO CAO =====================

    public static List<Object[]> getTyLeLapDay() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM v_ty_le_lap_day";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getString("ma_toa");
                row[1] = rs.getString("ten_toa");
                row[2] = rs.getInt("tong_giuong");
                row[3] = rs.getInt("giuong_da_su_dung");
                row[4] = rs.getInt("giuong_trong");
                row[5] = rs.getBigDecimal("ty_le_lap_day");
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Object[]> getSinhVienNoPhi() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM v_sinh_vien_no_phi";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getString("mssv");
                row[1] = rs.getString("ho_ten");
                row[2] = rs.getString("ma_phong");
                row[3] = rs.getDate("thang_nam");
                row[4] = rs.getBigDecimal("tong_tien");
                row[5] = rs.getInt("so_ngay_qua_han");
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static List<Object[]> getDoanhThuThang() {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT * FROM v_doanh_thu_thang";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Object[] row = new Object[5];
                row[0] = rs.getDate("thang");
                row[1] = rs.getInt("so_hoa_don");
                row[2] = rs.getBigDecimal("da_thu");
                row[3] = rs.getBigDecimal("chua_thu");
                row[4] = rs.getBigDecimal("tong_doanh_thu");
                list.add(row);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // ===================== CHUYEN PHONG =====================

    public static boolean chuyenPhong(String mssv, String maGiuongMoi) {
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Lấy hợp đồng hiện tại để biết đang ở phòng nào
                HopDong hopDongCu = getHopDongDangOByMSSV(mssv);
                if (hopDongCu == null) return false;

                // Lấy mã phòng từ mã giường cũ (Cắt chuỗi B10-101-G1 lấy B10-101)
                String maPhongCu = hopDongCu.getMaGiuong().substring(0, hopDongCu.getMaGiuong().lastIndexOf("-"));

                // 2. KIỂM TRA NỢ: Nếu phòng cũ còn nợ, không cho chuyển
                if (isPhongCoNo(maPhongCu)) {
                    System.out.println("Lỗi: Phòng " + maPhongCu + " vẫn còn hóa đơn chưa thanh toán!");
                    return false;
                }

                // 2. Thanh lý hợp đồng cũ
                String sqlUpdate = "UPDATE hop_dong SET trang_thai = 'Đã thanh lý', ngay_ket_thuc = CURRENT_DATE WHERE ma_hop_dong = ?";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                    pstmt.setInt(1, hopDongCu.getMaHopDong());
                    pstmt.executeUpdate();
                }

                // 3. Tạo hợp đồng mới
                String sqlInsert = "INSERT INTO hop_dong (mssv, ma_giuong, ngay_bat_dau, tien_coc, trang_thai) VALUES (?, ?, CURRENT_DATE, ?, 'Đang ở')";
                try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                    pstmt.setString(1, mssv);
                    pstmt.setString(2, maGiuongMoi);
                    pstmt.setBigDecimal(3, hopDongCu.getTienCoc());
                    pstmt.executeUpdate();
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}