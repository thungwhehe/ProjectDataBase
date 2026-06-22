package model;

public class SinhVien {
    private String mssv;
    private String ho;
    private String ten;
    private String tenDem;
    private String gioiTinh;
    private String queQuan;
    private String dienUuTien;
    private String maPhong; // Thêm mới
    private String tenToa;  // Thêm mới

    // Constructors
    public SinhVien() {}

    // Getters and Setters
    public String getMssv() { return mssv; }
    public void setMssv(String mssv) { this.mssv = mssv; }

    public String getHo() { return ho; }
    public void setHo(String ho) { this.ho = ho; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public String getTenDem() { return tenDem; }
    public void setTenDem(String tenDem) { this.tenDem = tenDem; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getQueQuan() { return queQuan; }
    public void setQueQuan(String queQuan) { this.queQuan = queQuan; }

    public String getDienUuTien() { return dienUuTien; }
    public void setDienUuTien(String dienUuTien) { this.dienUuTien = dienUuTien; }
    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTenToa() { return tenToa; }
    public void setTenToa(String tenToa) { this.tenToa = tenToa; }
    public String getHoTen() {
        return ho + " " + (tenDem != null ? tenDem + " " : "") + ten;
    }

    @Override
    public String toString() {
        return mssv + " - " + getHoTen();
    }
}
