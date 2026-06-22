package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HoaDon {
    private int maHoaDon;
    private String maPhong;
    private LocalDate thangNam;
    private int chiSoDienCu;
    private int chiSoDienMoi;
    private int chiSoNuocCu;
    private int chiSoNuocMoi;
    private BigDecimal donGiaDien;
    private BigDecimal donGiaNuoc;
    private BigDecimal tienPhong;
    private BigDecimal tongTien;
    private String trangThaiThanhToan;
    private String hinhThucThanhToan;
    private LocalDate ngayThanhToan;

    // Constructors
    public HoaDon() {}

    // Getters and Setters
    public int getMaHoaDon() { return maHoaDon; }
    public void setMaHoaDon(int maHoaDon) { this.maHoaDon = maHoaDon; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public LocalDate getThangNam() { return thangNam; }
    public void setThangNam(LocalDate thangNam) { this.thangNam = thangNam; }

    public int getChiSoDienCu() { return chiSoDienCu; }
    public void setChiSoDienCu(int chiSoDienCu) { this.chiSoDienCu = chiSoDienCu; }

    public int getChiSoDienMoi() { return chiSoDienMoi; }
    public void setChiSoDienMoi(int chiSoDienMoi) { this.chiSoDienMoi = chiSoDienMoi; }

    public int getChiSoNuocCu() { return chiSoNuocCu; }
    public void setChiSoNuocCu(int chiSoNuocCu) { this.chiSoNuocCu = chiSoNuocCu; }

    public int getChiSoNuocMoi() { return chiSoNuocMoi; }
    public void setChiSoNuocMoi(int chiSoNuocMoi) { this.chiSoNuocMoi = chiSoNuocMoi; }

    public BigDecimal getDonGiaDien() { return donGiaDien; }
    public void setDonGiaDien(BigDecimal donGiaDien) { this.donGiaDien = donGiaDien; }

    public BigDecimal getDonGiaNuoc() { return donGiaNuoc; }
    public void setDonGiaNuoc(BigDecimal donGiaNuoc) { this.donGiaNuoc = donGiaNuoc; }

    public BigDecimal getTienPhong() { return tienPhong; }
    public void setTienPhong(BigDecimal tienPhong) { this.tienPhong = tienPhong; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public String getTrangThaiThanhToan() { return trangThaiThanhToan; }
    public void setTrangThaiThanhToan(String trangThaiThanhToan) { this.trangThaiThanhToan = trangThaiThanhToan; }

    public String getHinhThucThanhToan() { return hinhThucThanhToan; }
    public void setHinhThucThanhToan(String hinhThucThanhToan) { this.hinhThucThanhToan = hinhThucThanhToan; }

    public LocalDate getNgayThanhToan() { return ngayThanhToan; }
    public void setNgayThanhToan(LocalDate ngayThanhToan) { this.ngayThanhToan = ngayThanhToan; }
}
