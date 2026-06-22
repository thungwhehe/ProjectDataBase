package model;

public class ToaNha {
    private String maToa;
    private String tenToa;
    private int soTang;
    private int soPhong;
    private String loaiToa;

    // Constructors
    public ToaNha() {}

    public ToaNha(String maToa, String tenToa, int soTang, String loaiToa) {
        this.maToa = maToa;
        this.tenToa = tenToa;
        this.soTang = soTang;
        this.loaiToa = loaiToa;
    }

    // Getters and Setters
    public String getMaToa() { return maToa; }
    public void setMaToa(String maToa) { this.maToa = maToa; }

    public String getTenToa() { return tenToa; }
    public void setTenToa(String tenToa) { this.tenToa = tenToa; }

    public int getSoTang() { return soTang; }
    public void setSoTang(int soTang) { this.soTang = soTang; }

    public int getSoPhong() { return soPhong; }
    public void setSoPhong(int soPhong) { this.soPhong = soPhong; }

    public String getLoaiToa() { return loaiToa; }
    public void setLoaiToa(String loaiToa) { this.loaiToa = loaiToa; }

    @Override
    public String toString() {
        return maToa + " - " + tenToa;
    }
}
