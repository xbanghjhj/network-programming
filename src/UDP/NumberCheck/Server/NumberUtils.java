/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.NumberCheck.Server;

/**
 * Logic kiểm tra đặc tính của số
 * @author xuan bang
 */
public class NumberUtils {

    /**
     * Kiểm tra toàn diện một số nguyên và trả về thống kê
     */
    public static String checkNumber(String input) {
        try {
            long n = Long.parseLong(input.trim());

            StringBuilder sb = new StringBuilder();
            sb.append("=== KIỂM TRA SỐ ===\n");
            sb.append(String.format("Số nhập vào : %d\n", n));
            sb.append("──────────────────────────────\n");

            // Chẵn / Lẻ
            sb.append(String.format("Chẵn / Lẻ   : %s\n", (n % 2 == 0) ? "Số CHẴN" : "Số LẺ"));

            // Dương / Âm / Zero
            if (n > 0)       sb.append("Dấu          : Số DƯƠNG (+)\n");
            else if (n < 0)  sb.append("Dấu          : Số ÂM (-)\n");
            else             sb.append("Dấu          : Số KHÔNG (0)\n");

            // Nguyên tố
            sb.append(String.format("Nguyên tố    : %s\n", isPrime(n) ? "LÀ SỐ NGUYÊN TỐ" : "KHÔNG PHẢI nguyên tố"));

            // Hoàn hảo
            sb.append(String.format("Hoàn hảo     : %s\n", isPerfect(n) ? "LÀ SỐ HOÀN HẢO" : "KHÔNG PHẢI hoàn hảo"));

            // Bình thường
            sb.append(String.format("Fibonacci    : %s\n", isFibonacci(n) ? "LÀ SỐ FIBONACCI" : "KHÔNG PHẢI fibonacci"));

            // Armstrong
            sb.append(String.format("Armstrong    : %s\n", isArmstrong(n) ? "LÀ SỐ ARMSTRONG" : "KHÔNG PHẢI armstrong"));

            // Palindrome
            sb.append(String.format("Palindrome   : %s\n", isPalindrome(n) ? "LÀ SỐ PALINDROME" : "KHÔNG PHẢI palindrome"));

            sb.append("──────────────────────────────");
            return sb.toString();

        } catch (NumberFormatException e) {
            return "Lỗi: '" + input + "' không phải là số nguyên hợp lệ!";
        }
    }

    public static boolean isPrime(long n) {
        if (n < 2) return false;
        if (n == 2) return true;
        if (n % 2 == 0) return false;
        for (long i = 3; i <= Math.sqrt(n); i += 2) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static boolean isPerfect(long n) {
        if (n < 2) return false;
        long sum = 1;
        for (long i = 2; i <= Math.sqrt(n); i++) {
            if (n % i == 0) {
                sum += i;
                if (i != n / i) sum += n / i;
            }
        }
        return sum == n;
    }

    public static boolean isFibonacci(long n) {
        return isPerfectSquare(5 * n * n + 4) || isPerfectSquare(5 * n * n - 4);
    }

    private static boolean isPerfectSquare(long x) {
        if (x < 0) return false;
        long sq = (long) Math.sqrt(x);
        return sq * sq == x;
    }

    public static boolean isArmstrong(long n) {
        if (n < 0) return false;
        String s = String.valueOf(n);
        int len = s.length();
        long sum = 0;
        for (char c : s.toCharArray()) sum += (long) Math.pow(c - '0', len);
        return sum == n;
    }

    public static boolean isPalindrome(long n) {
        String s = String.valueOf(Math.abs(n));
        String reversed = new StringBuilder(s).reverse().toString();
        return s.equals(reversed);
    }
}
