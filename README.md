# ĐỒ ÁN LẬP TRÌNH MẠNG - ỨNG DỤNG MẠNG TCP/UDP

> **Sinh viên:** Nguyễn Xuân Bằng  
> **MSSV:** 52300177  
> **Môn học:** Lập Trình Mạng  

---

## 1. Tổng Quan Dự Án

### 1.1. Dự Án Giải Quyết Vấn Đề Gì?

Dự án xây dựng một **hệ thống ứng dụng Client/Server** hoàn chỉnh, minh họa cách hai hoặc nhiều máy tính giao tiếp với nhau qua mạng bằng hai giao thức truyền thông phổ biến nhất: **TCP (Transmission Control Protocol)** và **UDP (User Datagram Protocol)**.

Hệ thống bao gồm **11 chương trình con** (6 TCP + 5 UDP), mỗi chương trình giải quyết một bài toán thực tế khác nhau như: chat trực tuyến, truyền file, tính toán từ xa, đồng bộ thời gian, v.v. Tất cả được tích hợp trong một giao diện menu chính thống nhất có bảo mật đăng nhập.

### 1.2. Công Nghệ Sử Dụng

| Thành phần | Công nghệ |
|---|---|
| **Ngôn ngữ** | Java (JDK 17+) |
| **Giao diện (GUI)** | Java Swing (JFrame, JPanel, JTabbedPane, ...) |
| **Giao thức mạng TCP** | `java.net.Socket`, `java.net.ServerSocket` |
| **Giao thức mạng UDP** | `java.net.DatagramSocket`, `java.net.DatagramPacket` |
| **Luồng dữ liệu** | `DataInputStream`, `DataOutputStream` |
| **Xử lý đa luồng** | `java.lang.Thread`, `java.util.concurrent.ConcurrentHashMap` |
| **Mã hóa file** | `java.util.Base64` |
| **Build tool** | Apache Ant (NetBeans) |
| **IDE khuyến nghị** | Apache NetBeans / IntelliJ IDEA |

---

## 2. Lý Thuyết Cần Biết

### 2.1. Mô Hình Client/Server

Mô hình **Client/Server** là kiến trúc mạng trong đó:
- **Server (Máy chủ):** Lắng nghe trên một cổng (port) cố định, chờ yêu cầu từ Client. Server xử lý yêu cầu và gửi kết quả trả về.
- **Client (Máy khách):** Khởi tạo kết nối đến Server, gửi yêu cầu (request) và nhận phản hồi (response).

Trong dự án này, mỗi ứng dụng đều có hai thành phần riêng biệt: **Server** và **Client**. Người dùng phải khởi động Server trước, sau đó mới khởi động Client để kết nối vào.

### 2.2. Giao Thức TCP (Transmission Control Protocol)

TCP là giao thức **hướng kết nối (connection-oriented)** và **đáng tin cậy (reliable)**:
- **Bắt tay 3 bước (3-way handshake):** Client gửi SYN → Server trả SYN-ACK → Client gửi ACK. Sau đó kết nối được thiết lập.
- **Đảm bảo thứ tự:** Các gói tin được đánh số thứ tự (sequence number), đầu nhận sắp xếp lại đúng thứ tự.
- **Kiểm soát lỗi:** Nếu gói tin bị mất, TCP tự động gửi lại (retransmission).
- **Kiểm soát luồng:** Cơ chế cửa sổ trượt (sliding window) ngăn bên gửi làm tràn bộ đệm bên nhận.

**Trong Java:**
```
ServerSocket server = new ServerSocket(port);   // Server lắng nghe
Socket client = server.accept();                // Chấp nhận kết nối
Socket socket = new Socket("localhost", port);  // Client kết nối
```

### 2.3. Giao Thức UDP (User Datagram Protocol)

UDP là giao thức **không kết nối (connectionless)** và **không đáng tin cậy (unreliable)**:
- **Không bắt tay:** Gửi dữ liệu ngay lập tức mà không cần thiết lập kết nối.
- **Không đảm bảo:** Gói tin có thể bị mất, trùng lặp hoặc đến sai thứ tự.
- **Nhanh và nhẹ:** Do không có cơ chế kiểm soát, UDP có độ trễ thấp hơn TCP.
- **Phù hợp cho:** Ứng dụng thời gian thực (video call, game online, đồng bộ thời gian).

**Trong Java:**
```
DatagramSocket socket = new DatagramSocket(port);   // Mở socket
DatagramPacket packet = new DatagramPacket(buf, len, addr, port);
socket.send(packet);    // Gửi gói tin
socket.receive(packet); // Nhận gói tin
```

### 2.4. Socket Programming

**Socket** là điểm cuối (endpoint) của một kênh truyền thông hai chiều giữa hai chương trình chạy trên mạng. Mỗi socket được xác định bởi cặp: **Địa chỉ IP + Số cổng (Port)**.

### 2.5. Đa Luồng (Multi-threading)

Server cần phục vụ nhiều Client đồng thời. Mỗi khi có Client mới kết nối, Server tạo một **Thread (luồng)** riêng để xử lý Client đó, không làm gián đoạn các Client khác.

---

## 3. Cấu Trúc Thư Mục Dự Án

```
src/
├── Main/                          # Điểm khởi chạy ứng dụng
│   ├── LoginDialog.java           # Màn hình đăng nhập bảo mật
│   └── MainMenu.java              # Menu chính (chọn chức năng TCP/UDP)
│
├── Common/                        # Thư viện dùng chung
│   ├── models/
│   │   ├── Request.java           # Mô hình yêu cầu từ Client
│   │   └── Response.java          # Mô hình phản hồi từ Server
│   └── utils/
│       ├── Constants.java         # Hằng số cổng, buffer, timeout
│       └── NetworkUtils.java      # Tiện ích mạng
│
├── TCP/                           # Nhóm ứng dụng giao thức TCP
│   ├── ChatTCP/                   # Chat trực tuyến (Port 2026)
│   ├── FileTransfer/              # Truyền file (Port 6006)
│   ├── Geometry/                  # Tính diện tích hình học (Port 5002)
│   ├── Equation/                  # Giải phương trình (Port 5003)
│   ├── Calculator/                # Tính toán số học (Port 5004)
│   └── GuessNumber/               # Đoán số bí mật (Port 5000)
│
└── UDP/                           # Nhóm ứng dụng giao thức UDP
    ├── ChatUDP/                   # Chat trực tuyến (Port 6004)
    ├── Time/                      # Đồng bộ thời gian (Port 6001)
    ├── StringStat/                # Thống kê chuỗi ký tự (Port 6002)
    ├── NumberCheck/                # Kiểm tra số (Port 6003)
    └── FileTransfer/              # Truyền file (Port 6005)
```

Mỗi chương trình con đều có cấu trúc thống nhất:
```
TênChươngTrình/
├── TênApp.java          # Launcher (Menu Bar để chọn Server/Client)
├── Server/
│   └── TênServer.java   # Chương trình phía Server
└── Client/
    └── TênClient.java   # Chương trình phía Client
```

---

## 4. Hướng Dẫn Cài Đặt Và Chạy Thử

### 4.1. Yêu Cầu Hệ Thống

- **Hệ điều hành:** Windows 10/11 (hoặc macOS, Linux)
- **Java Development Kit (JDK):** Phiên bản 17 trở lên
- **IDE:** Apache NetBeans 17+ (khuyến nghị) hoặc IntelliJ IDEA

### 4.2. Cài Đặt JDK

1. Tải JDK từ: [https://jdk.java.net/](https://jdk.java.net/) hoặc [Oracle JDK](https://www.oracle.com/java/technologies/downloads/)
2. Cài đặt và thiết lập biến môi trường `JAVA_HOME`
3. Kiểm tra bằng lệnh:
   ```
   java -version
   javac -version
   ```

### 4.3. Cách Chạy Bằng NetBeans

1. Mở NetBeans → **File → Open Project** → Chọn thư mục `Ung dung Mang TCP`
2. Nhấn chuột phải vào dự án → **Run** (hoặc nhấn `F6`)
3. Màn hình đăng nhập sẽ hiện ra:
   - **Tên đăng nhập:** `nguyenxuanbang`
   - **Mật khẩu:** `52300177`
4. Sau khi đăng nhập thành công → Menu chính hiện ra với 2 cột: **TCP** và **UDP**

### 4.4. Cách Chạy Bằng Dòng Lệnh

```bash
# Bước 1: Di chuyển vào thư mục dự án
cd "D:\Lap Trinh Mang\Ung dung Mang TCP"

# Bước 2: Biên dịch toàn bộ mã nguồn
javac -encoding UTF-8 -d build/classes -sourcepath src src/Main/MainMenu.java

# Bước 3: Chạy chương trình
java -cp build/classes Main.MainMenu
```

### 4.5. Quy Trình Sử Dụng Chung Cho Mọi Ứng Dụng

1. Tại Menu chính, nhấn nút chức năng muốn dùng (ví dụ: "Chương trình chat TCP")
2. Cửa sổ Launcher hiện ra → Vào **Menu Bar → Create Server** để khởi động Server
3. Nhấn nút **"Khởi Động Server"** để Server bắt đầu lắng nghe
4. Quay lại Launcher → Vào **Menu Bar → Create Client** để mở Client
5. Tại Client: nhập thông tin Server (mặc định `localhost`) và cổng tương ứng → Nhấn **Start** → **Login**
6. Bắt đầu sử dụng chức năng

> **Lưu ý:** Luôn khởi động **Server trước**, sau đó mới mở **Client**.

---

## 5. Giải Thích Chi Tiết Các Chương Trình

---

### 5.1. Màn Hình Đăng Nhập (`Main/LoginDialog.java`)

**Mô tả:** Hộp thoại đăng nhập bảo mật hiển thị trước khi vào ứng dụng chính.

**Yêu cầu chức năng:**
- Xác thực người dùng bằng tên đăng nhập và mật khẩu
- Hiệu ứng rung cửa sổ (shake) khi nhập sai thông tin
- Giao diện dark-mode với gradient background và bo tròn góc
- Nhấn Enter để chuyển sang ô mật khẩu hoặc đăng nhập

**Thông tin đăng nhập:**
- Username: `nguyenxuanbang`
- Password: `52300177`

---

### 5.2. Menu Chính (`Main/MainMenu.java`)

**Mô tả:** Cửa sổ trung tâm quản lý toàn bộ 11 chương trình con, chia thành 2 cột: TCP (6 ứng dụng) và UDP (5 ứng dụng). Mỗi nút bấm sẽ mở cửa sổ Launcher tương ứng.

---

## 6. Nhóm Ứng Dụng TCP (6 Chương Trình)

### 6.1. Chương Trình Chat TCP (`TCP/ChatTCP/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 2026 |
| **Giao thức** | TCP (`Socket` / `ServerSocket`) |
| **Luồng dữ liệu** | `DataInputStream` / `DataOutputStream` |

**Yêu cầu chức năng:**
- **Đăng nhập (LOGIN):** Client gửi lệnh `LOGIN <username>` để xác thực với Server
- **Chat toàn cục (Broadcast ALL):** Gửi tin nhắn đến tất cả người dùng đang trực tuyến
- **Chat theo phòng (Room):** Tạo phòng (`CREATE`), tham gia (`JOIN`), rời phòng (`LEAVE`), gửi tin trong phòng
- **Tin nhắn riêng (PM):** Double-click vào tên user trong danh sách để gửi tin nhắn riêng tư
- **Gửi file:** Chọn file từ máy, mã hóa Base64 và gửi qua kênh TCP
- **Emoji:** Hỗ trợ chèn biểu tượng cảm xúc vào tin nhắn
- **Danh sách user online:** Hiển thị danh sách người dùng đang kết nối theo thời gian thực

**Giao thức lệnh (Protocol):**
```
LOGIN <username>           → Đăng nhập
MSG ALL <message>          → Gửi tin toàn cục
MSG <room> <message>       → Gửi tin trong phòng
PM <target> <message>      → Tin nhắn riêng
CREATE <room>              → Tạo phòng mới
JOIN <room>                → Vào phòng
LEAVE <room>               → Rời phòng
FILE <target> <name|data>  → Gửi file (Base64)
USERLIST <user1,user2,...> → Server gửi danh sách user
```

---

### 6.2. Truyền File TCP (`TCP/FileTransfer/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6006 |
| **Giao thức** | TCP (`Socket` / `ServerSocket`) |

**Yêu cầu chức năng:**
- Client chọn file từ ổ đĩa và gửi đến Server qua kênh TCP
- Server nhận file và lưu vào thư mục được chỉ định
- Hỗ trợ truyền file có kích thước lớn nhờ cơ chế stream của TCP
- Hiển thị trạng thái truyền file (đang gửi, hoàn tất, lỗi)

**Lý thuyết áp dụng:** TCP đảm bảo dữ liệu file được truyền đầy đủ, đúng thứ tự và không bị mất mát, rất phù hợp cho việc truyền file.

---

### 6.3. Tính Diện Tích Hình Học TCP (`TCP/Geometry/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 5002 |
| **Giao thức** | TCP |

**Yêu cầu chức năng:**
- Client gửi loại hình (hình tròn, hình chữ nhật, tam giác, v.v.) kèm theo các thông số kích thước
- Server nhận yêu cầu, tính toán diện tích và gửi kết quả trả về
- Xử lý trên Server giúp Client không cần tính toán cục bộ (mô hình tính toán phân tán)

---

### 6.4. Giải Phương Trình TCP (`TCP/Equation/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 5003 |
| **Giao thức** | TCP |

**Yêu cầu chức năng:**
- Client gửi các hệ số của phương trình (bậc 1 hoặc bậc 2) đến Server
- Server giải phương trình và trả kết quả (nghiệm, vô nghiệm, hoặc vô số nghiệm)
- Minh họa mô hình xử lý tính toán từ xa (Remote Procedure Call - RPC)

---

### 6.5. Tính Toán Số Học TCP (`TCP/Calculator/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 5004 |
| **Giao thức** | TCP |

**Yêu cầu chức năng:**
- Client gửi phép tính số học (cộng, trừ, nhân, chia) cùng hai toán hạng đến Server
- Server thực hiện phép tính và trả kết quả về Client
- Xử lý các trường hợp đặc biệt: chia cho 0, tràn số

---

### 6.6. Đoán Số Bí Mật TCP (`TCP/GuessNumber/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 5000 |
| **Giao thức** | TCP |

**Yêu cầu chức năng:**
- Server sinh ngẫu nhiên một số bí mật, Client đoán số
- **3 mức độ khó:**
  - 🟢 **Level Dễ:** Đoán số từ 1 – 20
  - 🟡 **Level Trung Bình:** Đoán số từ 21 – 100
  - 🔴 **Level Khó:** Đoán số từ 101 – 999 kèm gợi ý thông minh
- Server phản hồi: "Cao hơn", "Thấp hơn", hoặc "Chính xác!"
- Minh họa giao tiếp tương tác hai chiều liên tục qua TCP

---

## 7. Nhóm Ứng Dụng UDP (5 Chương Trình)

### 7.1. Chương Trình Chat UDP (`UDP/ChatUDP/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6004 |
| **Giao thức** | UDP (`DatagramSocket` / `DatagramPacket`) |

**Yêu cầu chức năng:**
- Chức năng tương tự Chat TCP: đăng nhập, broadcast, chat phòng, PM, emoji, gửi file
- **Khác biệt so với TCP:**
  - Sử dụng `DatagramSocket` thay vì `Socket`
  - Server lưu ánh xạ `username → InetSocketAddress` để định danh Client
  - Giới hạn kích thước file gửi dưới **40KB** do giới hạn kích thước gói UDP (~64KB)
  - Có lệnh `QUIT` để Client thông báo ngắt kết nối (vì UDP không tự phát hiện mất kết nối)

**Giao thức lệnh:** Tương tự Chat TCP, bổ sung thêm lệnh `QUIT` để đăng xuất an toàn.

---

### 7.2. Đồng Bộ Thời Gian UDP (`UDP/Time/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6001 |
| **Giao thức** | UDP |

**Yêu cầu chức năng:**
- Client gửi yêu cầu lấy thời gian hiện tại từ Server
- Server phản hồi timestamp chính xác về Client
- Hỗ trợ nhiều Client đồng thời gửi yêu cầu
- Minh họa mô hình **NTP (Network Time Protocol)** đơn giản

**Lý thuyết áp dụng:** UDP phù hợp cho đồng bộ thời gian vì cần tốc độ nhanh và độ trễ thấp. Việc mất một vài gói tin không ảnh hưởng nghiêm trọng vì Client có thể gửi lại yêu cầu.

---

### 7.3. Thống Kê Chuỗi Ký Tự UDP (`UDP/StringStat/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6002 |
| **Giao thức** | UDP |

**Yêu cầu chức năng:**
- Client gửi một chuỗi ký tự đến Server
- Server phân tích và trả về kết quả thống kê: số ký tự, số từ, số nguyên âm, số phụ âm, số chữ số, v.v.
- Minh họa xử lý chuỗi từ xa qua giao thức không kết nối

---

### 7.4. Kiểm Tra Số UDP (`UDP/NumberCheck/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6003 |
| **Giao thức** | UDP |

**Yêu cầu chức năng:**
- Client gửi một số nguyên đến Server
- Server kiểm tra và trả về các thuộc tính: số nguyên tố, số chẵn/lẻ, số hoàn hảo, v.v.
- Minh họa mô hình request-response đơn giản qua UDP

---

### 7.5. Truyền File UDP (`UDP/FileTransfer/`)

| Thông số | Giá trị |
|---|---|
| **Cổng (Port)** | 6005 |
| **Giao thức** | UDP |

**Yêu cầu chức năng:**
- Client chọn file và gửi đến Server qua giao thức UDP
- File được mã hóa và chia nhỏ thành các gói `DatagramPacket`
- Server nhận và ghép lại thành file hoàn chỉnh
- **Hạn chế:** Do UDP không đảm bảo thứ tự và không tự gửi lại gói bị mất, phương pháp này chỉ phù hợp với file nhỏ

**So sánh với TCP File Transfer:** TCP đáng tin cậy hơn cho truyền file lớn. UDP nhanh hơn nhưng có rủi ro mất dữ liệu.

---

## 8. Thư Viện Dùng Chung (`Common/`)

| File | Mô tả |
|---|---|
| `models/Request.java` | Lớp mô hình hóa yêu cầu từ Client gửi đến Server |
| `models/Response.java` | Lớp mô hình hóa phản hồi từ Server gửi về Client |
| `utils/Constants.java` | Hằng số cấu hình: cổng TCP/UDP, kích thước buffer, timeout |
| `utils/NetworkUtils.java` | Các phương thức tiện ích hỗ trợ thao tác mạng |

---

## 9. Bảng Tổng Hợp Cổng Mạng

| STT | Chương trình | Giao thức | Cổng (Port) |
|:---:|---|:---:|:---:|
| 1 | Chat TCP | TCP | 2026 |
| 2 | Truyền File TCP | TCP | 6006 |
| 3 | Tính Diện Tích Hình Học | TCP | 5002 |
| 4 | Giải Phương Trình | TCP | 5003 |
| 5 | Tính Toán Số Học | TCP | 5004 |
| 6 | Đoán Số Bí Mật | TCP | 5000 |
| 7 | Chat UDP | UDP | 6004 |
| 8 | Đồng Bộ Thời Gian | UDP | 6001 |
| 9 | Thống Kê Chuỗi | UDP | 6002 |
| 10 | Kiểm Tra Số | UDP | 6003 |
| 11 | Truyền File UDP | UDP | 6005 |

---

## 10. So Sánh TCP Và UDP Trong Dự Án

| Tiêu chí | TCP | UDP |
|---|---|---|
| **Kiểu kết nối** | Hướng kết nối (connection-oriented) | Không kết nối (connectionless) |
| **Độ tin cậy** | Đáng tin cậy, đảm bảo dữ liệu | Không đảm bảo, có thể mất gói |
| **Tốc độ** | Chậm hơn (do overhead kiểm soát) | Nhanh hơn (ít overhead) |
| **Thứ tự gói tin** | Đảm bảo đúng thứ tự | Không đảm bảo thứ tự |
| **Ứng dụng phù hợp** | Chat, truyền file, tính toán | Đồng bộ thời gian, kiểm tra nhanh |
| **Phát hiện mất kết nối** | Tự động (IOException) | Phải tự xử lý (lệnh QUIT) |
| **Giới hạn kích thước** | Không giới hạn (stream-based) | Tối đa ~64KB mỗi gói |

---

## 11. Lưu Ý Quan Trọng

1. **Luôn khởi động Server trước Client.** Nếu Client kết nối khi Server chưa chạy sẽ báo lỗi.
2. **Mỗi cổng chỉ dùng cho một Server.** Không thể chạy hai Server cùng cổng đồng thời.
3. **Chạy trên localhost:** Mặc định tất cả ứng dụng kết nối đến `localhost`. Để chạy trên nhiều máy tính thực, thay `localhost` bằng địa chỉ IP của máy Server.
4. **Tường lửa (Firewall):** Nếu chạy trên nhiều máy, đảm bảo các cổng trên không bị tường lửa chặn.
5. **File UDP:** Chỉ hỗ trợ truyền file nhỏ (dưới 40KB) do giới hạn kích thước gói DatagramPacket.

## 12. Cách chạy thử chương trình nhanh

- Người dùng sẽ chạy file D:\Lap Trinh Mang\Ung dung Mang TCP\dist\Ung_dung_Mang_TCP.jar, hãy cập nhật java trong máy bạn là bản mới nhất. 
- Tài khoản và mật khẩu: nguyenxuanbang/52300177
- Trong giao diện chính, người dùng chọn chức năng và port, sau đó click vào nút "Run Server" để chạy server. 
- Sau khi server chạy thì người dùng sẽ click vào nút "Run Client" để chạy client.  
- Để tắt chương trình, người dùng click vào nút "Exit" trong giao diện chính.


