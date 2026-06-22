CREATE DATABASE ql_ktx;
USE ql_ktx;
-- 1. Bảng TOA_NHA
CREATE TABLE toa_nha (
    ma_toa VARCHAR(10) PRIMARY KEY,
    ten_toa VARCHAR(50) NOT NULL,
    so_tang INT NOT NULL,
    so_phong INT DEFAULT 0,
    loai_toa VARCHAR(20) -- 'Nam', 'Nữ', 'Chưa xác định'
) ENGINE=InnoDB;

-- 2. Bảng PHONG
CREATE TABLE phong (
    ma_phong VARCHAR(20) PRIMARY KEY,
    ma_toa VARCHAR(10),
    so_tang INT NOT NULL,
    loai_phong VARCHAR(10), -- 'Nam', 'Nữ', NULL (chưa xác định)
    so_giuong_toi_da INT NOT NULL,
    so_giuong_hien_tai INT DEFAULT 0,
    gia_thue DECIMAL(12, 0) NOT NULL,
    tinh_trang VARCHAR(20) DEFAULT 'Còn trống', -- 'Còn trống', 'Đầy', 'Bảo trì'
    
    -- RÀNG BUỘC KIỂM TRA (Chỉ hoạt động từ MySQL 8.0.16+)
    CONSTRAINT chk_giuong CHECK (so_giuong_hien_tai >= 0 AND so_giuong_hien_tai <= so_giuong_toi_da),
    FOREIGN KEY (ma_toa) REFERENCES toa_nha(ma_toa) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 3. Bảng SINH_VIEN
CREATE TABLE sinh_vien (
    mssv VARCHAR(20) PRIMARY KEY,
    ho VARCHAR(50) NOT NULL,
    ten VARCHAR(30) NOT NULL,
    ten_dem VARCHAR(30),
    gioi_tinh VARCHAR(5) NOT NULL, -- 'Nam', 'Nữ'
    que_quan VARCHAR(100),
    dien_uu_tien VARCHAR(100) -- 'Con thương binh', 'Vùng sâu vùng xa', 'Hộ nghèo', NULL
) ENGINE=InnoDB;

-- 4. Bảng GIUONG (BED)
CREATE TABLE giuong (
    ma_giuong VARCHAR(30) PRIMARY KEY,
    ma_phong VARCHAR(20),
    trang_thai VARCHAR(20) DEFAULT 'Trống', -- 'Trống', 'Đang sử dụng', 'Hỏng'
    FOREIGN KEY (ma_phong) REFERENCES phong(ma_phong) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Bảng HOP_DONG
CREATE TABLE hop_dong (
    ma_hop_dong INT AUTO_INCREMENT PRIMARY KEY,
    mssv VARCHAR(20),
    ma_giuong VARCHAR(30),
    ngay_bat_dau DATE NOT NULL,
    ngay_ket_thuc DATE,
    tien_coc DECIMAL(12, 0) DEFAULT 0,
    trang_thai VARCHAR(20) DEFAULT 'Đang ở', -- 'Đang ở', 'Đã thanh lý', 'Chờ chuyển'
    
    CONSTRAINT chk_ngay_hop_dong CHECK (ngay_ket_thuc IS NULL OR ngay_ket_thuc >= ngay_bat_dau),
    FOREIGN KEY (mssv) REFERENCES sinh_vien(mssv) ON DELETE CASCADE,
    FOREIGN KEY (ma_giuong) REFERENCES giuong(ma_giuong) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Bảng HOA_DON
CREATE TABLE hoa_don (
    ma_hoa_don INT AUTO_INCREMENT PRIMARY KEY,
    ma_phong VARCHAR(20),
    thang_nam DATE NOT NULL,
    chi_so_dien_cu INT DEFAULT 0,
    chi_so_dien_moi INT DEFAULT 0,
    chi_so_nuoc_cu INT DEFAULT 0,
    chi_so_nuoc_moi INT DEFAULT 0,
    don_gia_dien DECIMAL(10, 0) DEFAULT 4000,
    don_gia_nuoc DECIMAL(10, 0) DEFAULT 25000,
    tien_phong DECIMAL(12, 0) DEFAULT 0,
    tong_tien DECIMAL(12, 0) DEFAULT 0,
    trang_thai_thanh_toan VARCHAR(20) DEFAULT 'Chưa thanh toán', -- 'Đã thanh toán', 'Chưa thanh toán'
    hinh_thuc_thanh_toan VARCHAR(20), -- 'Chuyển khoản', 'Tiền mặt'
    ngay_thanh_toan DATE,
    
    CONSTRAINT chk_chi_so_dien CHECK (chi_so_dien_moi >= chi_so_dien_cu),
    CONSTRAINT chk_chi_so_nuoc CHECK (chi_so_nuoc_moi >= chi_so_nuoc_cu),
    FOREIGN KEY (ma_phong) REFERENCES phong(ma_phong) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 7. Bảng THIET_BI (Cơ sở vật chất)
CREATE TABLE thiet_bi (
    ma_thiet_bi INT AUTO_INCREMENT PRIMARY KEY,
    ma_phong VARCHAR(20),
    ten_thiet_bi VARCHAR(100) NOT NULL,
    tinh_trang VARCHAR(20) DEFAULT 'Tốt', -- 'Tốt', 'Hỏng', 'Đang sửa'
    FOREIGN KEY (ma_phong) REFERENCES phong(ma_phong) ON DELETE CASCADE
) ENGINE=InnoDB;


DELIMITER //

-- Trigger 1: Chặn Overbooking & Tự động cập nhật phòng khi tạo Hợp đồng mới
CREATE TRIGGER trg_contract_insert
BEFORE INSERT ON hop_dong
FOR EACH ROW
BEGIN
    DECLARE v_ma_phong VARCHAR(20);
    DECLARE v_trang_thai_giuong VARCHAR(20);
    DECLARE v_so_giuong_hien_tai INT;
    DECLARE v_so_giuong_toi_da INT;
    DECLARE v_gioi_tinh VARCHAR(5);

    SELECT ma_phong, trang_thai INTO v_ma_phong, v_trang_thai_giuong FROM giuong WHERE ma_giuong = NEW.ma_giuong;
    SELECT so_giuong_hien_tai, so_giuong_toi_da INTO v_so_giuong_hien_tai, v_so_giuong_toi_da FROM phong WHERE ma_phong = v_ma_phong;
    SELECT gioi_tinh INTO v_gioi_tinh FROM sinh_vien WHERE mssv = NEW.mssv;

    IF NEW.trang_thai = 'Đang ở' THEN
        IF v_trang_thai_giuong != 'Trống' THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'LOI: Giuong nay dang duoc su dung hoac bi hong!';
        END IF;

        IF v_so_giuong_hien_tai >= v_so_giuong_toi_da THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'LOI: Phong nay da day, khong the them hop dong!';
        END IF;

        UPDATE giuong SET trang_thai = 'Đang sử dụng' WHERE ma_giuong = NEW.ma_giuong;
        UPDATE phong SET so_giuong_hien_tai = so_giuong_hien_tai + 1 WHERE ma_phong = v_ma_phong;
        
        UPDATE phong SET loai_phong = v_gioi_tinh 
        WHERE ma_phong = v_ma_phong AND (loai_phong IS NULL OR loai_phong = '');
        
        IF (v_so_giuong_hien_tai + 1) >= v_so_giuong_toi_da THEN
            UPDATE phong SET tinh_trang = 'Đầy' WHERE ma_phong = v_ma_phong;
        END IF;
    END IF;
END //

-- Trigger 2: Xử lý giải phóng phòng khi thanh lý Hợp đồng
CREATE TRIGGER trg_contract_update
AFTER UPDATE ON hop_dong
FOR EACH ROW
BEGIN
    DECLARE v_ma_phong VARCHAR(20);
    DECLARE v_count INT;

    IF NEW.trang_thai = 'Đã thanh lý' AND OLD.trang_thai = 'Đang ở' THEN
        SELECT ma_phong INTO v_ma_phong FROM giuong WHERE ma_giuong = NEW.ma_giuong;
        
        UPDATE giuong SET trang_thai = 'Trống' WHERE ma_giuong = NEW.ma_giuong;
        UPDATE phong SET so_giuong_hien_tai = so_giuong_hien_tai - 1 WHERE ma_phong = v_ma_phong;
        UPDATE phong SET tinh_trang = 'Còn trống' WHERE ma_phong = v_ma_phong;
        
        SELECT so_giuong_hien_tai INTO v_count FROM phong WHERE ma_phong = v_ma_phong;
        IF v_count = 0 THEN
            UPDATE phong SET loai_phong = NULL WHERE ma_phong = v_ma_phong;
        END IF;
    END IF;
END //

-- Trigger 3: Tự động tính tiền hóa đơn khi INSERT
CREATE TRIGGER trg_calculate_bill_insert
BEFORE INSERT ON hoa_don
FOR EACH ROW
BEGIN
    DECLARE v_gia_thue DECIMAL(12,0);
    IF NEW.tien_phong = 0 OR NEW.tien_phong IS NULL THEN
        SELECT gia_thue INTO v_gia_thue FROM phong WHERE ma_phong = NEW.ma_phong;
        SET NEW.tien_phong = IFNULL(v_gia_thue, 0);
    END IF;
    SET NEW.tong_tien = NEW.tien_phong + 
                        ((NEW.chi_so_dien_moi - NEW.chi_so_dien_cu) * NEW.don_gia_dien) +
                        ((NEW.chi_so_nuoc_moi - NEW.chi_so_nuoc_cu) * NEW.don_gia_nuoc);
END //

-- Trigger 4: Tự động tính tiền hóa đơn khi UPDATE
CREATE TRIGGER trg_calculate_bill_update
BEFORE UPDATE ON hoa_don
FOR EACH ROW
BEGIN
    DECLARE v_gia_thue DECIMAL(12,0);
    IF NEW.tien_phong = 0 OR NEW.tien_phong IS NULL THEN
        SELECT gia_thue INTO v_gia_thue FROM phong WHERE ma_phong = NEW.ma_phong;
        SET NEW.tien_phong = IFNULL(v_gia_thue, 0);
    END IF;
    SET NEW.tong_tien = NEW.tien_phong + 
                        ((NEW.chi_so_dien_moi - NEW.chi_so_dien_cu) * NEW.don_gia_dien) +
                        ((NEW.chi_so_nuoc_moi - NEW.chi_so_nuoc_cu) * NEW.don_gia_nuoc);
END //

DELIMITER ;


-- 1. View: Tỷ lệ lấp đầy theo tòa
CREATE VIEW v_ty_le_lap_day AS
SELECT 
    t.ma_toa,
    t.ten_toa,
    SUM(p.so_giuong_toi_da) AS tong_giuong,
    SUM(p.so_giuong_hien_tai) AS giuong_da_su_dung,
    SUM(p.so_giuong_toi_da) - SUM(p.so_giuong_hien_tai) AS giuong_trong,
    ROUND(SUM(p.so_giuong_hien_tai) / NULLIF(SUM(p.so_giuong_toi_da), 0) * 100, 2) AS ty_le_lap_day
FROM toa_nha t
LEFT JOIN phong p ON t.ma_toa = p.ma_toa
GROUP BY t.ma_toa, t.ten_toa;

-- 2. View: Sinh viên nợ phí quá hạn > 1 tháng
CREATE VIEW v_sinh_vien_no_phi AS
SELECT 
    sv.mssv,
    CONCAT(sv.ho, ' ', IFNULL(sv.ten_dem, ''), ' ', sv.ten) AS ho_ten,
    hd.ma_hoa_don,
    hd.ma_phong,
    hd.thang_nam,
    hd.tong_tien,
    DATEDIFF(CURRENT_DATE(), hd.thang_nam) AS so_ngay_qua_han
FROM sinh_vien sv
JOIN hop_dong hpd ON sv.mssv = hpd.mssv
JOIN giuong g ON hpd.ma_giuong = g.ma_giuong
JOIN hoa_don hd ON g.ma_phong = hd.ma_phong
WHERE hd.trang_thai_thanh_toan = 'Chưa thanh toán'
AND DATEDIFF(CURRENT_DATE(), hd.thang_nam) > 30
AND hpd.trang_thai = 'Đang ở';

-- 3. View: Báo cáo doanh thu theo tháng
CREATE VIEW v_doanh_thu_thang AS
SELECT 
    DATE_FORMAT(thang_nam, '%Y-%m-01') AS thang,
    COUNT(*) AS so_hoa_don,
    SUM(CASE WHEN trang_thai_thanh_toan = 'Đã thanh toán' THEN tong_tien ELSE 0 END) AS da_thu,
    SUM(CASE WHEN trang_thai_thanh_toan = 'Chưa thanh toán' THEN tong_tien ELSE 0 END) AS chua_thu,
    SUM(tong_tien) AS tong_doanh_thu
FROM hoa_don
GROUP BY DATE_FORMAT(thang_nam, '%Y-%m-01')
ORDER BY thang DESC;


-- 2. THÊM TÒA NHÀ (3 TÒA)
INSERT INTO toa_nha (ma_toa, ten_toa, so_tang, loai_toa) VALUES 
('B10', N'Tòa Nhà B10 (Nam)', 5, N'Nam'),
('B5',  N'Tòa Nhà B5 (Nữ)',  5, N'Nữ'),
('B6',  N'Tòa Nhà B6 (Nam)',  5, N'Nam');

-- 3. THÊM PHÒNG (Mỗi tòa 8 phòng rải rác các tầng)
-- Lưu ý: Mã phòng tôi đặt là [Mã Tòa]-[Số Phòng] để không bị trùng khóa chính
INSERT INTO phong (ma_phong, ma_toa, so_tang, loai_phong, so_giuong_toi_da, gia_thue, tinh_trang) VALUES
-- Tòa B10 (Nam)
('B10-101', 'B10', 1, N'Nam', 4, 500000, N'Còn trống'),
('B10-102', 'B10', 1, N'Nam', 4, 500000, N'Còn trống'),
('B10-201', 'B10', 2, N'Nam', 4, 550000, N'Còn trống'),
('B10-202', 'B10', 2, N'Nam', 4, 550000, N'Còn trống'),
('B10-301', 'B10', 3, N'Nam', 6, 450000, N'Còn trống'),
('B10-401', 'B10', 4, N'Nam', 6, 400000, N'Còn trống'),
('B10-501', 'B10', 5, N'Nam', 4, 600000, N'Còn trống'),
('B10-502', 'B10', 5, N'Nam', 4, 600000, N'Còn trống'),
-- Tòa B5 (Nữ)
('B5-101', 'B5', 1, N'Nữ', 4, 500000, N'Còn trống'),
('B5-102', 'B5', 1, N'Nữ', 4, 500000, N'Còn trống'),
('B5-201', 'B5', 2, N'Nữ', 4, 550000, N'Còn trống'),
('B5-301', 'B5', 3, N'Nữ', 6, 450000, N'Còn trống'),
('B5-302', 'B5', 3, N'Nữ', 6, 450000, N'Còn trống'),
('B5-401', 'B5', 4, N'Nữ', 4, 400000, N'Còn trống'),
('B5-501', 'B5', 5, N'Nữ', 4, 600000, N'Còn trống'),
('B5-502', 'B5', 5, N'Nữ', 4, 600000, N'Còn trống'),
-- Tòa B6 (Nam)
('B6-101', 'B6', 1, N'Nam', 4, 500000, N'Còn trống'),
('B6-102', 'B6', 1, N'Nam', 4, 500000, N'Còn trống'),
('B6-201', 'B6', 2, N'Nam', 4, 550000, N'Còn trống'),
('B6-202', 'B6', 2, N'Nam', 4, 550000, N'Còn trống'),
('B6-301', 'B6', 3, N'Nam', 6, 450000, N'Còn trống'),
('B6-401', 'B6', 4, N'Nam', 6, 400000, N'Còn trống'),
('B6-501', 'B6', 5, N'Nam', 4, 600000, N'Còn trống'),
('B6-502', 'B6', 5, N'Nam', 4, 600000, N'Còn trống');

-- 4. THÊM GIƯỜNG (Tạo giường cho một số phòng tầng 1 và tầng 5)
INSERT INTO giuong (ma_giuong, ma_phong, trang_thai) VALUES
-- Giường phòng B10-101
('B10-101-G1', 'B10-101', N'Trống'), ('B10-101-G2', 'B10-101', N'Trống'), ('B10-101-G3', 'B10-101', N'Trống'), ('B10-101-G4', 'B10-101', N'Trống'),
-- Giường phòng B10-501
('B10-501-G1', 'B10-501', N'Trống'), ('B10-501-G2', 'B10-501', N'Trống'), ('B10-501-G3', 'B10-501', N'Trống'), ('B10-501-G4', 'B10-501', N'Trống'),
-- Giường phòng B5-101
('B5-101-G1', 'B5-101', N'Trống'), ('B5-101-G2', 'B5-101', N'Trống'), ('B5-101-G3', 'B5-101', N'Trống'), ('B5-101-G4', 'B5-101', N'Trống'),
-- Giường phòng B6-101
('B6-101-G1', 'B6-101', N'Trống'), ('B6-101-G2', 'B6-101', N'Trống'), ('B6-101-G3', 'B6-101', N'Trống'), ('B6-101-G4', 'B6-101', N'Trống');

-- 5. THÊM SINH VIÊN (30 sinh viên)
INSERT INTO sinh_vien (mssv, ho, ten_dem, ten, gioi_tinh, que_quan, dien_uu_tien) VALUES
('20210001', N'Nguyễn', N'Văn', N'An', N'Nam', N'Hà Nội', N'Không'),
('20210002', N'Trần', N'Thị', N'Bình', N'Nữ', N'Hải Phòng', N'Không'),
('20210003', N'Lê', N'Hoàng', N'Nam', N'Nam', N'Nam Định', N'Không'),
('20210004', N'Phạm', N'Thanh', N'Thảo', N'Nữ', N'Quảng Ninh', N'Không'),
('20210005', N'Ngô', N'Quang', N'Minh', N'Nam', N'Thanh Hóa', N'Không'),
('20210006', N'Đặng', N'Thu', N'Hà', N'Nữ', N'Nghệ An', N'Không'),
('20210007', N'Bùi', N'Đức', N'Duy', N'Nam', N'Hà Tĩnh', N'Không'),
('20210008', N'Vũ', N'Ngọc', N'Lan', N'Nữ', N'Thái Bình', N'Không'),
('20210009', N'Hoàng', N'Quốc', N'Anh', N'Nam', N'Vĩnh Phúc', N'Không'),
('20210010', N'Đỗ', N'Mai', N'Phương', N'Nữ', N'Bắc Ninh', N'Không'),
('20224001', N'Tạ', N'Văn', N'Cường', N'Nam', N'Phú Thọ', N'Không'),
('20224002', N'Đoàn', N'Minh', N'Tuấn', N'Nam', N'Hưng Yên', N'Không'),
('20224003', N'Lý', N'Thị', N'Hoa', N'Nữ', N'Lào Cai', N'Không'),
('20224004', N'Trịnh', N'Văn', N'Quyết', N'Nam', N'Thanh Hóa', N'Không'),
('20224005', N'Lương', N'Bích', N'Hữu', N'Nữ', N'TP HCM', N'Không'),
('20224006', N'Mai', N'Đức', N'Chung', N'Nam', N'Hải Dương', N'Không'),
('20224007', N'Cao', N'Thị', N'Duyên', N'Nữ', N'Bình Định', N'Không'),
('20224008', N'Hà', N'Thanh', N'Xuân', N'Nữ', N'Huế', N'Không'),
('20224009', N'Đinh', N'Công', N'Mạnh', N'Nam', N'Hòa Bình', N'Không'),
('20224010', N'Quách', N'Thị', N'Lan', N'Nữ', N'Ninh Bình', N'Không'),
('20201111', N'Phan', N'Thanh', N'Tùng', N'Nam', N'Quảng Nam', N'Không'),
('20202222', N'Dương', N'Thu', N'Thủy', N'Nữ', N'Tây Ninh', N'Không'),
('20203333', N'Chu', N'Đình', N'Trọng', N'Nam', N'Đà Nẵng', N'Không'),
('20204444', N'Trương', N'Thị', N'Nhi', N'Nữ', N'Cần Thơ', N'Không'),
('20205555', N'Lâm', N'Văn', N'Hùng', N'Nam', N'Sóc Trăng', N'Không'),
('20216666', N'Võ', N'Hoàng', N'Yến', N'Nữ', N'An Giang', N'Không'),
('20217777', N'Tô', N'Văn', N'Vũ', N'Nam', N'Bình Dương', N'Không'),
('20218888', N'Kiều', N'Thanh', N'Tâm', N'Nữ', N'Đồng Nai', N'Không'),
('20219999', N'Thân', N'Đức', N'Thắng', N'Nam', N'Bắc Giang', N'Không'),
('20220000', N'Nghiêm', N'Xuân', N'Tú', N'Nam', N'Hà Nội', N'Không');

-- 6. TẠO HỢP ĐỒNG (Cho 10 sinh viên vào ở)
INSERT INTO hop_dong (mssv, ma_giuong, ngay_bat_dau, tien_coc, trang_thai) VALUES
('20210001', 'B10-101-G1', '2023-09-01', 1000000, N'Đang ở'),
('20210003', 'B10-101-G2', '2023-09-01', 1000000, N'Đang ở'),
('20210005', 'B10-501-G1', '2023-09-01', 1000000, N'Đang ở'),
('20210007', 'B10-501-G2', '2023-09-01', 1000000, N'Đang ở'),
('20210002', 'B5-101-G1', '2023-09-01', 1000000, N'Đang ở'),
('20210004', 'B5-101-G2', '2023-09-01', 1000000, N'Đang ở'),
('20210006', 'B5-101-G3', '2023-09-01', 1000000, N'Đang ở'),
('20210009', 'B6-101-G1', '2023-09-01', 1000000, N'Đang ở'),
('20224001', 'B6-101-G2', '2023-09-01', 1000000, N'Đang ở'),
('20224002', 'B6-101-G3', '2023-09-01', 1000000, N'Đang ở');

-- 7. CẬP NHẬT TRẠNG THÁI GIƯỜNG ĐÃ CÓ NGƯỜI
UPDATE giuong SET trang_thai = N'Đã thuê' WHERE ma_giuong IN 
('B10-101-G1', 'B10-101-G2', 'B10-501-G1', 'B10-501-G2', 'B5-101-G1', 'B5-101-G2', 'B5-101-G3', 'B6-101-G1', 'B6-101-G2', 'B6-101-G3');

-- 8. THÊM THIẾT BỊ MẪU CHO CÁC PHÒNG TẦNG 1
INSERT INTO thiet_bi (ma_phong, ten_thiet_bi, tinh_trang) VALUES
('B10-101', N'Điều hòa Daikin', N'Tốt'),
('B10-101', N'Bình nóng lạnh', N'Tốt'),
('B10-101', N'Quạt trần', N'Tốt'),
('B5-101', N'Điều hòa Panasonic', N'Tốt'),
('B5-101', N'Máy giặt chung', N'Đang sửa'),
('B6-101', N'Bình nóng lạnh', N'Tốt');



-- 2. THÊM HÓA ĐƠN THÁNG 9/2023 (Đã thanh toán)
INSERT INTO hoa_don (
    ma_phong, thang_nam, 
    chi_so_dien_cu, chi_so_dien_moi, 
    chi_so_nuoc_cu, chi_so_nuoc_moi, 
    don_gia_dien, don_gia_nuoc, 
    tien_phong, tong_tien, 
    trang_thai_thanh_toan, hinh_thuc_thanh_toan, ngay_thanh_toan
) VALUES 
-- Phòng B10-101: Dùng 50 số điện, 10 khối nước
('B10-101', '2023-09-01', 100, 150, 20, 30, 2000, 5000, 500000, 650000, N'Đã thanh toán', N'Chuyển khoản', '2023-10-05'),

-- Phòng B5-101: Dùng 70 số điện, 12 khối nước
('B5-101', '2023-09-01', 50, 120, 10, 22, 2000, 5000, 500000, 700000, N'Đã thanh toán', N'Tiền mặt', '2023-10-02'),

-- Phòng B6-101: Dùng 40 số điện, 8 khối nước
('B6-101', '2023-09-01', 0, 40, 0, 8, 2000, 5000, 500000, 620000, N'Đã thanh toán', N'Chuyển khoản', '2023-10-10');


-- 3. THÊM HÓA ĐƠN THÁNG 10/2023 (Chưa thanh toán - Để test tính năng thanh toán)

INSERT INTO hoa_don (
    ma_phong, thang_nam, 
    chi_so_dien_cu, chi_so_dien_moi, 
    chi_so_nuoc_cu, chi_so_nuoc_moi, 
    don_gia_dien, don_gia_nuoc, 
    tien_phong, tong_tien, 
    trang_thai_thanh_toan
) VALUES 
-- Phòng B10-101: Điện (150 -> 210), Nước (30 -> 42)
('B10-101', '2023-10-01', 150, 210, 30, 42, 2000, 5000, 500000, 680000, N'Chưa thanh toán'),

-- Phòng B5-101: Điện (120 -> 200), Nước (22 -> 35)
('B5-101', '2023-10-01', 120, 200, 22, 35, 2000, 5000, 500000, 725000, N'Chưa thanh toán'),

-- Phòng B6-101: Điện (40 -> 105), Nước (8 -> 15)
('B6-101', '2023-10-01', 40, 105, 8, 15, 2000, 5000, 500000, 665000, N'Chưa thanh toán');



USE ql_ktx; 
-- 1. THÊM HÓA ĐƠN THÁNG 05/2026 (Đã thanh toán)
-- ==========================================================
INSERT INTO hoa_don (
    ma_phong, thang_nam, 
    chi_so_dien_cu, chi_so_dien_moi, 
    chi_so_nuoc_cu, chi_so_nuoc_moi, 
    don_gia_dien, don_gia_nuoc, 
    tien_phong, tong_tien, 
    trang_thai_thanh_toan, hinh_thuc_thanh_toan, ngay_thanh_toan
) VALUES 
-- Phòng B10-101: Dùng 80 số điện, 15 khối nước
('B10-101', '2026-05-01', 1200, 1280, 250, 265, 2000, 5000, 500000, 735000, N'Đã thanh toán', N'Chuyển khoản', '2026-06-05'),

-- Phòng B5-101: Dùng 95 số điện, 18 khối nước
('B5-101', '2026-05-01', 900, 995, 180, 198, 2000, 5000, 500000, 780000, N'Đã thanh toán', N'Tiền mặt', '2026-06-02'),

-- Phòng B6-101: Dùng 60 số điện, 10 khối nước
('B6-101', '2026-05-01', 800, 860, 150, 160, 2000, 5000, 500000, 670000, N'Đã thanh toán', N'Chuyển khoản', '2026-06-10');


-- ==========================================================
-- 2. THÊM HÓA ĐƠN THÁNG 06/2026 (Chưa thanh toán - Hiện tại)
-- ==========================================================
INSERT INTO hoa_don (
    ma_phong, thang_nam, 
    chi_so_dien_cu, chi_so_dien_moi, 
    chi_so_nuoc_cu, chi_so_nuoc_moi, 
    don_gia_dien, don_gia_nuoc, 
    tien_phong, tong_tien, 
    trang_thai_thanh_toan
) VALUES 
-- Phòng B10-101: Tiếp nối chỉ số cũ (1280 -> 1365), (265 -> 282)
('B10-101', '2026-06-01', 1280, 1365, 265, 282, 2000, 5000, 500000, 755000, N'Chưa thanh toán'),

-- Phòng B5-101: Tiếp nối chỉ số cũ (995 -> 1100), (198 -> 220)
('B5-101', '2026-06-01', 995, 1100, 198, 220, 2000, 5000, 500000, 820000, N'Chưa thanh toán'),

-- Phòng B6-101: Tiếp nối chỉ số cũ (860 -> 930), (160 -> 175)
('B6-101', '2026-06-01', 860, 930, 160, 175, 2000, 5000, 500000, 715000, N'Chưa thanh toán');

-- ==========================================================
-- 3. BỔ SUNG THIẾT BỊ CHO CÁC PHÒNG MỚI (Để dữ liệu thêm phong phú)
-- ==========================================================
INSERT INTO thiet_bi (ma_phong, ten_thiet_bi, tinh_trang) VALUES
('B10-201', N'Giường tầng sắt', N'Tốt'),
('B10-201', N'Tủ đồ cá nhân', N'Tốt'),
('B5-201', N'Gương soi lớn', N'Tốt'),
('B5-501', N'Quạt đứng', N'Hỏng');


USE ql_ktx;

-- ==========================================================
-- THÊM GIƯỜNG CHO CÁC PHÒNG CÒN LẠI CỦA TÒA B10 (Nam)
-- ==========================================================
INSERT INTO giuong (ma_giuong, ma_phong, trang_thai) VALUES
-- Phòng B10-102 (4 giường)
('B10-102-G1', 'B10-102', N'Trống'), ('B10-102-G2', 'B10-102', N'Trống'), ('B10-102-G3', 'B10-102', N'Trống'), ('B10-102-G4', 'B10-102', N'Trống'),
-- Phòng B10-201 (4 giường)
('B10-201-G1', 'B10-201', N'Trống'), ('B10-201-G2', 'B10-201', N'Trống'), ('B10-201-G3', 'B10-201', N'Trống'), ('B10-201-G4', 'B10-201', N'Trống'),
-- Phòng B10-202 (4 giường)
('B10-202-G1', 'B10-202', N'Trống'), ('B10-202-G2', 'B10-202', N'Trống'), ('B10-202-G3', 'B10-202', N'Trống'), ('B10-202-G4', 'B10-202', N'Trống'),
-- Phòng B10-301 (6 giường)
('B10-301-G1', 'B10-301', N'Trống'), ('B10-301-G2', 'B10-301', N'Trống'), ('B10-301-G3', 'B10-301', N'Trống'), ('B10-301-G4', 'B10-301', N'Trống'), ('B10-301-G5', 'B10-301', N'Trống'), ('B10-301-G6', 'B10-301', N'Trống'),
-- Phòng B10-401 (6 giường)
('B10-401-G1', 'B10-401', N'Trống'), ('B10-401-G2', 'B10-401', N'Trống'), ('B10-401-G3', 'B10-401', N'Trống'), ('B10-401-G4', 'B10-401', N'Trống'), ('B10-401-G5', 'B10-401', N'Trống'), ('B10-401-G6', 'B10-401', N'Trống'),
-- Phòng B10-502 (4 giường)
('B10-502-G1', 'B10-502', N'Trống'), ('B10-502-G2', 'B10-502', N'Trống'), ('B10-502-G3', 'B10-502', N'Trống'), ('B10-502-G4', 'B10-502', N'Trống');

-- ==========================================================
-- THÊM GIƯỜNG CHO CÁC PHÒNG CÒN LẠI CỦA TÒA B5 (Nữ)
-- ==========================================================
INSERT INTO giuong (ma_giuong, ma_phong, trang_thai) VALUES
-- Phòng B5-102
('B5-102-G1', 'B5-102', N'Trống'), ('B5-102-G2', 'B5-102', N'Trống'), ('B5-102-G3', 'B5-102', N'Trống'), ('B5-102-G4', 'B5-102', N'Trống'),
-- Phòng B5-201
('B5-201-G1', 'B5-201', N'Trống'), ('B5-201-G2', 'B5-201', N'Trống'), ('B5-201-G3', 'B5-201', N'Trống'), ('B5-201-G4', 'B5-201', N'Trống'),
-- Phòng B5-301 (6 giường)
('B5-301-G1', 'B5-301', N'Trống'), ('B5-301-G2', 'B5-301', N'Trống'), ('B5-301-G3', 'B5-301', N'Trống'), ('B5-301-G4', 'B5-301', N'Trống'), ('B5-301-G5', 'B5-301', N'Trống'), ('B5-301-G6', 'B5-301', N'Trống'),
-- Phòng B5-501
('B5-501-G1', 'B5-501', N'Trống'), ('B5-501-G2', 'B5-501', N'Trống'), ('B5-501-G3', 'B5-501', N'Trống'), ('B5-501-G4', 'B5-501', N'Trống'),
-- Phòng B5-502
('B5-502-G1', 'B5-502', N'Trống'), ('B5-502-G2', 'B5-502', N'Trống'), ('B5-502-G3', 'B5-502', N'Trống'), ('B5-502-G4', 'B5-502', N'Trống');

-- ==========================================================
-- THÊM GIƯỜNG CHO CÁC PHÒNG CÒN LẠI CỦA TÒA B6 (Nam)
-- ==========================================================
INSERT INTO giuong (ma_giuong, ma_phong, trang_thai) VALUES
-- Phòng B6-102
('B6-102-G1', 'B6-102', N'Trống'), ('B6-102-G2', 'B6-102', N'Trống'), ('B6-102-G3', 'B6-102', N'Trống'), ('B6-102-G4', 'B6-102', N'Trống'),
-- Phòng B6-201
('B6-201-G1', 'B6-201', N'Trống'), ('B6-201-G2', 'B6-201', N'Trống'), ('B6-201-G3', 'B6-201', N'Trống'), ('B6-201-G4', 'B6-201', N'Trống'),
-- Phòng B6-202
('B6-202-G1', 'B6-202', N'Trống'), ('B6-202-G2', 'B6-202', N'Trống'), ('B6-202-G3', 'B6-202', N'Trống'), ('B6-202-G4', 'B6-202', N'Trống'),
-- Phòng B6-301 (6 giường)
('B6-301-G1', 'B6-301', N'Trống'), ('B6-301-G2', 'B6-301', N'Trống'), ('B6-301-G3', 'B6-301', N'Trống'), ('B6-301-G4', 'B6-301', N'Trống'), ('B6-301-G5', 'B6-301', N'Trống'), ('B6-301-G6', 'B6-301', N'Trống'),
-- Phòng B6-501
('B6-501-G1', 'B6-501', N'Trống'), ('B6-501-G2', 'B6-501', N'Trống'), ('B6-501-G3', 'B6-501', N'Trống'), ('B6-501-G4', 'B6-501', N'Trống');