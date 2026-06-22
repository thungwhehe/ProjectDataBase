package model;

import java.math.BigDecimal;

public class Phong {
    private String maPhong;
    private String maToa;
    private int soTang;
    private String loaiPhong;
    private int soGiuongToiDa;
    private int soGiuongHienTai;
    private BigDecimal giaThue;
    private String tinhTrang;

    // Constructors
    public Phong() {}

    // Getters and Setters
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getMaToa() { return maToa; }
    public void setMaToa(String maToa) { this.maToa = maToa; }

    public int getSoTang() { return soTang; }
    public void setSoTang(int soTang) { this.soTang = soTang; }

    public String getLoaiPhong() { return loaiPhong; }
    public void setLoaiPhong(String loaiPhong) { this.loaiPhong = loaiPhong; }

    public int getSoGiuongToiDa() { return soGiuongToiDa; }
    public void setSoGiuongToiDa(int soGiuongToiDa) { this.soGiuongToiDa = soGiuongToiDa; }

    public int getSoGiuongHienTai() { return soGiuongHienTai; }
    public void setSoGiuongHienTai(int soGiuongHienTai) { this.soGiuongHienTai = soGiuongHienTai; }

    public BigDecimal getGiaThue() { return giaThue; }
    public void setGiaThue(BigDecimal giaThue) { this.giaThue = giaThue; }

    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }

    @Override
    public String toString() {
        return maPhong;
    }
}
