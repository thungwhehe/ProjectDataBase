package model;

public class ThietBi {
    private int maThietBi;
    private String maPhong;
    private String tenThietBi;
    private String tinhTrang;

    // Constructors
    public ThietBi() {}

    // Getters and Setters
    public int getMaThietBi() { return maThietBi; }
    public void setMaThietBi(int maThietBi) { this.maThietBi = maThietBi; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTenThietBi() { return tenThietBi; }
    public void setTenThietBi(String tenThietBi) { this.tenThietBi = tenThietBi; }

    public String getTinhTrang() { return tinhTrang; }
    public void setTinhTrang(String tinhTrang) { this.tinhTrang = tinhTrang; }
}
