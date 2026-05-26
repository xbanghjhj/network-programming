
package TCP.Calculator.Server;

/**
 * Logic xử lý các phép tính số học
 * @author xuan bang
 */
public class CalculatorLogic {

    /**
     * Thực hiện phép tính dựa trên biểu thức "số1 toán_tử số2"
     * Ví dụ: "10 + 5", "8 * 3", "20 / 4"
     * @param expression biểu thức tính toán
     * @return kết quả dạng chuỗi
     */
    public static String calculate(String expression) {
        try {
            String[] parts = expression.trim().split("\\s+");
            if (parts.length != 3) {
                return "Lỗi: Nhập đúng định dạng 'số toán_tử số' (VD: 10 + 5)";
            }

            double a = Double.parseDouble(parts[0]);
            String op = parts[1];
            double b = Double.parseDouble(parts[2]);

            double result;
            switch (op) {
                case "+": result = a + b; break;
                case "-": result = a - b; break;
                case "*": result = a * b; break;
                case "/":
                    if (b == 0) return "Lỗi: Không thể chia cho 0!";
                    result = a / b;
                    break;
                case "%":
                    if (b == 0) return "Lỗi: Không thể chia cho 0!";
                    result = a % b;
                    break;
                default:
                    return "Lỗi: Toán tử không hợp lệ! Dùng: + - * / %";
            }

            // Nếu là số nguyên, bỏ phần thập phân
            if (result == Math.floor(result) && !Double.isInfinite(result)) {
                return expression + " = " + (long) result;
            }
            return expression + " = " + String.format("%.4f", result);

        } catch (NumberFormatException e) {
            return "Lỗi: Dữ liệu số không hợp lệ!";
        }
    }
}
