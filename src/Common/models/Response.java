/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Common.models;

import java.io.Serializable;

/**
 * Lớp đóng gói phản hồi từ Server trả về Client
 * @author xuan bang
 */
public class Response implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean success;   // Thành công hay thất bại
    private String result;     // Kết quả trả về dạng chuỗi

    public Response() {}

    public Response(boolean success, String result) {
        this.success = success;
        this.result = result;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }

    @Override
    public String toString() {
        return (success ? "OK" : "ERR") + "|" + result;
    }

    /**
     * Parse từ chuỗi "OK|RESULT" hoặc "ERR|MESSAGE"
     * @param raw
     */
    public static Response parse(String raw) {
        if (raw == null) return new Response(false, "Không nhận được phản hồi");
        int idx = raw.indexOf('|');
        if (idx < 0) return new Response(false, raw);
        boolean ok = raw.substring(0, idx).equals("OK");
        return new Response(ok, raw.substring(idx + 1));
    }
}
