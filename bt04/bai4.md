# BÁO CÁO KẾT QUẢ BÀI TẬP 4: THIẾT KẾ CHATMEMORY BỀN VỮNG CHO BOOKING AGENT

- **Họ và tên**: Nguyễn Văn A
- **Mã sinh viên**: nguyen0605_PTIT-HCM-059
- **Môn học**: Kỹ năng ứng dụng AI
- **Mức độ hoàn thành**: Giỏi (Tích hợp JdbcChatMemory với MySQL hoàn chỉnh)

---

## PHẦN 1: Tóm tắt yêu cầu đề bài
Hệ thống Booking Agent của khách sạn R-Hotels gặp sự cố mất lịch sử hội thoại khi triển khai lên Cloud (môi trường sản xuất) với nhiều Kubernetes Pods đứng sau một Load Balancer. Nguyên nhân được xác định là do hệ thống ban đầu sử dụng `InMemoryChatMemory`, chỉ lưu trữ cục bộ trên RAM của từng JVM đơn lẻ. 

**Yêu cầu:**
- Thay thế hoàn toàn `InMemoryChatMemory` bằng `JdbcChatMemory` để lưu trữ dữ liệu tập trung vào MySQL.
- Cấu hình Spring Boot và Spring AI tích hợp đồng bộ lịch sử hội thoại.
- Tối ưu hóa API Controller để xử lý và phân tách an toàn (Session-safety) thông qua `conversationId` động (tự động phát sinh UUID nếu chưa có).
- Giải thích chi tiết kiến trúc đồng bộ dữ liệu khi hệ thống scale-out.

---

## PHẦN 2: Giả lập cuộc hội thoại và giải pháp từ AI
Toàn bộ quá trình định hướng thiết kế và mã nguồn được xây dựng thông qua trao đổi chặt chẽ với AI:
- **Yêu cầu (Prompt) gửi AI:** Đóng vai trò là kiến trúc sư Spring Boot & AI, hãy thiết kế giải pháp cấu hình `JdbcChatMemory` kết nối tới CSDL MySQL. Viết logic phòng thủ trong REST Controller tự động sinh UUID khi không nhận được `conversationId` từ Client, kết nối thông qua `MessageChatMemoryAdvisor`.
- **Phản hồi của AI:** Đã phân tích kiến trúc stateless của cụm Kubernetes Pods và cung cấp toàn bộ mã nguồn Java bao gồm `DatabaseChatMemoryConfig`, `BookingAgentController`, tập tin SQL schema tạo bảng `chat_history` và phân tích ưu điểm của cơ chế tập trung này.

---

## PHẦN 3: Thuyết minh kiến trúc đồng bộ dữ liệu & Khả năng Scale-out

### 1. Cơ chế đồng bộ dữ liệu
- Khi Client gửi request chat kèm `conversationId`, Load Balancer định tuyến ngẫu nhiên đến bất kỳ Pod nào (`Pod-1`, `Pod-2`, `Pod-3`).
- `MessageChatMemoryAdvisor` can thiệp trước khi gọi LLM API để tải toàn bộ lịch sử trò chuyện tương ứng với `conversationId` từ bảng `chat_history` trong cơ sở dữ liệu MySQL tập trung.
- Sau khi LLM trả về câu trả lời, `MessageChatMemoryAdvisor` tự động ghi nhận tin nhắn mới của người dùng và câu trả lời của AI vào MySQL trước khi trả dữ liệu về cho Client.

### 2. Ưu điểm nổi bật khi Scale-out (Đa máy chủ)
- **Stateless Backend Nodes:** Các container của Spring Boot không còn giữ trạng thái (state) của cuộc hội thoại trong RAM. Việc mất hoặc khởi động lại (restart) bất kỳ Pod nào không còn ảnh hưởng đến trải nghiệm của khách hàng.
- **Session Safety:** Sử dụng khóa ngoại hoặc trường chỉ định `conversation_id` giúp phân tách tuyệt đối dữ liệu giữa các luồng hội thoại khác nhau của khách hàng.
- **Tích hợp hạ tầng dễ dàng:** CSDL MySQL tập trung hoặc các mô hình RDS Cloud giúp đảm bảo tính sẵn sàng cao (High Availability), hỗ trợ đọc ghi số lượng lớn đồng thời.