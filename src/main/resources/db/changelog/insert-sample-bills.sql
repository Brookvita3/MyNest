-- ===================================================================
-- Script INSERT dữ liệu mẫu cho bảng BILLS (Hóa đơn)
-- Mục đích: Test báo cáo doanh thu dashboard
-- Lưu ý: Cần có room_id tồn tại trong bảng rooms trước khi chạy
-- ===================================================================

-- Xóa dữ liệu cũ (nếu cần test lại từ đầu)
-- DELETE FROM bills WHERE id > 0;

-- ===================================================================
-- INSERT HÓA ĐƠN NĂM 2024 (12 tháng - room_id = 101)
-- ===================================================================

-- Tháng 1/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-01-01T00:00:00Z',
           100.00,
           150.00,  -- Điện: 50 kWh
           20.00,
           25.00,    -- Nước: 5 m³
           150000,
           75000,   -- Tiền điện 150k, nước 75k
           225000,          -- Tổng: 225k
           'PAID',
           'Đã thanh toán đầy đủ',
           '2024-01-05T10:00:00Z' );

-- Tháng 2/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-02-01T00:00:00Z',
           150.00,
           205.00,  -- Điện: 55 kWh
           25.00,
           31.00,    -- Nước: 6 m³
           165000,
           90000,
           255000,
           'PAID',
           'Thanh toán qua chuyển khoản',
           '2024-02-05T10:00:00Z' );

-- Tháng 3/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-03-01T00:00:00Z',
           205.00,
           260.00,  -- Điện: 55 kWh
           31.00,
           37.50,    -- Nước: 6.5 m³
           165000,
           97500,
           262500,
           'PAID',
           null,
           '2024-03-05T10:00:00Z' );

-- Tháng 4/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-04-01T00:00:00Z',
           260.00,
           318.00,  -- Điện: 58 kWh
           37.50,
           44.00,    -- Nước: 6.5 m³
           174000,
           97500,
           271500,
           'PAID',
           'Thanh toán đúng hạn',
           '2024-04-05T10:00:00Z' );

-- Tháng 5/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-05-01T00:00:00Z',
           318.00,
           380.00,  -- Điện: 62 kWh (mùa nóng, dùng nhiều điều hòa)
           44.00,
           51.00,    -- Nước: 7 m³
           186000,
           105000,
           291000,
           'PAID',
           'Tháng nóng, tiêu thụ điện tăng',
           '2024-05-05T10:00:00Z' );

-- Tháng 6/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-06-01T00:00:00Z',
           380.00,
           445.00,  -- Điện: 65 kWh
           51.00,
           58.50,    -- Nước: 7.5 m³
           195000,
           112500,
           307500,
           'PAID',
           null,
           '2024-06-05T10:00:00Z' );

-- Tháng 7/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-07-01T00:00:00Z',
           445.00,
           515.00,  -- Điện: 70 kWh (cao điểm mùa hè)
           58.50,
           66.50,    -- Nước: 8 m³
           210000,
           120000,
           330000,
           'PAID',
           'Cao điểm mùa hè',
           '2024-07-05T10:00:00Z' );

-- Tháng 8/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-08-01T00:00:00Z',
           515.00,
           580.00,  -- Điện: 65 kWh
           66.50,
           74.00,    -- Nước: 7.5 m³
           195000,
           112500,
           307500,
           'PAID',
           null,
           '2024-08-05T10:00:00Z' );

-- Tháng 9/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-09-01T00:00:00Z',
           580.00,
           640.00,  -- Điện: 60 kWh
           74.00,
           81.00,    -- Nước: 7 m³
           180000,
           105000,
           285000,
           'PAID',
           'Thời tiết mát, giảm điện',
           '2024-09-05T10:00:00Z' );

-- Tháng 10/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-10-01T00:00:00Z',
           640.00,
           695.00,  -- Điện: 55 kWh
           81.00,
           87.50,    -- Nước: 6.5 m³
           165000,
           97500,
           262500,
           'PAID',
           null,
           '2024-10-05T10:00:00Z' );

-- Tháng 11/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-11-01T00:00:00Z',
           695.00,
           745.00,  -- Điện: 50 kWh
           87.50,
           93.50,    -- Nước: 6 m³
           150000,
           90000,
           240000,
           'PAID',
           null,
           '2024-11-05T10:00:00Z' );

-- Tháng 12/2024
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2024-12-01T00:00:00Z',
           745.00,
           800.00,  -- Điện: 55 kWh
           93.50,
           100.00,   -- Nước: 6.5 m³
           165000,
           97500,
           262500,
           'PAID',
           'Kết thúc năm 2024',
           '2024-12-05T10:00:00Z' );

-- ===================================================================
-- INSERT HÓA ĐƠN NĂM 2025 (11 tháng - đến tháng 11)
-- ===================================================================

-- Tháng 1/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-01-01T00:00:00Z',
           800.00,
           858.00,  -- Điện: 58 kWh
           100.00,
           107.00,  -- Nước: 7 m³
           174000,
           105000,
           279000,
           'PAID',
           'Bắt đầu năm 2025',
           '2025-01-05T10:00:00Z' );

-- Tháng 2/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-02-01T00:00:00Z',
           858.00,
           910.00,  -- Điện: 52 kWh
           107.00,
           113.50,  -- Nước: 6.5 m³
           156000,
           97500,
           253500,
           'PAID',
           null,
           '2025-02-05T10:00:00Z' );

-- Tháng 3/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-03-01T00:00:00Z',
           910.00,
           968.00,  -- Điện: 58 kWh
           113.50,
           120.50,  -- Nước: 7 m³
           174000,
           105000,
           279000,
           'PAID',
           null,
           '2025-03-05T10:00:00Z' );

-- Tháng 4/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-04-01T00:00:00Z',
           968.00,
           1030.00, -- Điện: 62 kWh
           120.50,
           128.00,  -- Nước: 7.5 m³
           186000,
           112500,
           298500,
           'PAID',
           null,
           '2025-04-05T10:00:00Z' );

-- Tháng 5/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-05-01T00:00:00Z',
           1030.00,
           1098.00, -- Điện: 68 kWh
           128.00,
           136.00,   -- Nước: 8 m³
           204000,
           120000,
           324000,
           'PAID',
           'Tháng nóng',
           '2025-05-05T10:00:00Z' );

-- Tháng 6/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-06-01T00:00:00Z',
           1098.00,
           1170.00, -- Điện: 72 kWh
           136.00,
           144.50,   -- Nước: 8.5 m³
           216000,
           127500,
           343500,
           'PAID',
           'Mùa hè, tiêu thụ cao',
           '2025-06-05T10:00:00Z' );

-- Tháng 7/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-07-01T00:00:00Z',
           1170.00,
           1245.00, -- Điện: 75 kWh (cao nhất)
           144.50,
           153.00,   -- Nước: 8.5 m³
           225000,
           127500,
           352500,
           'PAID',
           'Cao điểm mùa hè',
           '2025-07-05T10:00:00Z' );

-- Tháng 8/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-08-01T00:00:00Z',
           1245.00,
           1315.00, -- Điện: 70 kWh
           153.00,
           161.00,   -- Nước: 8 m³
           210000,
           120000,
           330000,
           'PAID',
           null,
           '2025-08-05T10:00:00Z' );

-- Tháng 9/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-09-01T00:00:00Z',
           1315.00,
           1380.00, -- Điện: 65 kWh
           161.00,
           168.50,   -- Nước: 7.5 m³
           195000,
           112500,
           307500,
           'PAID',
           null,
           '2025-09-05T10:00:00Z' );

-- Tháng 10/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-10-01T00:00:00Z',
           1380.00,
           1440.00, -- Điện: 60 kWh
           168.50,
           175.50,   -- Nước: 7 m³
           180000,
           105000,
           285000,
           'PAID',
           null,
           '2025-10-05T10:00:00Z' );

-- Tháng 11/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 101,
           '2025-11-01T00:00:00Z',
           1440.00,
           1495.00, -- Điện: 55 kWh
           175.50,
           182.00,   -- Nước: 6.5 m³
           165000,
           97500,
           262500,
           'UNPAID',
           'Chưa thanh toán',
           '2025-11-05T10:00:00Z' );

-- ===================================================================
-- THÊM HÓA ĐƠN CHO CÁC PHÒNG KHÁC (để tăng doanh thu)
-- ===================================================================

-- Room 102 - Tháng 11/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 102,
           '2025-11-01T00:00:00Z',
           500.00,
           560.00,  -- Điện: 60 kWh
           80.00,
           87.00,    -- Nước: 7 m³
           180000,
           105000,
           285000,
           'PAID',
           null,
           '2025-11-05T10:00:00Z' );

-- Room 103 - Tháng 11/2025
insert into bills (
   room_id,
   billing_period,
   electricity_start_reading,
   electricity_end_reading,
   water_start_reading,
   water_end_reading,
   electricity_charge,
   water_charge,
   total_amount,
   status,
   notes,
   created_at
) values ( 103,
           '2025-11-01T00:00:00Z',
           300.00,
           358.00,  -- Điện: 58 kWh
           50.00,
           57.00,    -- Nước: 7 m³
           174000,
           105000,
           279000,
           'UNPAID',
           'Chưa thanh toán',
           '2025-11-05T10:00:00Z' );

-- ===================================================================
-- QUERY KIỂM TRA DỮ LIỆU
-- ===================================================================

-- Xem tất cả hóa đơn theo tháng năm 2024
-- SELECT 
--     EXTRACT(MONTH FROM billing_period) as month,
--     COUNT(*) as total_bills,
--     SUM(total_amount) as total_revenue,
--     SUM(electricity_charge) as total_electricity,
--     SUM(water_charge) as total_water
-- FROM bills
-- WHERE EXTRACT(YEAR FROM billing_period) = 2024
-- GROUP BY EXTRACT(MONTH FROM billing_period)
-- ORDER BY month;

-- Xem tất cả hóa đơn theo tháng năm 2025
-- SELECT 
--     EXTRACT(MONTH FROM billing_period) as month,
--     COUNT(*) as total_bills,
--     SUM(total_amount) as total_revenue,
--     SUM(electricity_charge) as total_electricity,
--     SUM(water_charge) as total_water
-- FROM bills
-- WHERE EXTRACT(YEAR FROM billing_period) = 2025
-- GROUP BY EXTRACT(MONTH FROM billing_period)
-- ORDER BY month;

-- Tổng doanh thu cả năm
-- SELECT 
--     EXTRACT(YEAR FROM billing_period) as year,
--     COUNT(*) as total_bills,
--     SUM(total_amount) as total_revenue
-- FROM bills
-- GROUP BY EXTRACT(YEAR FROM billing_period)
-- ORDER BY year;