# API Spec — Backend cho POS Quán Ăn (Cô Na)

Tài liệu này liệt kê toàn bộ tính năng backend cần implement để thay thế lớp `localStorage` hiện tại (`src/data/store.js`, `src/data/auth.js`) bằng API thật, **không cần sửa UI** — vì UI đã được tách qua đúng 2 file này theo quy tắc kiến trúc trong `CLAUDE.md`.

## 1. Tổng quan

### 1.1. Base URL & định dạng
- Tất cả endpoint dưới base path: `/api/v1`
- Request/response body: `application/json`
- Tiền tệ (VND): số nguyên, không có phần thập phân, không có ký hiệu `₫` (vd: `55000`, không phải `"55.000 ₫"`)
- Ngày giờ: chuỗi ISO 8601 UTC (vd: `"2026-07-06T09:24:00.000Z"`) — khớp với `new Date().toISOString()` phía frontend
- Mọi endpoint **trừ** `POST /auth/login` đều yêu cầu header xác thực:
  ```
  Authorization: Bearer <token>
  ```

### 1.2. Định dạng lỗi chung
Mọi lỗi (4xx/5xx) trả về theo cùng một schema:
```json
{
  "error": {
    "code": "INVALID_CREDENTIALS",
    "message": "Sai tên đăng nhập hoặc mật khẩu"
  }
}
```
`message` nên là tiếng Việt, vì frontend hiện hiển thị thẳng chuỗi lỗi ra UI (vd: màn Login).

### 1.3. Các enum dùng chung

| Field | Giá trị hợp lệ | Ghi chú |
|---|---|---|
| `orderStatus` | `pending` \| `received` \| `preparing` \| `completed` \| `canceled` | Chờ xử lý / Đã tiếp nhận / Đang chế biến / Hoàn thành / Đã hủy |
| `paymentStatus` | `unpaid` \| `paid` | Chưa thanh toán / Đã thanh toán |
| `paymentMethod` | `cash` \| `bank` | Tiền mặt / Chuyển khoản |
| `orderType` | `"Tại bàn"` \| `"Mang về"` \| `"Giao đi"` | Chuỗi tiếng Việt nguyên văn, không phải mã hoá |

### 1.4. Nguyên tắc snapshot dữ liệu
`Order.items[]` lưu **bản chụp** `name`/`price` của món tại thời điểm đặt (không tham chiếu `Product.id` để tính lại giá) — nếu sau này đổi giá món hoặc xoá món, đơn hàng cũ không bị ảnh hưởng. Tương tự, `Order.table` lưu **chuỗi tên bàn** tại thời điểm đặt (vd: `"Bàn 5"`, hoặc `"Mang về"` / `"Giao đi"` nếu không phải tại bàn) — không phải khoá ngoại tới `Table.id`.

---

## 2. Danh sách tính năng backend cần implement

| # | Tính năng | Màn hình dùng | Endpoint |
|---|---|---|---|
| 1 | Đăng nhập, cấp token, hết hạn phiên | Đăng Nhập | `POST /auth/login` |
| 2 | Đăng xuất (thu hồi token phía server) | Sidebar/MobileTopBar | `POST /auth/logout` |
| 3 | Xác thực token còn hiệu lực khi tải lại trang | Toàn app (route guard) | `GET /auth/me` |
| 4 | Lấy danh sách món ăn | Bán Hàng, Cài Đặt | `GET /products` |
| 5 | Thêm món ăn mới | Cài Đặt → Món Ăn | `POST /products` |
| 6 | Xoá món ăn | Cài Đặt → Món Ăn | `DELETE /products/:id` |
| 7 | Lấy danh sách danh mục | Bán Hàng, Cài Đặt | `GET /categories` |
| 8 | Thêm danh mục mới | Cài Đặt → Danh Mục | `POST /categories` |
| 9 | Xoá danh mục | Cài Đặt → Danh Mục | `DELETE /categories/:key` |
| 10 | Lấy danh sách bàn | Bán Hàng, Cài Đặt | `GET /tables` |
| 11 | Thêm bàn mới | Cài Đặt → Bàn | `POST /tables` |
| 12 | Xoá bàn | Cài Đặt → Bàn | `DELETE /tables/:id` |
| 13 | Lấy cấu hình quán (VAT, tên quán...) | Sidebar, Bán Hàng, Cài Đặt, Đăng Nhập | `GET /settings` |
| 14 | Cập nhật cấu hình quán | Cài Đặt → Thuế & Quán | `PATCH /settings` |
| 15 | Lấy danh sách đơn hàng | Đơn Hàng, Báo Cáo | `GET /orders` |
| 16 | Lấy chi tiết 1 đơn hàng | Đơn Hàng (modal Chi Tiết) | `GET /orders/:id` |
| 17 | Tạo đơn hàng mới | Bán Hàng → Đặt Đơn | `POST /orders` |
| 18 | Đổi trạng thái xử lý đơn | Đơn Hàng (tab Hôm Nay) | `PATCH /orders/:id/status` |
| 19 | Đổi trạng thái thanh toán | Đơn Hàng (tab Hôm Nay) | `PATCH /orders/:id/payment-status` |
| 20 | Xoá đơn hàng | Đơn Hàng (tab Hôm Nay) | `DELETE /orders/:id` |
| 21 | Thống kê báo cáo (KPI + biểu đồ + món bán chạy) theo ngày/tháng | Báo Cáo | `GET /reports/summary` |

---

## 3. Auth

### 3.1. `POST /auth/login`
Không cần token. Xác thực tài khoản, trả token dùng cho các request sau.

**Request**
```json
{
  "username": "admin",
  "password": "123456"
}
```

**Response `200 OK`**
```json
{
  "token": "eyJhbGciOi...",
  "expiresAt": "2026-07-06T17:24:00.000Z",
  "user": {
    "username": "admin",
    "name": "Quản lý",
    "role": "admin"
  }
}
```
- `token`: JWT thật (frontend hiện lưu dạng `header.payload.signature`, không quan tâm nội dung bên trong, chỉ cần đúng cấu trúc chuỗi để hiển thị/lưu).
- `expiresAt`: ISO datetime. Frontend tự so sánh với thời gian hiện tại để biết phiên còn hạn hay không (session TTL hiện tại phía demo là 8 tiếng).

**Response lỗi `401 Unauthorized`**
```json
{
  "error": {
    "code": "INVALID_CREDENTIALS",
    "message": "Sai tên đăng nhập hoặc mật khẩu"
  }
}
```

**Response lỗi `400 Bad Request`** (thiếu field)
```json
{
  "error": {
    "code": "MISSING_FIELDS",
    "message": "Nhập đầy đủ tên đăng nhập và mật khẩu"
  }
}
```

### 3.2. `POST /auth/logout`
**Request:** không có body, chỉ cần header `Authorization`.
**Response `204 No Content`**

### 3.3. `GET /auth/me`
Dùng để xác thực token còn hợp lệ khi người dùng load lại trang (F5) — hiện frontend chỉ tự kiểm tra `expiresAt` lưu local, nên endpoint này giúp đảm bảo token chưa bị thu hồi/logout ở nơi khác.

**Response `200 OK`**
```json
{
  "username": "admin",
  "name": "Quản lý",
  "role": "admin"
}
```

**Response lỗi `401 Unauthorized`** — token hết hạn hoặc không hợp lệ, frontend sẽ đá về màn Đăng Nhập.

---

## 4. Products (Món ăn)

### 4.1. `GET /products`
**Response `200 OK`**
```json
[
  {
    "id": "pho-bo",
    "name": "Phở bò tái",
    "price": 55000,
    "category": "pho",
    "image": "🍜"
  }
]
```
- `category`: khoá `key` của danh mục, khớp với `Category.key` ở mục 5 (**không phải** `id` — xem lưu ý field naming ở mục 5.1).
- `image`: emoji dùng làm icon món (chưa hỗ trợ upload ảnh thật ở giai đoạn này).

### 4.2. `POST /products`
**Request**
```json
{
  "name": "Bánh mì thịt",
  "price": 30000,
  "category": "com",
  "image": "🥪"
}
```
**Response `201 Created`**
```json
{
  "id": "a1b2c3",
  "name": "Bánh mì thịt",
  "price": 30000,
  "category": "com",
  "image": "🥪"
}
```
- Server tự sinh `id` (UUID hoặc auto-increment dạng string đều được, frontend không giả định format).
- Validate: `name` không rỗng, `price` là số nguyên dương, `category` phải tồn tại trong danh sách categories.

**Response lỗi `422 Unprocessable Entity`**
```json
{ "error": { "code": "VALIDATION_ERROR", "message": "Nhập tên món và giá hợp lệ" } }
```

### 4.3. `DELETE /products/:id`
**Response `204 No Content`**
**Response lỗi `404 Not Found`** nếu `id` không tồn tại.

---

## 5. Categories (Danh mục)

> **Quan trọng — tên field định danh:** frontend dùng `key` (không phải `id`) làm định danh danh mục ở khắp nơi (`Product.category` trỏ tới `Category.key`, `removeCategory(c.key)`...). Response JSON **phải** trả field tên là `key`, không phải `id`, để `store.js` gọi thẳng API mà không cần lớp chuyển đổi field name.

### 5.1. `GET /categories`
**Response `200 OK`**
```json
[
  { "key": "com", "label": "Cơm", "icon": "🍚", "fg": "#b06a00", "bg": "#fff2d6" },
  { "key": "pho", "label": "Phở & Bún", "icon": "🍜", "fg": "#2D5BFF", "bg": "#e6edff" }
]
```
- `fg`/`bg`: mã màu hex dùng tô badge danh mục trên UI (chip màu ở màn Bán Hàng, Cài Đặt, Báo Cáo). Chọn từ palette 7 màu cố định phía frontend (`CATEGORY_PALETTE` trong `theme.js`) — backend chỉ cần lưu lại đúng 2 giá trị hex do client gửi lên, không cần validate là 1 trong 7 màu đó (để tránh phải đồng bộ palette 2 phía).

### 5.2. `POST /categories`
**Request**
```json
{ "label": "Tráng Miệng", "icon": "🍨", "fg": "#2D5BFF", "bg": "#e6edff" }
```
**Response `201 Created`**
```json
{ "key": "d4e5f6", "label": "Tráng Miệng", "icon": "🍨", "fg": "#2D5BFF", "bg": "#e6edff" }
```
- Server tự sinh `key` (chuỗi bất kỳ duy nhất — UUID, slug, auto-increment... đều được, frontend chỉ dùng nó làm khoá tra cứu, không giả định format).
- Validate: `label` không rỗng.

### 5.3. `DELETE /categories/:key`
**Response `204 No Content`**

> **Lưu ý nghiệp vụ:** UI cho phép xoá danh mục đang có món ăn gán vào (đã cảnh báo người dùng qua popup xác nhận). Backend **không cần** chặn xoá hay xoá dây chuyền (cascade) — các món thuộc danh mục đã xoá vẫn giữ nguyên field `category` trỏ tới `key` không còn tồn tại; UI tự hiển thị nhãn "Khác" (badge xám) khi không tìm thấy danh mục tương ứng. Đây là hành vi đã xác nhận với người dùng, không phải thiếu sót.

---

## 6. Tables (Bàn)

> **Lưu ý tích hợp:** frontend hiện tại (`store.js`) coi bàn chỉ là **mảng chuỗi tên** (`["Bàn 1", "Bàn 2", ...]`), chưa có khái niệm `id` — `curTable`, `Order.table` đều lưu thẳng tên bàn. API nên trả về `{id, name}` theo đúng chuẩn REST (tên bàn có thể trùng/đổi sau này), và lớp `store.js` khi nối API sẽ tự làm adapter: `getTables()` map response thành mảng string (`.map(t => t.name)`) để không phải sửa UI; `removeTable(name)` tra `id` tương ứng theo `name` trước khi gọi `DELETE /tables/:id`. Đây là việc của lớp tích hợp, không phải sửa component.

### 6.1. `GET /tables`
**Response `200 OK`**
```json
[
  { "id": "t1", "name": "Bàn 1" },
  { "id": "t2", "name": "Bàn 2" }
]
```

### 6.2. `POST /tables`
**Request**
```json
{ "name": "Bàn VIP" }
```
**Response `201 Created`**
```json
{ "id": "t9", "name": "Bàn VIP" }
```
Validate: `name` không rỗng.

### 6.3. `DELETE /tables/:id`
**Response `204 No Content`**

---

## 7. Settings (Cấu hình quán & thuế)

Chỉ có **một bản ghi settings duy nhất** cho toàn quán (không phải danh sách).

### 7.1. `GET /settings`
**Response `200 OK`**
```json
{
  "vatRate": 8,
  "storeName": "Cô Na",
  "storeTagline": "Quán cơm · phở · bún",
  "storeAddress": "128 Lê Lợi, Q.1, TP.HCM",
  "storeTaxCode": "0312345678",
  "storePhone": "0909 123 456"
}
```
- `vatRate`: số nguyên 0–100 (phần trăm), dùng tính VAT cho mọi đơn ở màn Bán Hàng.

### 7.2. `PATCH /settings`
Cập nhật một phần (partial update) — chỉ gửi field cần đổi.

**Request** (ví dụ chỉ đổi VAT)
```json
{ "vatRate": 10 }
```
**Response `200 OK`** — trả về toàn bộ object settings sau khi cập nhật (giống schema ở 7.1).

Validate: `vatRate` nếu có phải là số nguyên trong khoảng [0, 100].

---

## 8. Orders (Đơn hàng)

### 8.1. `GET /orders` — có phân trang

**Query params**

| Param | Bắt buộc | Kiểu | Mô tả |
|---|---|---|---|
| `date` | không | `YYYY-MM-DD` | Lọc đơn theo ngày tạo (theo giờ địa phương quán, không phải UTC) |
| `orderStatus` | không | enum | Lọc theo trạng thái đơn |
| `paymentStatus` | không | enum | Lọc theo trạng thái thanh toán |
| `page` | không | int, mặc định `1` | Số trang, **đánh số từ 1** (không phải 0) |
| `size` | không | int, mặc định `20` | Số đơn mỗi trang, hợp lệ trong khoảng `[1, 100]` |

Sắp xếp **luôn** mới nhất trước (theo `createdAt` giảm dần), không phụ thuộc `page`/`size`.

**Response `200 OK`** — bọc trong `PageResponse` (dùng chung cho mọi endpoint danh sách có phân trang):
```json
{
  "content": [
    {
      "id": "8f2a91",
      "customerName": "Anh Tuấn",
      "table": "Bàn 5",
      "orderType": "Tại bàn",
      "items": [
        { "id": "pho-bo", "name": "Phở bò tái", "price": 55000, "quantity": 2, "note": "Ít cay" }
      ],
      "total": 118800,
      "orderStatus": "pending",
      "paymentStatus": "unpaid",
      "paymentMethod": "cash",
      "createdAt": "2026-07-06T09:24:00.000Z"
    }
  ],
  "page": 1,
  "size": 20,
  "totalElements": 96,
  "totalPages": 5
}
```

| Field | Kiểu | Mô tả |
|---|---|---|
| `content` | array | Danh sách đơn của trang hiện tại — schema từng phần tử giữ nguyên như bản không phân trang trước đây |
| `page` | int | Trang hiện tại (echo lại tham số đã áp dụng, 1-based) |
| `size` | int | Số phần tử mỗi trang đã áp dụng |
| `totalElements` | long | Tổng số đơn khớp filter (`date`/`orderStatus`/`paymentStatus`), trên **toàn bộ** dữ liệu, không chỉ trang hiện tại |
| `totalPages` | int | Tổng số trang = `ceil(totalElements / size)` |

**Response lỗi `400 Bad Request`**
```json
{ "error": { "code": "INVALID_REQUEST", "message": "page phải >= 1" } }
```
Tương tự nếu `size` ngoài khoảng `[1, 100]`.

> **Lưu ý tích hợp:** đây là thay đổi **breaking** so với bản trước (response từ mảng `[...]` phẳng chuyển thành object bọc `{content, page, size, totalElements, totalPages}`) — `store.js` và mọi nơi gọi `getOrders()` ở frontend đều phải cập nhật theo, không còn tương thích ngược với client cũ.

### 8.2. `GET /orders/:id`
Dùng cho modal "Chi Tiết" — trả về đúng 1 object có schema như trên (không phải mảng).

**Response lỗi `404 Not Found`** nếu không tồn tại.

### 8.3. `POST /orders`
Tạo đơn khi bấm "Đặt Đơn" ở màn Bán Hàng.

**Request**
```json
{
  "customerName": "Anh Tuấn",
  "table": "Bàn 5",
  "orderType": "Tại bàn",
  "items": [
    { "id": "pho-bo", "name": "Phở bò tái", "price": 55000, "quantity": 2, "note": "Ít cay" }
  ],
  "total": 118800,
  "paymentMethod": "cash"
}
```
- `customerName`: chuỗi, có thể rỗng `""` (không bắt buộc nhập).
- `items[].note`: chuỗi, có thể rỗng — là các chip ("Ít cay", "Không hành"...) + ghi chú tự do, đã được nối bằng dấu phẩy phía client.
- `total`: tổng tiền client đã tính sẵn (tạm tính + VAT, đã làm tròn). **Khuyến nghị bảo mật:** backend nên tự tính lại `total` từ `items` và `vatRate` hiện tại trong `Settings` để đối chiếu, từ chối nếu lệch quá ngưỡng cho phép, thay vì tin tưởng tuyệt đối số client gửi lên.
- Server tự set: `id` (sinh mới), `createdAt` (giờ hiện tại server), `orderStatus: "pending"`, `paymentStatus: "unpaid"` — client **không** gửi 3 field này khi tạo đơn.

**Response `201 Created`** — trả về đơn hàng đầy đủ (đã có `id`, `createdAt`, `orderStatus`, `paymentStatus`), schema giống mục 8.1.

**Response lỗi `422 Unprocessable Entity`**
```json
{ "error": { "code": "EMPTY_CART", "message": "Chưa có món nào trong đơn" } }
```

### 8.4. `PATCH /orders/:id/status`
Đổi trạng thái xử lý đơn — dùng ở dropdown badge tab "Hôm Nay" và luồng bếp.

**Request**
```json
{ "orderStatus": "preparing" }
```
**Response `200 OK`** — trả về đơn hàng đầy đủ sau khi cập nhật.

**Response lỗi `400 Bad Request`** nếu giá trị không nằm trong enum hợp lệ.

### 8.5. `PATCH /orders/:id/payment-status`
**Request**
```json
{ "paymentStatus": "paid" }
```
**Response `200 OK`** — trả về đơn hàng đầy đủ sau khi cập nhật.

> **Ràng buộc nghiệp vụ quan trọng:** tab "Lịch Sử" trên UI chỉ cho xem, **không** hiển thị dropdown sửa cho các đơn không phải hôm nay — đây là giới hạn ở tầng UI. Nếu muốn chặn luôn ở tầng API (phòng trường hợp gọi thẳng API bằng công cụ khác), có thể cân nhắc từ chối `PATCH .../status` và `.../payment-status` với `409 Conflict` khi `createdAt` của đơn không phải ngày hiện tại. Đây là tuỳ chọn bảo mật thêm, hiện UI không có bước gọi này nên không bắt buộc cho bản đầu.

### 8.6. `DELETE /orders/:id`
Xoá hẳn 1 đơn hàng — dùng ở nút xoá trên từng dòng đơn, tab "Hôm Nay" (Đơn Hàng). Xoá cứng (hard delete) khỏi DB, không phải soft-delete/đổi trạng thái; `order_items` của đơn tự bị xoá theo (`ON DELETE CASCADE`, mục 1.4/V1 migration).

**Response `204 No Content`** — không có body.

**Response lỗi `404 Not Found`** nếu `id` không tồn tại — schema lỗi giống mục 1.2.

> **Ràng buộc nghiệp vụ giống mục 8.4/8.5:** UI chỉ hiện nút xoá ở tab "Hôm Nay" (giới hạn tầng UI, không phải tầng API) — endpoint này không tự giới hạn theo `createdAt`, xoá được cả đơn cũ nếu gọi thẳng API.

---

## 9. Reports (Báo Cáo)

### 9.1. Bối cảnh — thay thế tính toán phía client

`ReportPage.jsx` hiện **tự tính toán ở client** (hàm `useMemo` đọc `GET /orders` rồi tự group) 3 nhóm dữ liệu: KPI (4 số), biểu đồ doanh thu theo ngày (SVG line chart, cố định 7 điểm "7 ngày gần nhất"), và top 5 món bán chạy. Cách này không scale khi số đơn lớn (phải tải toàn bộ lịch sử đơn về trình duyệt mỗi lần mở Báo Cáo), và **không hỗ trợ xem theo tháng** — chỉ có đúng 1 khung nhìn cố định "7 ngày gần nhất", không đổi được.

Endpoint `GET /reports/summary` dưới đây thay thế toàn bộ tính toán đó, hỗ trợ 2 chế độ (`period=day` / `period=month`), và **response được thiết kế khớp 1:1 với phần vẽ biểu đồ SVG đã có sẵn** trong `ReportPage.jsx` (khối `<svg>` tính `points` từ mảng `{label, revenue}`) — khi nối API, chỉ cần thay nguồn dữ liệu của khối `useMemo` bằng response này, **không phải sửa code vẽ chart**.

### 9.2. `GET /reports/summary`

**Query params**

| Param | Bắt buộc | Kiểu | Mô tả |
|---|---|---|---|
| `period` | có | `day` \| `month` | Đơn vị mỗi điểm trên `chart`: 1 điểm/ngày hay 1 điểm/tháng |
| `from` | không | `YYYY-MM-DD` (period=day) hoặc `YYYY-MM` (period=month) | Điểm bắt đầu khoảng thống kê (bao gồm) |
| `to` | không | cùng định dạng `from` | Điểm kết thúc khoảng thống kê (bao gồm) |

Nếu không truyền `from`/`to`, dùng mặc định:
- `period=day` → 7 ngày gần nhất (`to` = hôm nay theo giờ quán, `from` = `to` − 6 ngày) — khớp đúng khung "7 ngày gần nhất" đang hiển thị hiện tại.
- `period=month` → 6 tháng gần nhất (`to` = tháng hiện tại, `from` = `to` − 5 tháng).

Giới hạn khoảng (chống lạm dụng): `period=day` tối đa 90 ngày, `period=month` tối đa 24 tháng giữa `from` và `to`. Vượt quá → `422`.

**Response `200 OK`** (ví dụ `period=day`)
```json
{
  "period": "day",
  "from": "2026-07-02",
  "to": "2026-07-08",
  "totalRevenue": 12650000,
  "totalItems": 284,
  "totalOrders": 96,
  "avgOrder": 131770,
  "chart": [
    { "label": "T5", "date": "2026-07-02", "revenue": 1450000 },
    { "label": "T6", "date": "2026-07-03", "revenue": 1980000 },
    { "label": "T7", "date": "2026-07-04", "revenue": 2200000 },
    { "label": "CN", "date": "2026-07-05", "revenue": 1750000 },
    { "label": "T2", "date": "2026-07-06", "revenue": 1600000 },
    { "label": "T3", "date": "2026-07-07", "revenue": 1890000 },
    { "label": "T4", "date": "2026-07-08", "revenue": 1780000 }
  ],
  "bestSellers": [
    { "name": "Phở bò tái", "count": 183 },
    { "name": "Cơm tấm sườn", "count": 156 }
  ]
}
```

**Response `200 OK`** (ví dụ `period=month`)
```json
{
  "period": "month",
  "from": "2026-02",
  "to": "2026-07",
  "totalRevenue": 78300000,
  "totalItems": 1820,
  "totalOrders": 612,
  "avgOrder": 127940,
  "chart": [
    { "label": "Th2", "date": "2026-02", "revenue": 11200000 },
    { "label": "Th3", "date": "2026-03", "revenue": 13400000 },
    { "label": "Th4", "date": "2026-04", "revenue": 12100000 },
    { "label": "Th5", "date": "2026-05", "revenue": 14500000 },
    { "label": "Th6", "date": "2026-06", "revenue": 14400000 },
    { "label": "Th7", "date": "2026-07", "revenue": 12650000 }
  ],
  "bestSellers": [
    { "name": "Phở bò tái", "count": 940 },
    { "name": "Cơm tấm sườn", "count": 812 }
  ]
}
```

**Field**

| Field | Kiểu | Mô tả |
|---|---|---|
| `period`, `from`, `to` | string | Echo lại đúng tham số đã áp dụng (kể cả khi dùng giá trị mặc định) — để UI hiển thị đúng khung thời gian đang xem |
| `totalRevenue` | long (VND) | Tổng `total` của các đơn khớp điều kiện (xem quy tắc tính ở 9.3) |
| `totalItems` | int | Tổng `quantity` của tất cả `items` trong các đơn khớp điều kiện |
| `totalOrders` | int | Số đơn khớp điều kiện |
| `avgOrder` | long (VND) | `round(totalRevenue / totalOrders)`, = `0` nếu `totalOrders = 0` |
| `chart` | array | Mảng điểm vẽ biểu đồ — **giữ nguyên tên field `label`/`revenue`** để khớp code vẽ SVG hiện tại (`d.label`, `d.revenue`) |
| `chart[].label` | string | Nhãn hiển thị trên trục X — xem quy tắc format ở 9.4 |
| `chart[].date` | string | `YYYY-MM-DD` (period=day) hoặc `YYYY-MM` (period=month) — dữ liệu máy đọc, UI hiện tại chưa dùng nhưng trả sẵn cho tính năng drill-down sau này |
| `chart[].revenue` | long (VND) | Doanh thu của riêng ngày/tháng đó |
| `bestSellers` | array | Top 5 món bán chạy nhất **trong khoảng `from..to`** (không phải all-time), sort giảm dần theo `count` |
| `bestSellers[].name` | string | Tên món (snapshot từ `OrderItem.name`, không phải tra `Product` hiện tại — món có thể đã đổi tên/bị xoá) |
| `bestSellers[].count` | int | Tổng `quantity` đã bán trong khoảng thời gian |

### 9.3. Quy tắc tính toán (bắt buộc, để số liệu khớp nghiệp vụ)

- **Loại trừ đơn có `orderStatus = canceled`** khỏi mọi số liệu (`totalRevenue`, `totalItems`, `totalOrders`, `avgOrder`, từng điểm `chart`, `bestSellers`) — đơn đã huỷ không phải doanh thu thật. *Đây là điểm cố ý khác với logic client hiện tại* (đang cộng luôn cả đơn huỷ do tính trực tiếp từ toàn bộ `GET /orders` không lọc) — khi chuyển sang backend phải sửa đúng, không copy nguyên lỗi này.
- **`totalRevenue` và `chart[].revenue` chỉ tính đơn có `paymentStatus = paid` VÀ `orderStatus = completed`** (cả 2 điều kiện, không phải 1 trong 2) — đơn chưa thanh toán hoặc chưa hoàn thành (dù đã thanh toán trước) đều không cộng vào doanh thu; doanh thu phản ánh đơn đã giao xong và đã thực thu tiền. `avgOrder = totalRevenue / totalOrders` vẫn giữ nguyên công thức (lấy doanh thu đã lọc chia cho tổng số đơn chưa huỷ, kể cả đơn chưa đủ điều kiện tính doanh thu).
- **`totalItems`, `totalOrders`, `bestSellers` không lọc theo `paymentStatus`/`orderStatus` (ngoài loại `canceled`)** — vẫn tính trên mọi đơn chưa huỷ, vì đây là số liệu về sản lượng bán/số đơn, không phải dòng tiền.
- **Gộp nhóm theo ngày/tháng tính theo timezone `app.timezone`** (`Asia/Ho_Chi_Minh`, đã cấu hình sẵn trong `application.yml`), **không dùng UTC** — vì `createdAt` lưu dạng UTC `Instant`, nếu group theo ngày UTC sẽ lệch ngày so với giờ thực tế khách đặt đơn (đặc biệt đơn đặt buổi tối, UTC+7 làm ngày UTC bị lùi lại 1 ngày).
- **Không bỏ điểm nào trong `chart`** dù ngày/tháng đó không có đơn — vẫn trả điểm với `revenue: 0`, giữ đủ số điểm theo khoảng `from..to` (khớp hành vi client hiện tại luôn vẽ đủ 7 điểm).

### 9.4. Quy tắc format `label`

| `period` | Format | Giá trị hợp lệ (đúng thứ tự, đúng chữ) |
|---|---|---|
| `day` | Viết tắt thứ tiếng Việt | `CN, T2, T3, T4, T5, T6, T7` (CN = Chủ Nhật; tính theo `date.getDayOfWeek()`, Chủ Nhật = ngày đầu tuần kiểu VN) |
| `month` | `Th{n}` | `Th1` .. `Th12` (không có số 0 đứng đầu, vd tháng 7 → `Th7` không phải `Th07`) |

Đây là 2 bộ nhãn **frontend đã hard-code sẵn** (`WEEKDAY_LABELS` trong `ReportPage.jsx`) — backend phải trả đúng chuỗi này để không phải viết thêm logic map nhãn ở client.

### 9.5. Lỗi

| Tình huống | Status | code |
|---|---|---|
| Thiếu `period` hoặc giá trị khác `day`/`month` | 400 | `INVALID_REQUEST` |
| `from`/`to` sai định dạng ngày | 400 | `INVALID_REQUEST` |
| `from` sau `to` | 422 | `VALIDATION_ERROR` |
| Khoảng `from..to` vượt giới hạn (90 ngày / 24 tháng) | 422 | `VALIDATION_ERROR` |

Yêu cầu `Authorization: Bearer <token>` như mọi endpoint khác (không public).

---

## 10. Khuyến nghị mở rộng (không bắt buộc cho UI hiện tại)

Các mục dưới đây **không** được UI hiện tại gọi tới, chỉ nêu ra để cân nhắc nếu scope backend mở rộng sau này:

- **`PATCH /products/:id`** — sửa món ăn (đổi tên/giá/danh mục). UI hiện chỉ có thêm/xoá, chưa có nút "Sửa".
- **`PATCH /categories/:key`** — sửa danh mục.
- **`period=week`** cho `GET /reports/summary` — thiết kế ở mục 9 mới hỗ trợ `day`/`month` theo đúng yêu cầu hiện tại; có thể thêm `week` sau theo cùng khuôn mẫu (`chart` 1 điểm/tuần, nhãn dạng `Tuần 27`...) nếu cần.
- **Refresh token / rotate token** — hiện chỉ có access token với `expiresAt` cố định 8 tiếng, hết hạn phải đăng nhập lại thủ công.
- **Phân quyền theo `role`** — `user.role` đã có trong response login (`"admin"`) nhưng UI hiện chưa có màn hình/hành vi nào phân biệt quyền theo role.
