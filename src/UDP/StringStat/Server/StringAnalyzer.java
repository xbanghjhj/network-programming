/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package UDP.StringStat.Server;

/**
 * Logic phân tích thống kê chuỗi ký tự
 * @author xuan bang
 */
public class StringAnalyzer {

    /**
     * Phân tích chuỗi và trả về thống kê đầy đủ
     * @param input chuỗi đầu vào
     * @return kết quả thống kê
     */
    public static String analyze(String input) {
        if (input == null || input.isEmpty()) {
            return "Lỗi: Chuỗi rỗng!";
        }

        int totalChars    = input.length();
        int charNoSpace   = input.replace(" ", "").length();
        int wordCount     = countWords(input);
        int vowelCount    = countVowels(input);
        int upperCount    = countUpperCase(input);
        int lowerCount    = countLowerCase(input);
        int digitCount    = countDigits(input);
        int spaceCount    = countSpaces(input);
        int specialCount  = totalChars - charNoSpace - digitCount
                            - upperCount - lowerCount;

        StringBuilder sb = new StringBuilder();
        sb.append("=== THỐNG KÊ CHUỖI ===\n");
        sb.append("Chuỗi gốc    : \"").append(input).append("\"\n");
        sb.append("─────────────────────────────────\n");
        sb.append(String.format("Tổng ký tự   : %d\n", totalChars));
        sb.append(String.format("Ký tự (bỏ SP): %d\n", charNoSpace));
        sb.append(String.format("Số từ        : %d\n", wordCount));
        sb.append(String.format("Nguyên âm    : %d\n", vowelCount));
        sb.append(String.format("Chữ IN HOA   : %d\n", upperCount));
        sb.append(String.format("Chữ thường   : %d\n", lowerCount));
        sb.append(String.format("Chữ số       : %d\n", digitCount));
        sb.append(String.format("Khoảng trắng : %d\n", spaceCount));
        sb.append("─────────────────────────────────");

        return sb.toString();
    }

    private static int countWords(String s) {
        String trimmed = s.trim();
        if (trimmed.isEmpty()) return 0;
        return trimmed.split("\\s+").length;
    }

    private static int countVowels(String s) {
        int count = 0;
        String vowels = "aeiouAEIOU";
        // Thêm nguyên âm tiếng Việt phổ biến
        String viet = "àáâãäåæèéêëìíîïòóôõöùúûüýÀÁÂÃÄÅÆÈÉÊËÌÍÎÏÒÓÔÕÖÙÚÛÜÝ";
        vowels += viet;
        for (char c : s.toCharArray()) {
            if (vowels.indexOf(c) >= 0) count++;
        }
        return count;
    }

    private static int countUpperCase(String s) {
        int count = 0;
        for (char c : s.toCharArray()) if (Character.isUpperCase(c)) count++;
        return count;
    }

    private static int countLowerCase(String s) {
        int count = 0;
        for (char c : s.toCharArray()) if (Character.isLowerCase(c)) count++;
        return count;
    }

    private static int countDigits(String s) {
        int count = 0;
        for (char c : s.toCharArray()) if (Character.isDigit(c)) count++;
        return count;
    }

    private static int countSpaces(String s) {
        int count = 0;
        for (char c : s.toCharArray()) if (c == ' ') count++;
        return count;
    }
}
