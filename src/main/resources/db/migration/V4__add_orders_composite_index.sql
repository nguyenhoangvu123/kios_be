-- Query báo cáo (ReportServiceImpl) và danh sách đơn (GET /orders) đều lọc kết
-- hợp created_at (range) + order_status (equality) cùng lúc. 2 index đơn cột
-- riêng lẻ (idx_orders_created_at, idx_orders_order_status từ V1) vẫn dùng được
-- qua bitmap scan, nhưng index kết hợp này trực tiếp hơn khi dữ liệu lớn dần.
CREATE INDEX idx_orders_created_at_order_status ON orders (created_at DESC, order_status);
