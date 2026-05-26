package Common.models;

import java.io.Serializable;

/**
 * Lớp đóng gói yêu cầu gửi từ Client lên Server
 * @author xuan bang
 */
public class Request implements Serializable {

    private static final long serialVersionUID = 1L;

    private String type;    // Loại yêu cầu (vd: "CALC", "GEOMETRY", "EQUATION"...)
    private String data;    // Dữ liệu kèm theo dạng chuỗi

    public Request() {}

    public Request(String type, String data) {
        this.type = type;
        this.data = data;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    @Override
    public String toString() {
        return type + "|" + data;
    }

    /**
     * Parse từ chuỗi "TYPE|DATA"
     */
    public static Request parse(String raw) {
        int idx = raw.indexOf('|');
        if (idx < 0) return new Request(raw, "");
        return new Request(raw.substring(0, idx), raw.substring(idx + 1));
    }
}
