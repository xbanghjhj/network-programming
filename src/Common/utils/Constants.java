/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Common.utils;

/**
 * Hằng số cấu hình toàn cục cho ứng dụng mạng TCP/UDP
 * @author xuan bang
 */
public class Constants {

    // ==================== ĐỊA CHỈ SERVER MẶC ĐỊNH ====================
    public static final String DEFAULT_HOST = "localhost";

    // ==================== CỔNG TCP ====================
    public static final int PORT_TCP_CHAT      = 5000;  // Chat TCP 1-1
    public static final int PORT_TCP_FILE      = 5001;  // Truyền file
    public static final int PORT_TCP_GEOMETRY  = 5002;  // Tính diện tích
    public static final int PORT_TCP_EQUATION  = 5003;  // Giải phương trình
    public static final int PORT_TCP_CALC      = 5004;  // Tính toán số học
    public static final int PORT_TCP_MULTICHAT = 5005;  // Chat nhiều người

    // ==================== CỔNG UDP ====================
    public static final int PORT_UDP_TIME      = 6001;  // Đồng bộ thời gian
    public static final int PORT_UDP_STRING    = 6002;  // Thống kê chuỗi
    public static final int PORT_UDP_NUMBER    = 6003;  // Kiểm tra số
    public static final int PORT_UDP_CHAT      = 6004;  // Chat UDP

    // ==================== KÍCH THƯỚC BUFFER ====================
    public static final int BUFFER_SIZE = 4096;
    public static final int UDP_BUFFER  = 65535;

    // ==================== THỜI GIAN CHỜ (ms) ====================
    public static final int TIMEOUT = 5000;
}
