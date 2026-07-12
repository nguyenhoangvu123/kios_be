POS Quán Ăn — Backend (Java Spring Boot)
Backend cho app `kios/` (frontend React đã xong). API implement đúng theo `../API_SPEC.md` ở gốc project — đó là nguồn chân lý duy nhất cho endpoint, request/response schema, enum, mã lỗi. Nếu code và `API_SPEC.md` lệch nhau, sửa code cho khớp `API_SPEC.md`, không tự đổi schema.

Stack: Java 21, Spring Boot 3.x, Maven, PostgreSQL + Spring Data JPA, Flyway (migration), Spring Security + JWT, MapStruct, Lombok, Jakarta Bean Validation.

# QUY TẮC KIẾN TRÚC QUAN TRỌNG

Kiến trúc phân lớp nghiêm ngặt: **Controller → Service (interface + Impl) → Repository → Entity**. Một request luôn đi qua đủ 3 lớp theo đúng thứ tự, không lớp nào được nhảy cóc.

- **Controller**: chỉ nhận request, validate (`@Valid`), gọi đúng 1 method của Service interface, map kết quả sang Response DTO, trả về. **Không được chứa business logic, không tự query DB, không tự throw exception nghiệp vụ** (chỉ có validate input cơ bản qua annotation).
- **Service**: toàn bộ business logic nằm ở đây (tính tổng tiền, validate nghiệp vụ, điều phối nhiều repository...). Luôn khai báo dưới dạng **interface** (`ProductService`) + implementation riêng (`ProductServiceImpl`) trong package con `impl/`. Controller **luôn phụ thuộc vào interface**, không bao giờ `new` hay autowire thẳng class Impl.
- **Repository**: chỉ là `interface extends JpaRepository<Entity, ID>`, thêm query method (derived query hoặc `@Query`) khi cần. **Không chứa business logic**, không format dữ liệu trả về UI.
- **Entity**: model JPA thuần, không map trực tiếp ra JSON response (không dùng Entity làm response body).
- **DTO tách biệt hoàn toàn khỏi Entity**: mỗi resource có `XxxRequest` (input) và `XxxResponse` (output) riêng trong `dto/request` và `dto/response`. Chuyển đổi Entity ↔ DTO qua **MapStruct mapper** (`XxxMapper`), không viết tay từng field trong Service.
- **Exception**: nghiệp vụ ném custom exception (`NotFoundException`, `ValidationException`, `InvalidCredentialsException`...), bắt tập trung ở **1 `GlobalExceptionHandler`** (`@RestControllerAdvice`) duy nhất, map ra đúng format lỗi trong mục 1.2 của `API_SPEC.md`:
  ```json
  { "error": { "code": "NOT_FOUND", "message": "Không tìm thấy đơn hàng" } }
  ```
  Không bao giờ để lỗi thô (stack trace, lỗi mặc định của Spring) lọt ra response.

# SOLID áp dụng cụ thể (không phải khẩu hiệu suông)

- **S — Single Responsibility**: mỗi class 1 lý do để thay đổi. Ví dụ tách riêng `OrderService` (nghiệp vụ đơn hàng) và `OrderPricingService` (tính subtotal/VAT/total) thay vì nhồi hết vào 1 class. Mapper chỉ lo convert, không validate; Validator chỉ lo validate, không convert.
- **O — Open/Closed**: những chỗ nghiệp vụ dễ đổi (tính thuế/VAT, tính khuyến mãi sau này) viết qua interface/strategy để thêm cách tính mới bằng cách thêm class mới, không sửa class cũ. Ví dụ `interface PricingStrategy { long calculateTotal(Order order, BigDecimal vatRate); }`.
- **L — Liskov Substitution**: mọi implementation của 1 interface Service phải dùng thay thế nhau được mà không phá hành vi (không được override rồi throw `UnsupportedOperationException` cho method cha định nghĩa).
- **I — Interface Segregation**: không gộp toàn bộ nghiệp vụ vào 1 interface khổng lồ (`SuperService` chứa cả product/category/order...). Mỗi resource 1 interface Service riêng, nhỏ và tập trung.
- **D — Dependency Inversion**: **luôn dùng constructor injection** (Lombok `@RequiredArgsConstructor` + field `private final`), không dùng field injection (`@Autowired` trên field). Controller/Service phụ thuộc vào interface, Spring tự inject implementation lúc runtime.

# Cấu trúc thư mục (package theo layer, class theo resource)

```
backend/
├── pom.xml
├── src/main/java/com/cona/pos/
│   ├── PosApplication.java
│   ├── config/                  # SecurityConfig, CorsConfig, OpenApiConfig, JacksonConfig...
│   ├── controller/               # AuthController, ProductController, CategoryController,
│   │                             # TableController, SettingsController, OrderController
│   ├── service/
│   │   ├── ProductService.java           # interface
│   │   ├── OrderService.java             # interface
│   │   ├── ...
│   │   └── impl/
│   │       ├── ProductServiceImpl.java
│   │       ├── OrderServiceImpl.java
│   │       └── ...
│   ├── repository/                # ProductRepository, CategoryRepository, OrderRepository...
│   ├── entity/                    # Product, Category, TableEntity, Order, OrderItem, StoreSettings, User
│   ├── dto/
│   │   ├── request/               # LoginRequest, CreateProductRequest, CreateOrderRequest,
│   │   │                          # UpdateOrderStatusRequest, PatchSettingsRequest...
│   │   └── response/              # ProductResponse, CategoryResponse, OrderResponse,
│   │                              # LoginResponse, ApiErrorResponse...
│   ├── mapper/                    # ProductMapper, CategoryMapper, OrderMapper (MapStruct)
│   ├── exception/
│   │   ├── NotFoundException.java
│   │   ├── ValidationException.java
│   │   ├── InvalidCredentialsException.java
│   │   └── GlobalExceptionHandler.java
│   ├── security/                  # JwtService, JwtAuthFilter, SecurityUser, CustomUserDetailsService
│   └── common/                    # ApiError, enum OrderStatus/PaymentStatus/PaymentMethod/OrderType
└── src/main/resources/
    ├── application.yml
    └── db/migration/              # Flyway: V1__init.sql, V2__seed_categories.sql...
```

Lý do chọn package-theo-layer (không phải package-theo-feature): scope hiện tại nhỏ (6 resource: auth, product, category, table, settings, order), package-theo-layer giúp thấy ngay toàn bộ Controller/Service/Repository cùng chỗ, dễ đối chiếu 1:1 với bảng endpoint trong `API_SPEC.md`. Nếu sau này số resource tăng nhiều (>15), cân nhắc chuyển sang package-theo-feature (`product/`, `order/`... mỗi package có đủ controller/service/repository riêng).

# Naming convention

| Layer | Convention | Ví dụ |
|---|---|---|
| Controller | `XxxController`, method đặt tên theo hành động | `OrderController.createOrder()` |
| Service interface | `XxxService` | `OrderService` |
| Service impl | `XxxServiceImpl` (package con `impl/`) | `OrderServiceImpl` |
| Repository | `XxxRepository extends JpaRepository<Xxx, ID>` | `OrderRepository` |
| Entity | Danh từ số ít, không hậu tố | `Order`, `Product` (trừ `TableEntity` vì `Table` trùng tên JPA annotation) |
| Request DTO | `XxxRequest` | `CreateOrderRequest`, `UpdateOrderStatusRequest` |
| Response DTO | `XxxResponse` | `OrderResponse` |
| Mapper | `XxxMapper` (MapStruct `@Mapper(componentModel = "spring")`) | `OrderMapper` |
| Exception | Hậu tố `Exception`, implement `ApiException` chung có `code` + `httpStatus` | `NotFoundException` |

# Quy tắc viết API (bám sát API_SPEC.md tuyệt đối)

- Base path: `/api/v1`, toàn bộ response `application/json`.
- Response **không bọc envelope** — endpoint trả list trả thẳng JSON array `[...]`, trả object trả thẳng `{...}`, chỉ lỗi mới bọc trong `{ "error": {...} }`. Không tự thêm field `data`/`success`/`meta` không có trong spec.
- Enum bắt buộc đúng chữ và đúng giá trị trong mục 1.3 của `API_SPEC.md`: `orderStatus` (`pending|received|preparing|completed|canceled`), `paymentStatus` (`unpaid|paid`), `paymentMethod` (`cash|bank`), `orderType` (chuỗi tiếng Việt nguyên văn `"Tại bàn"|"Mang về"|"Giao đi"`, **không** enum tiếng Anh).
- Field định danh Category là **`key`**, không phải `id` (frontend dùng thẳng field này, đổi tên là vỡ tích hợp — xem mục 5 `API_SPEC.md`).
- Tiền VND: kiểu số nguyên (`long`/`Long` phía Java), không bao giờ trả string có định dạng `"55.000 ₫"`.
- Ngày giờ: `Instant`/`OffsetDateTime` serialize ra ISO-8601 UTC (`2026-07-06T09:24:00.000Z`) — cấu hình Jackson `WRITE_DATES_AS_TIMESTAMPS=false` + module `jsr310`.
- Mọi endpoint trừ `POST /auth/login` bắt buộc `Authorization: Bearer <token>`, thực hiện qua `JwtAuthFilter` (`OncePerRequestFilter`) + `SecurityFilterChain`, không tự check token thủ công trong từng Controller.
- Validate input bằng annotation Jakarta Bean Validation (`@NotBlank`, `@Positive`, `@Min`/`@Max`...) ngay trên Request DTO + `@Valid` ở Controller; `GlobalExceptionHandler` bắt `MethodArgumentNotValidException` → map ra `422` theo format lỗi chuẩn, không viết if-else validate tay trong Controller.
- `POST /orders`: Service phải **tự tính lại `total`** từ `items` + `vatRate` hiện tại (đọc từ `StoreSettings`), so khớp với `total` client gửi lên trong ngưỡng sai số cho phép (làm tròn) — đúng khuyến nghị bảo mật ở mục 8.3 `API_SPEC.md`, không tin tưởng tuyệt đối số client gửi.

# Database & migration

- Dùng **Flyway**, mọi thay đổi schema là 1 file migration mới (`V{n}__mo_ta.sql`), không sửa migration cũ đã chạy.
- Bảng tối thiểu: `users`, `products`, `categories`, `tables`, `store_settings` (1 row duy nhất), `orders`, `order_items` (bảng con của `orders`, lưu snapshot `name`/`price` tại thời điểm đặt — **không** foreign key sang `products` để giá cũ không đổi khi sản phẩm gốc bị sửa/xoá, đúng nguyên tắc snapshot ở mục 1.4 `API_SPEC.md`).
- Seed dữ liệu mẫu (món ăn, danh mục, bàn mặc định) bằng migration riêng (`V2__seed_default_data.sql`), không hardcode trong code Java.

# Testing

- Mỗi Service phải có unit test riêng: mock Repository bằng Mockito, test business logic thuần (không khởi Spring context) — đặt cạnh class gốc theo package, hậu tố `XxxServiceImplTest`.
- Mỗi Controller có test bằng `@WebMvcTest` + `MockMvc`, mock Service qua `@MockBean`, kiểm cả case thành công và case lỗi (401/404/422) đúng format response.
- Test tích hợp end-to-end (`@SpringBootTest`, DB thật qua Testcontainers Postgres) cho các luồng quan trọng: đăng nhập, tạo đơn hàng, đổi trạng thái đơn — không bắt buộc cho mọi endpoint, ưu tiên luồng có tính tiền/tính trạng thái.

# Quy tắc làm việc

- Mỗi lần chỉ làm trọn 1 resource (vd xong toàn bộ Category: entity → repository → service → mapper → controller → test) rồi mới sang resource tiếp theo, theo đúng thứ tự bảng mục 2 trong `API_SPEC.md`.
- Không tự thêm endpoint/field ngoài `API_SPEC.md`. Nếu thấy cần bổ sung, viết vào mục 9 "Khuyến nghị mở rộng" của `API_SPEC.md` trước, không âm thầm thêm vào code.
- Secret (JWT signing key, mật khẩu DB) đọc từ biến môi trường qua `application.yml` (`${JWT_SECRET}`...), không hardcode trong source.
