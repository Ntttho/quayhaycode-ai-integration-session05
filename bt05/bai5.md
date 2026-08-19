# BÁO CÁO KẾT QUẢ SÁNG TẠO NÂNG CAO - THIẾT KẾ TRỢ LÝ ẢO CRM & ÁP DỤNG VOUCHER

---

## PHẦN 1: TÓM TẮT YÊU CẦU ĐỀ BÀI

Xây dựng hệ thống **CRM Support Agent** cho R-Hotels sử dụng công nghệ Spring AI kết hợp mô hình GPT-4o-mini thực hiện quy trình nghiệp vụ:
1. Tiếp nhận yêu cầu áp dụng voucher tốt nhất vào hóa đơn cụ thể (Ví dụ: `HD999`).
2. Tự động tìm kiếm lịch sử hội thoại (`ChatMemory`) để xác định định danh khách hàng (Ví dụ: `KH888`). Nếu không tìm thấy, chủ động yêu cầu khách hàng cung cấp trước khi tiến hành.
3. Khi có CustomerID, thực hiện gọi **Tool 1** (`getCustomerVouchers`) lấy các mã ưu đãi hợp lệ.
4. Tự động so sánh, tính toán chọn ra mã giảm giá ưu việt nhất (phần trăm khấu trừ cao nhất).
5. Thực hiện gọi **Tool 2** (`applyVoucherToInvoice`) cập nhật hóa đơn trực tiếp vào cơ sở dữ liệu.
6. Trả lời bằng ngôn ngữ tự nhiên thông minh cho khách hàng, kiểm soát tất cả các trường hợp lỗi nghiệp vụ an toàn (Hóa đơn đã trả tiền, voucher hết hạn) và phản hồi phòng vệ không làm crash hệ thống.

---

## PHẦN 2: KỊCH BẢN GIẢ LẬP HỘI THOẠI TRÊN HỆ THỐNG

### Cuộc trò chuyện 1: Chưa cung cấp thông tin danh tính
- **User**: *"Áp dụng giúp tôi mã giảm giá tốt nhất của tôi vào đơn đặt phòng mã HD999 nhé."*
- **Prompt gửi tới LLM**: Chứa toàn bộ nội dung chat hiện tại kèm system prompt yêu cầu lấy thông tin ID.
- **AI Agent Response**: *"Chào quý khách! Tôi rất sẵn lòng hỗ trợ áp dụng mã giảm giá tốt nhất cho đơn đặt phòng HD999 của bạn. Để thực hiện điều này, xin vui lòng cung cấp mã khách hàng (Customer ID) của quý khách được không ạ?"*

### Cuộc trò chuyện 2: Khách hàng cung cấp mã danh tính (Tiếp tục Session)
- **User**: *"À tôi quên mất, mã của tôi là KH888 nhé."*
- **AI Agent Workflow (Chaining)**:
  1. AI nhận dạng được `customerId` = `KH888` từ ngữ cảnh và `invoiceId` = `HD999` từ lịch sử.
  2. Trợ lý gọi **Tool 1**: `getCustomerVouchers(customerId="KH888")`.
  3. Kết quả Tool 1 trả về danh sách: `VIP20` (giảm 20%), `WELCOME10` (giảm 10%), và `EXPIRED5` (đã hết hạn).
  4. AI phân tích: Loại trừ `EXPIRED5`, so sánh `VIP20` (20%) > `WELCOME10` (10%) -> Chọn `VIP20`.
  5. Trợ lý tiếp tục gọi **Tool 2**: `applyVoucherToInvoice(invoiceId="HD999", voucherCode="VIP20")`.
  6. Tool 2 áp dụng thành công, tính toán giá trị hóa đơn từ 1000.0$ giảm xuống 800.0$.
- **AI Agent Response**: *"Tuyệt vời! Tôi đã kiểm tra và tìm thấy mã giảm giá tốt nhất của bạn là **VIP20** (giảm 20%). Tôi đã áp dụng thành công mã này vào hóa đơn **HD999**. Trị giá ban đầu của hóa đơn là **$1,000.0**, nay giảm chỉ còn **$800.0**! Chúc bạn có một kỳ nghỉ thật tuyệt vời tại R-Hotels!"*

### Cuộc trò chuyện 3: Kiểm soát lỗi nghiệp vụ (Hóa đơn đã thanh toán)
- **User**: *"Áp dụng hộ tôi mã của KH888 vào hóa đơn HD777 với."*
- **AI Agent Workflow (Chaining)**:
  1. Gọi **Tool 1**: Tìm thấy `VIP20` là tốt nhất.
  2. Gọi **Tool 2**: `applyVoucherToInvoice(invoiceId="HD777", voucherCode="VIP20")`.
  3. Tool 2 phát hiện `HD777` có trạng thái `PAID` và phản hồi thông báo an toàn: *"Cannot apply voucher. Invoice HD777 has already been paid."*
- **AI Agent Response**: *"Rất tiếc, hóa đơn **HD777** đã được thanh toán từ trước nên hệ thống không thể áp dụng thêm mã giảm giá **VIP20**. Nếu bạn có hóa đơn nào khác chưa thanh toán, hãy cho tôi biết nhé!"*

---

## PHẦN 3: SƠ ĐỒ LUỒNG XỬ LÝ DỮ LIỆU (ASCII FLOW DIAGRAM)

```text
+--------------------+             +----------------------+            +-----------------------+
|                    |  Request    |                      |            |                       |
|    Customer/User   |------------>|  CrmChatController   |------------|  ChatMemory (In Mem)  |
|                    |<------------|                      |<-----------|                       |
+--------------------+  Response   +----------------------+ Read/Write +-----------------------+
                                              | 
                                              | Prompt / Orchestrate
                                              v
                                   +----------------------+
                                   |      Spring AI       |
                                   |    (GPT-4o-mini)     |
                                   +----------------------+
                                     /                  \
                      1. Call Tool  /                    \ 2. Call Tool
                      (If KH is    /                      \ (Selects Best Voucher)
                      identified) /                        \
                                 v                          v
                      +----------------------+      +-------------------------+
                      | getCustomerVouchers  |      |  applyVoucherToInvoice  |
                      +----------------------+      +-------------------------+
                                 |                               |
                                 v                               v
                      +-------------------------------------------------------+
                      |                       CrmService                      |
                      |            (Mock In-Memory DB & Guard Checks)         |
                      +-------------------------------------------------------+
```

---

## PHẦN 4: GIẢI TRÌNH GIẢI PHÁP TÍCH HỢP (TOOL CHAINING IN SPRING AI)

Một trong những năng lực vượt trội của Spring AI là khả năng thiết lập chuỗi gọi công cụ liên tiếp (**Tool Chaining**) một cách hoàn toàn tự động thông qua mô hình lý luận (Reasoning loop) của LLM mà không cần lập trình viên phải viết code rẽ nhánh phức tạp. Quy trình diễn ra như sau:

1. **Khai báo Chức năng (Function Registration)**: Chúng tôi khai báo các tool dưới dạng các Spring Bean trả về định dạng chuẩn của Java `Function<Request, Response>`. Việc chú thích thông tin mô tả chi tiết bằng `@Description` giúp AI nắm bắt rõ chức năng của từng tool, cấu trúc tham số đầu vào và kiểu dữ liệu trả về.
2. **Tự động Trích xuất Thông tin đa bước (Multi-turn Tool Calling)**:
   - Khi nhận được yêu cầu của khách hàng, Spring AI gửi danh sách metadata của các công cụ cho OpenAI.
   - LLM nhận định rằng nó không thể tính toán voucher nếu chưa gọi `getCustomerVouchers`. Do đó, nó phát ra một yêu cầu gọi công cụ (tool call) với tham số `customerId` được trích xuất từ lịch sử hội thoại.
   - Spring AI Framework chặn yêu cầu này, thực thi cục bộ mã nguồn Java của Tool 1 tại `CrmService` và nạp kết quả danh sách các mã voucher trực tiếp vào ngữ cảnh hội thoại của LLM.
3. **Liên kết Dữ liệu (State Chaining) trong cùng một lượt chạy**:
   - Mô hình AI nhận lại payload kết quả của Tool 1 (dạng JSON chứa danh sách các voucher: VIP20, WELCOME10, EXPIRED5).
   - Bằng năng lực suy luận logic, AI tiến hành lọc bỏ mã hết hạn `EXPIRED5` và xác định `VIP20` sở hữu phần trăm ưu đãi lớn nhất (20% > 10%).
   - Mà không cần can thiệp từ người dùng, LLM lập tức sinh ra một yêu cầu gọi công cụ thứ 2 là `applyVoucherToInvoice` truyền tham số gồm `invoiceId` (HD999) lấy từ bộ nhớ hội thoại và `voucherCode` vừa chọn được (VIP20).
   - Spring AI tiếp tục định tuyến và gọi tiếp Tool 2. Trạng thái cơ sở dữ liệu được cập nhật thành công.
4. **Tổng hợp Kết quả Cuối cùng**:
   - Sau khi cả hai công cụ hoàn thành chuỗi thực thi mượt mà, LLM nhận kết quả trả về của Tool 2 (số tiền cũ, số tiền mới sau khi áp mã, thông điệp thành công). Nó biên dịch toàn bộ dữ liệu này thành một câu trả lời thân thiện, lịch sự và tự nhiên nhất gửi tới khách hàng.
