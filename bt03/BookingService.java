package com.rhotels.booking.service;

import com.rhotels.booking.dto.RoomCheckRequest;
import com.rhotels.booking.dto.RoomCheckResponse;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

@Service
public class BookingService {

    // Biểu thức chính quy kiểm tra định dạng ngày YYYY-MM-DD một cách nghiêm ngặt
    private static final Pattern DATE_PATTERN = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");

    /**
     * Phương thức kiểm tra phòng trống thiết kế theo nguyên tắc lập trình phòng thủ (Defensive Programming).
     * Đảm bảo không bao giờ ném ra exception làm gián đoạn luồng API/AI Engine.
     */
    public RoomCheckResponse getRoomAvailability(RoomCheckRequest request) {
        // 1. Kiểm tra đối tượng yêu cầu null
        if (request == null) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Yêu cầu kiểm tra phòng không hợp lệ hoặc rỗng. Vui lòng thử lại.");
        }

        String checkIn = request.checkIn();
        String checkOut = request.checkOut();
        String roomType = request.roomType();

        // 2. Kiểm tra Null/Empty cho từng tham số
        if (checkIn == null || checkIn.trim().isEmpty()) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày nhận phòng (checkIn) bị thiếu hoặc trống. Hãy hỏi người dùng cung cấp thông tin ngày nhận phòng theo định dạng YYYY-MM-DD.");
        }
        if (checkOut == null || checkOut.trim().isEmpty()) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày trả phòng (checkOut) bị thiếu hoặc trống. Hãy hỏi người dùng cung cấp thông tin ngày trả phòng theo định dạng YYYY-MM-DD.");
        }
        if (roomType == null || roomType.trim().isEmpty()) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Loại phòng (roomType) không được để trống. Hãy hỏi người dùng muốn ở loại phòng nào (ví dụ: Deluxe, Standard).");
        }

        // Tránh khoảng trắng thừa ở các đầu chuỗi
        checkIn = checkIn.trim();
        checkOut = checkOut.trim();
        roomType = roomType.trim();

        // 3. Kiểm tra định dạng ngày bằng Regex trước khi Parse (Chống DateTimeParseException)
        if (!DATE_PATTERN.matcher(checkIn).matches()) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày nhận phòng '" + checkIn + "' sai định dạng chuẩn YYYY-MM-DD. Vui lòng yêu cầu khách hàng nhập lại đúng định dạng năm-tháng-ngày.");
        }
        if (!DATE_PATTERN.matcher(checkOut).matches()) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày trả phòng '" + checkOut + "' sai định dạng chuẩn YYYY-MM-DD. Vui lòng yêu cầu khách hàng nhập lại đúng định dạng năm-tháng-ngày.");
        }

        // 4. Parse ngày an toàn và xử lý ngoại lệ nghiệp vụ
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(checkIn);
            end = LocalDate.parse(checkOut);
        } catch (DateTimeParseException e) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Giá trị ngày nhận hoặc trả phòng không tồn tại thực tế (ví dụ: ngày 30 tháng 2). Vui lòng yêu cầu người dùng đính chính ngày hợp lệ.");
        }

        // 5. Kiểm tra logic nghiệp vụ ngày nhận/trả
        LocalDate today = LocalDate.now();
        if (start.isBefore(today)) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày nhận phòng '" + checkIn + "' nằm trong quá khứ. Hãy yêu cầu người dùng chọn một ngày từ hôm nay trở đi.");
        }
        if (start.isAfter(end)) {
            return new RoomCheckResponse(false, false, 0.0, 
                "Ngày nhận phòng '" + checkIn + "' không được sau ngày trả phòng '" + checkOut + "'. Hãy yêu cầu người dùng điều chỉnh lại khoảng thời gian.");
        }

        // 6. Xử lý logic kiểm tra phòng thực tế an toàn
        boolean isDeluxe = "Deluxe".equalsIgnoreCase(roomType);
        boolean isStandard = "Standard".equalsIgnoreCase(roomType);
        boolean isAvailable = isDeluxe || isStandard;
        
        double price = 0.0;
        if (isDeluxe) {
            price = 150.0;
        } else if (isStandard) {
            price = 85.0;
        }

        if (!isAvailable) {
            return new RoomCheckResponse(true, false, 0.0, 
                "Rất tiếc, loại phòng '" + roomType + "' hiện không có sẵn trong hệ thống của chúng tôi. Chúng tôi chỉ có phòng Deluxe hoặc Standard.");
        }

        return new RoomCheckResponse(true, true, price, 
            "Phòng '" + roomType + "' vẫn còn trống từ " + checkIn + " đến " + checkOut + ". Giá phòng: $" + price + "/đêm.");
    }
}