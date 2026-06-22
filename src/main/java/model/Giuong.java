package model;

public class Giuong {
    private String maGiuong;
    private String maPhong;
    private String trangThai;

    // Constructors
    public Giuong() {}

    // Getters and Setters
    public String getMaGiuong() { return maGiuong; }
    public void setMaGiuong(String maGiuong) { this.maGiuong = maGiuong; }

    public String getMaPhong() { return maPhong; }
    public void setMaPhong(String maPhong) { this.maPhong = maPhong; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return maGiuong + " (" + trangThai + ")";
    }
}
