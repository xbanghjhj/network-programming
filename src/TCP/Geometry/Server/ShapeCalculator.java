/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package TCP.Geometry.Server;

/**
 * Logic tính diện tích và chu vi các hình học
 * @author xuan bang
 */
public class ShapeCalculator {

    /**
     * Xử lý yêu cầu tính hình học
     * Định dạng đầu vào: "HINH|tham_so1|tham_so2|..."
     * Các loại hình: TRON, VUONG, CHUNHAT, TAMGIAC, TGVUONG
     */
    public static String process(String request) {
        try {
            String[] parts = request.trim().split("\\|");
            if (parts.length < 2) return "Lỗi: Dữ liệu không hợp lệ!";

            String shape = parts[0].toUpperCase().trim();

            switch (shape) {
                case "TRON": {
                    double r = Double.parseDouble(parts[1]);
                    if (r <= 0) return "Lỗi: Bán kính phải > 0!";
                    double s = Math.PI * r * r;
                    double c = 2 * Math.PI * r;
                    return String.format("Hình Tròn (r=%.2f): Diện tích = %.4f | Chu vi = %.4f", r, s, c);
                }
                case "VUONG": {
                    double a = Double.parseDouble(parts[1]);
                    if (a <= 0) return "Lỗi: Cạnh phải > 0!";
                    double s = a * a;
                    double c = 4 * a;
                    return String.format("Hình Vuông (a=%.2f): Diện tích = %.4f | Chu vi = %.4f", a, s, c);
                }
                case "CHUNHAT": {
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    if (a <= 0 || b <= 0) return "Lỗi: Chiều dài và chiều rộng phải > 0!";
                    double s = a * b;
                    double c = 2 * (a + b);
                    return String.format("Hình Chữ Nhật (a=%.2f, b=%.2f): Diện tích = %.4f | Chu vi = %.4f", a, b, s, c);
                }
                case "TAMGIAC": {
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    double c = Double.parseDouble(parts[3]);
                    if (a <= 0 || b <= 0 || c <= 0) return "Lỗi: Các cạnh phải > 0!";
                    if (a + b <= c || a + c <= b || b + c <= a)
                        return "Lỗi: Ba cạnh không tạo thành tam giác!";
                    double p = (a + b + c) / 2;
                    double s = Math.sqrt(p * (p - a) * (p - b) * (p - c));
                    double chu_vi = a + b + c;
                    return String.format("Tam Giác (a=%.2f, b=%.2f, c=%.2f): Diện tích = %.4f | Chu vi = %.4f", a, b, c, s, chu_vi);
                }
                case "TGVUONG": {
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    if (a <= 0 || b <= 0) return "Lỗi: Hai cạnh góc vuông phải > 0!";
                    double hyp = Math.sqrt(a * a + b * b);
                    double s = 0.5 * a * b;
                    double chu_vi = a + b + hyp;
                    return String.format("Tam Giác Vuông (a=%.2f, b=%.2f): Diện tích = %.4f | Chu vi = %.4f | Cạnh huyền = %.4f", a, b, s, chu_vi, hyp);
                }
                default:
                    return "Lỗi: Không nhận ra loại hình '" + shape + "'!\nCác hình hợp lệ: TRON, VUONG, CHUNHAT, TAMGIAC, TGVUONG";
            }
        } catch (NumberFormatException e) {
            return "Lỗi: Tham số số không hợp lệ!";
        } catch (ArrayIndexOutOfBoundsException e) {
            return "Lỗi: Thiếu tham số! Vui lòng kiểm tra lại.";
        }
    }
}
