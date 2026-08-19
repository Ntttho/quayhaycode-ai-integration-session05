# BÁO CÁO: LẬP TRÌNH PHÒNG THỦ CHỐNG ẢO TƯỞNG THAM SỐ TRONG SPRING AI

- **Học viên:** Nguyễn Văn A (Mã số: nguyen0605)
- **Lớp:** Kỹ năng ứng dụng AI (PTIT-HCM-059)
- **Bài tập:** Bài 3: Đọc hiểu & Dò lỗi - Lập trình phòng thủ chống ảo tưởng tham số

---

## PHẦN 1: TIÊU ĐỀ BÀI TẬP & TÓM TẮT YÊU CẦU

### 1.1 Tiêu đề
Thiết kế bản vá an toàn theo tiêu chuẩn doanh nghiệp phòng chống lỗi runtime và ảo tưởng tham số của mô hình ngôn ngữ lớn (LLM) cho chức năng kiểm tra phòng trống tại R-Hotels.

### 1.2 Tóm tắt yêu cầu
- **Bối cảnh:** Phương thức kiểm tra phòng cũ sử dụng tham số thô (`String checkIn`, `String checkOut`, `String roomType`) liên tục gây sập luồng API (HTTP 500) do lỗi `NullPointerException` (thiếu dữ liệu), `DateTimeParseException` (sai định dạng ngày), hoặc logic ngày không hợp lệ khiến hệ thống ném ra `IllegalArgumentException` làm gián đoạn Spring AI Engine.
- **Giải pháp lập trình phòng thủ:**
  1. Đóng gói tham số đầu vào bằng Java Record `RoomCheckRequest` để tự động hóa đặc tả JSON Schema chặt chẽ.
  2. Đóng gói kết quả đầu ra bằng Java Record `RoomCheckResponse` chứa các trường trạng thái thành công (`isSuccess`), trạng thái phòng (`isAvailable`), giá phòng (`pricePerNight`), và thông điệp hướng dẫn chi tiết (`message`).
  3. Thực hiện kiểm chứng dữ liệu nhiều lớp (Null check, Regex format check, Logical range check).
  4. Tuyệt đối không ném ra Exception làm gián đoạn luồng AI. Thay vào đó, trả về mã trạng thái lỗi rõ ràng để LLM đọc và tự tương tác lại với người dùng yêu cầu chỉnh sửa thông tin.

---

## PHẦN 2: GIẢ LẬP CUỘC TRÒ CHUYỆN VỚI AI VÀ GIẢI TRÌNH GIẢI PHÁP

### 2.1 Prompt đã gửi cho AI để giải quyết bài toán
```text
Chào AI, tôi đang có một API Spring AI Tool phục vụ kiểm tra phòng khách sạn. Phương thức Java hiện tại nhận vào 3 String và trực tiếp xử lý parse LocalDate, so sánh ngày, và kiểm tra phòng. Tuy nhiên, nó liên tục ném ra NullPointerException, DateTimeParseException và IllegalArgumentException làm crash toàn bộ kết nối của Spring AI Engine và trả về lỗi HTTP 500 cho người dùng.

Hãy giúp tôi:
1. Phân tích chi tiết các điểm yếu bảo mật và lỗi logic của mã nguồn hiện tại.
2. Thiết kế giải pháp lập trình phòng thủ hoàn chỉnh.
3. Viết lại mã nguồn Java bằng các Record RoomCheckRequest và RoomCheckResponse.
4. Đảm bảo validate kỹ lưỡng bằng regex, null-safety, và không ném Exception ra ngoài để AI có thể tự động hỏi lại người dùng khi có lỗi.
```

### 2.2 Tóm tắt phản hồi của AI
- **Nhận diện điểm yếu:** AI đã chỉ rõ việc sử dụng tham số String tự do khiến LLM dễ dàng truyền các chuỗi trống hoặc sai định dạng ngày. Các Exception không được bắt giữ khiến Spring AI Thread bị ngắt đột ngột.
- **Đề xuất giải pháp:** 
  - Sử dụng Java Record kết hợp với `@JsonPropertyDescription` để cung cấp siêu dữ liệu (metadata) rõ ràng cho LLM giúp giảm thiểu ảo tưởng tham số (Hallucination) ngay từ bước sinh tham số.
  - Tạo cấu trúc kiểm soát lỗi tập trung trong phương thức kiểm tra phòng, bắt toàn bộ ngoại lệ tiềm ẩn và chuyển đổi chúng thành dạng phản hồi thông tin lỗi thân thiện.
  - Thiết kế quy trình Validation 4 bước: Null/Blank Check -> Regex format check (`\\d{4}-\\d{2}-\\d{2}`) -> Date range validation -> Business rule processing.
- **Kết quả code sinh ra:** Đạt chất lượng doanh nghiệp, phân tách rõ ràng cấu trúc DTO/Record và dịch vụ xử lý logic.