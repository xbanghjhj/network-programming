
package TCP.Equation.Server;

/**
 * Logic giải phương trình bậc 1 và bậc 2
 * @author xuan bang
 */
public class EquationSolver {

    /**
     * Xử lý yêu cầu giải phương trình
     * Định dạng: "BAC1|a|b" → giải ax + b = 0
     *            "BAC2|a|b|c" → giải ax² + bx + c = 0
     *            "BAC3|a|b|c|d" → giải ax³ + bx² + cx + d = 0
     *            "HEPTA2|a1|b1|c1|a2|b2|c2" → giải hệ 2 PT bậc 1 với 2 ẩn
     *            "HEPTA3|a1|b1|c1|d1|a2|b2|c2|d2|a3|b3|c3|d3" → giải hệ 3 PT bậc 1 với 3 ẩn
     * @param request
     */
    public static String solve(String request) {
        try {
            String[] parts = request.trim().split("\\|");
            if (parts.length < 2) return "Lỗi: Dữ liệu không hợp lệ!";

            String type = parts[0].toUpperCase().trim();

            switch (type) {
                case "BAC1" -> {
                    if (parts.length < 3) return "Lỗi: Cần nhập đủ a và b!";
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    return solveBac1(a, b);
                }
                case "BAC2" -> {
                    if (parts.length < 4) return "Lỗi: Cần nhập đủ a, b và c!";
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    double c = Double.parseDouble(parts[3]);
                    return solveBac2(a, b, c);
                }
                case "BAC3" -> {
                    if (parts.length < 5) return "Lỗi: Cần nhập đủ a, b, c và d!";
                    double a = Double.parseDouble(parts[1]);
                    double b = Double.parseDouble(parts[2]);
                    double c = Double.parseDouble(parts[3]);
                    double d = Double.parseDouble(parts[4]);
                    return solveBac3(a, b, c, d);
                }
                case "HEPTA2" -> {
                    if (parts.length < 7) return "Lỗi: Cần nhập đủ 6 hệ số (a1,b1,c1,a2,b2,c2)!";
                    double a1 = Double.parseDouble(parts[1]);
                    double b1 = Double.parseDouble(parts[2]);
                    double c1 = Double.parseDouble(parts[3]);
                    double a2 = Double.parseDouble(parts[4]);
                    double b2 = Double.parseDouble(parts[5]);
                    double c2 = Double.parseDouble(parts[6]);
                    return solveHepta2(a1, b1, c1, a2, b2, c2);
                }
                case "HEPTA3" -> {
                    if (parts.length < 13) return "Lỗi: Cần nhập đủ 12 hệ số!";
                    double a1 = Double.parseDouble(parts[1]);
                    double b1 = Double.parseDouble(parts[2]);
                    double c1 = Double.parseDouble(parts[3]);
                    double d1 = Double.parseDouble(parts[4]);
                    double a2 = Double.parseDouble(parts[5]);
                    double b2 = Double.parseDouble(parts[6]);
                    double c2 = Double.parseDouble(parts[7]);
                    double d2 = Double.parseDouble(parts[8]);
                    double a3 = Double.parseDouble(parts[9]);
                    double b3 = Double.parseDouble(parts[10]);
                    double c3 = Double.parseDouble(parts[11]);
                    double d3 = Double.parseDouble(parts[12]);
                    return solveHepta3(a1, b1, c1, d1, a2, b2, c2, d2, a3, b3, c3, d3);
                }
                default -> {
                    return "Lỗi: Loại phương trình không hợp lệ!";
                }
            }
        } catch (NumberFormatException e) {
            return "Lỗi: Hệ số không hợp lệ!";
        }
    }

    private static String solveBac1(double a, double b) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Phương trình bậc 1: %.2fx + %.2f = 0\n", a, b));
        if (a == 0) {
            if (b == 0) sb.append("→ Vô số nghiệm (phương trình đúng với mọi x)");
            else        sb.append("→ Vô nghiệm (phương trình mâu thuẫn)");
        } else {
            double x = -b / a;
            sb.append(String.format("→ Nghiệm: x = %.4f", x));
        }
        return sb.toString();
    }

    private static String solveBac2(double a, double b, double c) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Phương trình bậc 2: %.2fx² + %.2fx + %.2f = 0\n", a, b, c));
        if (a == 0) {
            return sb + solveBac1(b, c);
        }
        double delta = b * b - 4 * a * c;
        sb.append(String.format("Delta = b² - 4ac = %.4f\n", delta));
        if (delta < 0) {
            sb.append("→ Vô nghiệm thực (Delta < 0)");
        } else if (delta == 0) {
            double x = -b / (2 * a);
            sb.append(String.format("→ Nghiệm kép: x₁ = x₂ = %.4f", x));
        } else {
            double x1 = (-b + Math.sqrt(delta)) / (2 * a);
            double x2 = (-b - Math.sqrt(delta)) / (2 * a);
            sb.append(String.format("→ Hai nghiệm phân biệt:\n   x₁ = %.4f\n   x₂ = %.4f", x1, x2));
        }
        return sb.toString();
    }

    private static String solveBac3(double a, double b, double c, double d) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Phương trình bậc 3: %.2fx³ + %.2fx² + %.2fx + %.2f = 0\n", a, b, c, d));
        
        if (a == 0) {
            return sb.toString() + solveBac2(b, c, d);
        }

        // Chuyển về dạng chuẩn: x³ + px + q = 0
        double a3 = a, a2 = b, a1 = c, a0 = d;
        double p = (3 * a1 * a3 - a2 * a2) / (3 * a3 * a3);
        double q = (2 * a2 * a2 * a2 - 9 * a1 * a2 * a3 + 27 * a0 * a3 * a3) / (27 * a3 * a3 * a3);

        double discriminant = -(4 * p * p * p + 27 * q * q);
        sb.append(String.format("Biệt số: %.4f\n", discriminant));

        // Dùng phương pháp Cardano
        double D = (q * q / 4) + (p * p * p / 27);
        double C_cbrt = Math.cbrt(-q / 2 + Math.sqrt(Math.abs(D)));
        double C = C_cbrt != 0 ? C_cbrt : 0;
        
        if (C == 0) C = Math.cbrt(-q / 2);

        double omega_real = -0.5;
        double omega_imag = Math.sqrt(3) / 2;

        // Nghiệm x1
        double x1 = C - p / (3 * C) - a2 / (3 * a3);

        // Nghiệm x2, x3 (phức hoặc thực)
        double u = -(C / 2 + p / (6 * C));
        double v_imag = C / 2 * Math.sqrt(3) - p * Math.sqrt(3) / (6 * C);

        double x2 = u - a2 / (3 * a3);
        double x3 = u - a2 / (3 * a3);

        sb.append(String.format("→ Nghiệm:\n   x₁ = %.4f\n", x1));
        
        if (Math.abs(v_imag) < 1e-10) {
            sb.append(String.format("   x₂ = x₃ = %.4f\n", x2));
            sb.append("(Nghiệm kép)");
        } else {
            sb.append(String.format("   x₂ = %.4f + %.4fi\n", x2, v_imag));
            sb.append(String.format("   x₃ = %.4f - %.4fi\n", x3, v_imag));
            sb.append("(1 nghiệm thực, 2 nghiệm phức)");
        }

        return sb.toString();
    }

    private static String solveHepta2(double a1, double b1, double c1, double a2, double b2, double c2) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hệ phương trình 2 ẩn:\n");
        sb.append(String.format("  %.2fx + %.2fy = %.2f\n", a1, b1, c1));
        sb.append(String.format("  %.2fx + %.2fy = %.2f\n", a2, b2, c2));

        double det = a1 * b2 - a2 * b1;
        
        if (Math.abs(det) < 1e-10) {
            sb.append("\nHệ phương trình có định thức = 0\n");
            // Kiểm tra tương thích
            double det_x = c1 * b2 - c2 * b1;
            double det_y = a1 * c2 - a2 * c1;
            
            if (Math.abs(det_x) < 1e-10 && Math.abs(det_y) < 1e-10) {
                sb.append("→ Vô số nghiệm (2 phương trình tương đương)");
            } else {
                sb.append("→ Vô nghiệm (hệ phương trình mâu thuẫn)");
            }
        } else {
            double det_x = c1 * b2 - c2 * b1;
            double det_y = a1 * c2 - a2 * c1;
            
            double x = det_x / det;
            double y = det_y / det;
            
            sb.append(String.format("\n→ Nghiệm:\n   x = %.4f\n   y = %.4f", x, y));
        }

        return sb.toString();
    }

    private static String solveHepta3(double a1, double b1, double c1, double d1, 
                                      double a2, double b2, double c2, double d2,
                                      double a3, double b3, double c3, double d3) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hệ phương trình 3 ẩn:\n");
        sb.append(String.format("  %.2fx + %.2fy + %.2fz = %.2f\n", a1, b1, c1, d1));
        sb.append(String.format("  %.2fx + %.2fy + %.2fz = %.2f\n", a2, b2, c2, d2));
        sb.append(String.format("  %.2fx + %.2fy + %.2fz = %.2f\n", a3, b3, c3, d3));

        // Tính định thức chính (Cramer's rule)
        double det = a1 * (b2 * c3 - b3 * c2) 
                   - b1 * (a2 * c3 - a3 * c2) 
                   + c1 * (a2 * b3 - a3 * b2);

        if (Math.abs(det) < 1e-10) {
            sb.append("\nHệ phương trình có định thức = 0\n");
            sb.append("→ Hệ phương trình vô số nghiệm hoặc vô nghiệm");
        } else {
            // Tính định thức cho x
            double det_x = d1 * (b2 * c3 - b3 * c2)
                         - b1 * (d2 * c3 - d3 * c2)
                         + c1 * (d2 * b3 - d3 * b2);

            // Tính định thức cho y
            double det_y = a1 * (d2 * c3 - d3 * c2)
                         - d1 * (a2 * c3 - a3 * c2)
                         + c1 * (a2 * d3 - a3 * d2);

            // Tính định thức cho z
            double det_z = a1 * (b2 * d3 - b3 * d2)
                         - b1 * (a2 * d3 - a3 * d2)
                         + d1 * (a2 * b3 - a3 * b2);

            double x = det_x / det;
            double y = det_y / det;
            double z = det_z / det;

            sb.append(String.format("\n→ Nghiệm:\n   x = %.4f\n   y = %.4f\n   z = %.4f", x, y, z));
        }

        return sb.toString();
    }
}
