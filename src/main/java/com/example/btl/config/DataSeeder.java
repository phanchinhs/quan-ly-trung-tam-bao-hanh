package com.example.btl.config;

import com.example.btl.entity.AuditLog;
import com.example.btl.entity.Customer;
import com.example.btl.entity.Device;
import com.example.btl.entity.DeviceType;
import com.example.btl.entity.RepairItem;
import com.example.btl.entity.RepairOrder;
import com.example.btl.entity.RepairStatus;
import com.example.btl.entity.Role;
import com.example.btl.entity.SparePart;
import com.example.btl.entity.UserAccount;
import com.example.btl.repository.AuditLogRepository;
import com.example.btl.repository.CustomerRepository;
import com.example.btl.repository.DeviceRepository;
import com.example.btl.repository.RepairItemRepository;
import com.example.btl.repository.RepairOrderRepository;
import com.example.btl.repository.SparePartRepository;
import com.example.btl.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final String[] LAST_NAMES = {
            "Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ",
            "Võ", "Đặng", "Bùi", "Đỗ", "Hồ", "Ngô", "Dương", "Lý"
    };
    private static final String[] MALE_MID = {
            "Văn", "Hữu", "Quốc", "Minh", "Đức", "Thành", "Ngọc", "Tiến", "Duy", "Trí", "Đình", "Công"
    };
    private static final String[] FEMALE_MID = {
            "Thị", "Ngọc", "Thanh", "Kim", "Thu", "Mai", "Linh", "Phương", "Hồng", "Cẩm", "Thúy"
    };
    private static final String[] MALE_FIRST = {
            "An", "Bình", "Cường", "Dũng", "Giang", "Hải", "Hoàng", "Khang", "Khoa", "Long",
            "Minh", "Nam", "Phong", "Quân", "Sơn", "Thắng", "Tuấn", "Vinh", "Xuân", "Hùng"
    };
    private static final String[] FEMALE_FIRST = {
            "Anh", "Bình", "Cúc", "Diệu", "Giang", "Hằng", "Lan", "Mai", "Nga", "Oanh",
            "Phượng", "Quyên", "Trang", "Uyên", "Yến", "Hạnh", "Thảo", "Lệ", "Xuân", "Ly"
    };
    private static final String[] STREETS = {
            "Nguyễn Trãi", "Lê Lợi", "Bà Triệu", "Hoàng Hoa Thám", "Hai Bà Trưng",
            "Đinh Tiên Hoàng", "Trần Phú", "Lý Thường Kiệt", "Nguyễn Huệ", "Cách Mạng Tháng 8"
    };
    private static final String[] CITIES = {
            "Hà Nội", "TP.HCM", "Đà Nẵng", "Hải Phòng", "Cần Thơ", "Huế", "Nha Trang", "Vũng Tàu",
            "Biên Hòa", "Đà Lạt", "Quy Nhơn", "Thái Nguyên", "Nam Định", "Vinh", "Bắc Ninh", "Long An"
    };
    private static final String[] PART_NAMES = {
            "Pin MacBook nguyên hộp", "Keo tản nhiệt MX-6", "Bo nguồn TV Samsung", "Màn hình IPS 15.6\" FHD",
            "Camera sau iPhone chính hãng", "Bàn phím cơ học Lenovo", "SSD 256GB NVMe Gen4", "SSD 512GB NVMe Gen4",
            "RAM DDR4 8GB 3200MHz", "RAM DDR4 16GB 3200MHz", "Cáp sạc USB-C 100W", "Bộ sạc nhanh GaN 65W",
            "Module WiFi 6E Intel", "Quạt tản nhiệt kép Laptop", "Màn hình Retina 13.3\"", "Bản lề kim loại Laptop",
            "Loa Laptop Stereo", "Cụm Micro thu âm", "Cảm biến vân tay nguồn", "Pin dự phòng Li-Po",
            "IC Mạch sạc Type-C", "Mainboard Laptop đồng bộ", "Card đồ họa rời RTX", "Bộ nhớ eMMC 64GB",
            "Màn hình OLED 6.7\" 120Hz", "Kính ép màn hình", "Khung sườn nhôm CNC", "Pin iPhone dung lượng chuẩn",
            "Đế sạc từ tính MagSafe", "Cổng kết nối HDMI 2.1"
    };
    private static final String[] ISSUES = {
            "Pin chai phồng, sụt nguồn nhanh khi rút sạc",
            "Màn hình bị va đập sọc ngang, liệt cảm ứng góc trên",
            "Máy mất nguồn hoàn toàn, cắm sạc không báo đèn",
            "Bàn phím liệt dãy phím số, quạt tản nhiệt kêu to",
            "Camera sau bị rung mờ, không lấy nét tự động được",
            "Cổng sạc Type-C chập chờn, nóng máy bất thường",
            "Loa ngoài bị rè khi mở âm lượng trên 60%",
            "Ổ cứng báo lỗi S.M.A.R.T, không vào được hệ điều hành",
            "Bản lề màn hình bị gãy kẹt, hở viền vỏ máy",
            "Mất kết nối WiFi và Bluetooth ngắt quãng"
    };
    private static final String[] DIAGNOSES = {
            "Thay cell pin chính hãng mới & kiểm tra dòng rò",
            "Thay cụm màn hình mới & dán ron chống nước",
            "Chập IC nguồn chính - đã thay thế bo nguồn & đo áp ổn định",
            "Thay bàn phím mới, vệ sinh buồng quạt & tra keo tản nhiệt",
            "Thay cụm module camera chính hãng",
            "Thay chân sạc Type-C & IC quản lý sạc",
            "Thay cặp loa stereo trái/phải",
            "Thay SSD NVMe mới & cài đặt lại hệ điều hành",
            "Gia cố chân ốc đồng & thay cặp bản lề mới",
            "Thay card WiFi 6E & gắn lại ăng-ten ngầm"
    };

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DeviceRepository deviceRepository;
    private final RepairOrderRepository repairOrderRepository;
    private final RepairItemRepository repairItemRepository;
    private final SparePartRepository sparePartRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.large:false}")
    private boolean seedLargeDataset;

    public DataSeeder(UserRepository userRepository,
                      CustomerRepository customerRepository,
                      DeviceRepository deviceRepository,
                      RepairOrderRepository repairOrderRepository,
                      RepairItemRepository repairItemRepository,
                      SparePartRepository sparePartRepository,
                      AuditLogRepository auditLogRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.deviceRepository = deviceRepository;
        this.repairOrderRepository = repairOrderRepository;
        this.repairItemRepository = repairItemRepository;
        this.sparePartRepository = sparePartRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedUsers();
        if (customerRepository.count() == 0 && repairOrderRepository.count() == 0) {
            if (seedLargeDataset) {
                seedEnterpriseDataset1000();
            } else {
                seedSampleData();
                seedSpareParts();
                log.info("Đã tạo dữ liệu mẫu cơ bản cho lần chạy đầu tiên.");
            }
        } else {
            seedSpareParts();
        }
    }

    private void seedUsers() {
        ensureDefaultUser("admin", "admin123", "Quản trị viên hệ thống", Role.ADMIN);
        ensureDefaultUser("staff", "staff123", "Nguyễn Văn Kỹ Thuật", Role.STAFF);
    }

    private void ensureDefaultUser(String username, String rawPassword, String fullName, Role role) {
        Optional<UserAccount> existing = userRepository.findByUsername(username);
        if (existing.isEmpty()) {
            UserAccount account = new UserAccount();
            account.setUsername(username);
            account.setPassword(passwordEncoder.encode(rawPassword));
            account.setFullName(fullName);
            account.setRole(role);
            account.setActive(true);
            if (role == Role.STAFF) {
                account.setPhone("0987654321");
            }
            userRepository.save(account);
            log.info("Đã tạo tài khoản mặc định: {}/{}", username, rawPassword);
            return;
        }
        String stored = existing.get().getPassword();
        if (stored == null || !stored.matches("\\$2[aby]\\$.*") || !passwordEncoder.matches(rawPassword, stored)) {
            existing.get().setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(existing.get());
            log.warn("Phát hiện mật khẩu {} không hợp lệ - đã đặt lại về {} / {}", username, username, rawPassword);
        }
    }

    /**
     * Khởi tạo bộ dữ liệu quy mô doanh nghiệp 5 năm (1.000+ khách hàng, 1.000+ thiết bị,
     * 1.000 linh kiện, 1.000 phiếu sửa chữa, ~1.450 chi tiết linh kiện, 1.000 nhật ký kiểm toán)
     * tương đương hoàn toàn với btl_center.sql khi chạy Cloud Live Demo / H2 / MySQL rỗng.
     */
    private void seedEnterpriseDataset1000() {
        long t0 = System.currentTimeMillis();
        LocalDate today = LocalDate.now();
        String sharedStaffHash = passwordEncoder.encode("staff123");

        // 1. Tạo thêm đội ngũ kỹ thuật viên (tổng cộng 25 kỹ thuật viên + admin/staff)
        List<UserAccount> techList = new ArrayList<>();
        userRepository.findByUsername("staff").ifPresent(techList::add);
        for (int i = 2; i <= 25; i++) {
            String uname = String.format("staff%04d", i);
            if (userRepository.findByUsername(uname).isEmpty()) {
                UserAccount u = new UserAccount();
                u.setUsername(uname);
                u.setPassword(sharedStaffHash);
                u.setFullName("KTV " + LAST_NAMES[i % LAST_NAMES.length] + " "
                        + MALE_MID[i % MALE_MID.length] + " " + MALE_FIRST[i % MALE_FIRST.length]);
                u.setPhone(String.format("098100%04d", i));
                u.setEmail(uname + "@techcare.vn");
                u.setRole(Role.STAFF);
                u.setActive(true);
                techList.add(u);
            }
        }
        techList = userRepository.saveAll(techList);

        // 2. Tạo 1.000 Khách hàng (mã hóa AES-256-GCM + SHA-256 phone_hash tự động qua @PrePersist)
        List<Customer> customers = new ArrayList<>(1000);
        // Giữ 3 khách hàng quen thuộc ở đầu để mã tra cứu mẫu luôn khớp
        customers.add(customer("Nguyễn Văn An", "0901123456", "an.nguyen@gmail.com", "12 Nguyễn Trãi, Hà Nội"));
        customers.add(customer("Trần Thị Bình", "0912233445", "binh.tran@gmail.com", "45 Lê Lợi, TP.HCM"));
        customers.add(customer("Lê Hoàng Minh", "0988776655", "minh.le@yahoo.com", "78 Hoàng Hoa Thám, Đà Nẵng"));

        for (int n = 4; n <= 1000; n++) {
            boolean male = (n % 2 == 0);
            String fullName = LAST_NAMES[(n - 1) % LAST_NAMES.length] + " "
                    + (male ? MALE_MID[(n * 7) % MALE_MID.length] : FEMALE_MID[(n * 11) % FEMALE_MID.length]) + " "
                    + (male ? MALE_FIRST[(n * 13) % MALE_FIRST.length] : FEMALE_FIRST[(n * 17) % FEMALE_FIRST.length]);
            String phone = String.format("09%08d", n);
            String email = String.format("khachhang%04d@gmail.com", n);
            String addr = (10 + (n % 190)) + " " + STREETS[(n * 3) % STREETS.length] + ", " + CITIES[(n * 5) % CITIES.length];
            Customer c = customer(fullName, phone, email, addr);
            c.setCreatedAt(today.minusDays(1800L - (long) (n * 1.8)).atTime(8 + (n % 9), (n * 7) % 60));
            customers.add(c);
        }
        customers = customerRepository.saveAll(customers);

        // 3. Tạo 1.000 Linh kiện trong kho (có cả mã đủ hàng, sắp hết & hết hàng để demo cảnh báo)
        List<SparePart> parts = new ArrayList<>(1000);
        for (int n = 1; n <= 1000; n++) {
            String code = String.format("SP-%04d", n);
            String baseName = PART_NAMES[(n - 1) % PART_NAMES.length];
            String name = n <= PART_NAMES.length ? baseName : baseName + " (Lô #" + ((n - 1) / PART_NAMES.length + 1) + ")";
            BigDecimal price = BigDecimal.valueOf(120_000L + ((n * 37L) % 185L) * 10_000L);
            int stock = (n <= 12 && n % 2 == 0) ? (n % 3) : (8 + ((n * 3) % 45));
            int minStock = 3;
            SparePart sp = part(code, name, "Linh kiện chính hãng bảo hành 6-12 tháng", price, stock, minStock);
            parts.add(sp);
        }
        parts = sparePartRepository.saveAll(parts);

        // 4. Tạo 1.000 Thiết bị gắn với 1.000 khách hàng
        String[][] catalog = {
                {"Apple", "iPhone 15 Pro Max", "PHONE", "APL"},
                {"Apple", "iPhone 14", "PHONE", "IPX"},
                {"Samsung", "Galaxy S24 Ultra", "PHONE", "SAM"},
                {"Xiaomi", "Redmi Note 13 Pro", "PHONE", "XIA"},
                {"OPPO", "Reno11 F 5G", "PHONE", "OPP"},
                {"Dell", "XPS 15 9530", "LAPTOP", "DLL"},
                {"Lenovo", "IdeaPad 5 Pro", "LAPTOP", "LEN"},
                {"ASUS", "ROG Strix G16", "LAPTOP", "ASU"},
                {"HP", "Pavilion 14", "LAPTOP", "HPV"},
                {"Apple", "MacBook Pro 14 M3", "LAPTOP", "MBP"},
                {"Apple", "iPad Air M2", "TABLET", "IPD"},
                {"Samsung", "Smart TV OLED QN77S90C", "TV", "STV"},
                {"Sony", "Bravia XR 65\"", "TV", "SNY"},
                {"Sony", "WH-1000XM5", "AUDIO", "AUD"}
        };
        List<Device> devices = new ArrayList<>(1000);
        for (int n = 1; n <= 1000; n++) {
            String[] spec = catalog[(n - 1) % catalog.length];
            Customer owner = customers.get((n <= 850) ? (n - 1) : (n - 851));
            String serial = (n == 1) ? "IPX-2025-000123"
                    : String.format("%s-%d-%06d", spec[3], 21 + (n % 6), n);
            LocalDate purchase = today.minusDays(45L + ((n * 19L) % 1600L));
            LocalDate warrantyEnd = purchase.plusMonths(12 + ((n % 2) * 12));
            devices.add(device(owner, serial, spec[0], spec[1], DeviceType.valueOf(spec[2]), purchase, warrantyEnd));
        }
        devices = deviceRepository.saveAll(devices);

        // 5. Tạo 1.000 Phiếu sửa chữa (phân bổ xuyên suốt 5 năm & dày đặc 6 tháng gần nhất để biểu đồ Dashboard đẹp mắt)
        List<RepairOrder> orders = new ArrayList<>(1000);
        int currYear = Year.now().getValue();
        for (int n = 1; n <= 1000; n++) {
            LocalDate receivedDate;
            if (n <= 760) {
                // 760 phiếu rải đều suốt 5 năm trước
                receivedDate = today.minusDays(180L + (long) ((760 - n) * 2.1));
            } else {
                // 240 phiếu rải đều trong 6 tháng gần nhất (mỗi tháng ~40 phiếu có doanh thu thực tế)
                receivedDate = today.minusDays((long) ((1000 - n) * 0.75));
            }

            String code;
            if (n >= 997) {
                // Giữ mã SR-YYYY-0001..0004 cho 4 phiếu mới nhất để link tra cứu mẫu /track?code=SR-2026-0002 luôn hoạt động
                code = String.format("SR-%d-%04d", currYear, 1001 - n);
            } else {
                code = String.format("SR-%d-%05d", receivedDate.getYear(), n);
            }

            RepairStatus status;
            if (n == 999) {
                status = RepairStatus.IN_PROGRESS; // SR-YYYY-0002 đang sửa chữa
            } else if (n >= 975) {
                RepairStatus[] recentStatuses = {
                        RepairStatus.RECEIVED, RepairStatus.IN_PROGRESS, RepairStatus.WAITING_PARTS,
                        RepairStatus.COMPLETED, RepairStatus.PAID
                };
                status = recentStatuses[n % recentStatuses.length];
            } else if (n % 19 == 0) {
                status = RepairStatus.CANCELLED;
            } else if (n > 850 && n % 9 == 0) {
                status = RepairStatus.COMPLETED;
            } else if (n > 900 && n % 11 == 0) {
                status = RepairStatus.WAITING_PARTS;
            } else {
                status = RepairStatus.PAID;
            }

            Device dev = (n == 999) ? devices.get(0) : devices.get((n - 1) % devices.size());
            UserAccount tech = (status == RepairStatus.RECEIVED && n % 3 == 0)
                    ? null
                    : techList.get(n % techList.size());

            String issue = ISSUES[n % ISSUES.length];
            String diag = (status == RepairStatus.RECEIVED) ? null : DIAGNOSES[n % DIAGNOSES.length];
            LocalDate expected = receivedDate.plusDays(3 + (n % 5));
            LocalDate completed = (status == RepairStatus.COMPLETED || status == RepairStatus.PAID)
                    ? (receivedDate.plusDays(2 + (n % 4)).isAfter(today) ? today : receivedDate.plusDays(2 + (n % 4)))
                    : null;
            BigDecimal labor = BigDecimal.valueOf(150_000L + ((n * 25L) % 70L) * 10_000L);

            RepairOrder ro = order(code, dev, tech, status, issue, diag,
                    "Vỏ máy trầy xước nhẹ theo thời gian sử dụng",
                    (n % 3 == 0) ? "Sạc, cáp đi kèm" : "Chỉ thân máy",
                    (dev.getWarrantyEndDate() != null && !dev.getWarrantyEndDate().isBefore(receivedDate))
                            ? "Thiết bị còn hạn bảo hành chính hãng"
                            : "Sửa chữa dịch vụ ngoài bảo hành - khách đã duyệt báo giá",
                    receivedDate, expected, completed, labor);
            orders.add(ro);
        }
        orders = repairOrderRepository.saveAll(orders);

        // 6. Tạo ~1.330 Hạng mục linh kiện thay thế gắn vào các phiếu sửa chữa
        List<RepairItem> items = new ArrayList<>(1400);
        for (int i = 0; i < orders.size(); i++) {
            RepairOrder ro = orders.get(i);
            if (ro.getStatus() == RepairStatus.RECEIVED || ro.getStatus() == RepairStatus.CANCELLED) {
                continue;
            }
            SparePart sp1 = parts.get(i % parts.size());
            RepairItem item1 = new RepairItem();
            item1.setRepairOrder(ro);
            item1.setSparePart(sp1);
            item1.setName(sp1.getName());
            item1.setQuantity(1 + (i % 2));
            item1.setUnitPrice(sp1.getUnitPrice());
            items.add(item1);

            if (i % 3 == 0) {
                SparePart sp2 = parts.get((i * 7 + 3) % parts.size());
                RepairItem item2 = new RepairItem();
                item2.setRepairOrder(ro);
                item2.setSparePart(sp2);
                item2.setName(sp2.getName());
                item2.setQuantity(1);
                item2.setUnitPrice(sp2.getUnitPrice());
                items.add(item2);
            }
        }
        repairItemRepository.saveAll(items);

        // 7. Tạo 1.000 Nhật ký kiểm toán (Audit Logs) trải đều 5 năm
        String[] actions = {"CREATE", "UPDATE", "UPDATE", "CREATE", "DELETE"};
        String[] entities = {"Phiếu sửa chữa", "Khách hàng", "Thiết bị", "Kho linh kiện", "Phiếu sửa chữa"};
        List<AuditLog> logs = new ArrayList<>(1000);
        for (int n = 1; n <= 1000; n++) {
            String act = actions[n % actions.length];
            String ent = entities[n % entities.length];
            String actor = (n % 6 == 0) ? "admin" : techList.get(n % techList.size()).getUsername();
            AuditLog al = new AuditLog(act, ent, (long) (1 + (n % 950)), actor,
                    act + " bản ghi #" + (1 + (n % 950)) + " trên phân hệ " + ent);
            al.setTimestamp(today.minusDays((1000 - n) / 2).atTime(8 + (n % 10), (n * 3) % 60));
            logs.add(al);
        }
        auditLogRepository.saveAll(logs);

        log.info("Đã khởi tạo thành công bộ dữ liệu lớn 5 năm (1.000 KH, 1.000 Thiết bị, 1.000 Linh kiện, 1.000 Phiếu, {} Hạng mục, 1.000 Audit Logs) trong {} ms.",
                items.size(), System.currentTimeMillis() - t0);
    }

    private void seedSampleData() {
        LocalDate today = LocalDate.now();

        Customer kh1 = customer("Nguyễn Văn An", "0901123456", "an.nguyen@gmail.com", "12 Nguyễn Trãi, Hà Nội");
        Customer kh2 = customer("Trần Thị Bình", "0912233445", "binh.tran@gmail.com", "45 Lê Lợi, TP.HCM");
        Customer kh3 = customer("Lê Hoàng Minh", "0988776655", "minh.le@yahoo.com", "78 Hoàng Hoa Thám, Đà Nẵng");
        customerRepository.saveAll(java.util.List.of(kh1, kh2, kh3));

        Device dt1 = device(kh1, "IPX-2025-000123", "Apple", "iPhone 14", DeviceType.PHONE,
                today.minusMonths(8), today.plusMonths(4));
        Device dt2 = device(kh2, "LEN-2409-88A2K", "Lenovo", "IdeaPad 5 Pro", DeviceType.LAPTOP,
                today.minusMonths(5), today.minusMonths(2));
        Device dt3 = device(kh3, "SAM-TV-77-9001", "Samsung", "QN77S90C", DeviceType.TV,
                today.minusMonths(10), today.plusMonths(2));
        Device dt4 = device(kh1, "XIA-R9-334455", "Xiaomi", "Redmi Note 12", DeviceType.PHONE,
                today.minusMonths(3), today.plusMonths(9));
        Device dt5 = device(kh3, "DLL-XPS-15-021", "Dell", "XPS 15 9530", DeviceType.LAPTOP,
                today.minusWeeks(2), today.plusYears(1));
        deviceRepository.saveAll(java.util.List.of(dt1, dt2, dt3, dt4, dt5));

        UserAccount staff = userRepository.findByUsername("staff").orElse(null);

        RepairOrder o1 = order("SR-" + Year.now().getValue() + "-0001", dt2, staff, RepairStatus.COMPLETED,
                "Pin chai, nhanh hết pin, máy nóng", "Thay pin mới", "Máy nguyên vẹn", "Pin cũ",
                "Bảo hành đã hết hạn - tính phí thay pin", today.minusDays(4), today.minusDays(1), today.minusDays(1),
                new BigDecimal("350000"));
        RepairOrder o2 = order("SR-" + Year.now().getValue() + "-0002", dt1, staff, RepairStatus.IN_PROGRESS,
                "Màn hình bị va đập, cảm ứng kém ở góc", "Đang chờ linh kiện màn hình", "Trầy xước nhẹ vỏ", "Sạc, cáp",
                "Thiết bị còn trong thời hạn bảo hành", today.minusDays(2), today.plusDays(3), null,
                new BigDecimal("200000"));
        RepairOrder o3 = order("SR-" + Year.now().getValue() + "-0003", dt3, staff, RepairStatus.PAID,
                "Không lên nguồn", "Hỏng bo nguồn, đã thay mới", "Vỏ tivi còn mới", null,
                "Sửa xong đã bàn giao", today.minusDays(10), today.minusDays(6), today.minusDays(5),
                new BigDecimal("850000"));
        RepairOrder o4 = order("SR-" + Year.now().getValue() + "-0004", dt5, null, RepairStatus.RECEIVED,
                "Bàn phím mất chữ, tiếng quạt ồn", null, "Máy còn mới nguyên", "Cáp sạc",
                "Khách mới gửi, chờ phân công kỹ thuật", today, today.plusDays(2), null,
                new BigDecimal("0"));
        repairOrderRepository.saveAll(java.util.List.of(o1, o2, o3, o4));
    }

    private void seedSpareParts() {
        if (sparePartRepository.count() > 0) {
            return;
        }
        List<SparePart> parts = new java.util.ArrayList<>();
        parts.add(part("SP-001", "Pin MacBook nguyên hộp", "Pin chính hãng cho MacBook",
                new BigDecimal("850000"), 5, 3));
        parts.add(part("SP-002", "Keo tản nhiệt", "Keo nhiệt CPU/GPU",
                new BigDecimal("50000"), 20, 5));
        parts.add(part("SP-003", "Bo nguồn TV Samsung", "Bo nguồn cho TV Samsung",
                new BigDecimal("1200000"), 2, 2));
        parts.add(part("SP-004", "Bảo trì dàn loa", "Vệ sinh & bảo trì loa",
                new BigDecimal("150000"), 30, 5));
        parts.add(part("SP-005", "Màn hình laptop Dell 15.6\"", "Màn hình IPS cho Dell XPS",
                new BigDecimal("1800000"), 3, 2));
        parts.add(part("SP-006", "Pin Lenovo nguyên hộp", "Pin chính hãng IdeaPad",
                new BigDecimal("900000"), 1, 2));
        sparePartRepository.saveAll(parts);
        log.info("Đã tạo {} linh kiện mẫu cho kho.", parts.size());
    }

    private SparePart part(String code, String name, String desc,
                           BigDecimal price, int stock, int minStock) {
        SparePart p = new SparePart();
        p.setCode(code);
        p.setName(name);
        p.setDescription(desc);
        p.setUnitPrice(price);
        p.setQuantityInStock(stock);
        p.setMinStock(minStock);
        return p;
    }

    private Customer customer(String name, String phone, String email, String address) {
        Customer c = new Customer();
        c.setFullName(name);
        c.setPhone(phone);
        c.setEmail(email);
        c.setAddress(address);
        return c;
    }

    private Device device(Customer customer, String serial, String brand, String model,
                          DeviceType type, LocalDate purchase, LocalDate warrantyEnd) {
        Device d = new Device();
        d.setSerialNumber(serial);
        d.setBrand(brand);
        d.setModel(model);
        d.setDeviceType(type);
        d.setCustomer(customer);
        d.setPurchaseDate(purchase);
        d.setWarrantyEndDate(warrantyEnd);
        return d;
    }

    private RepairOrder order(String code, Device device, UserAccount tech,
                              RepairStatus status, String issue, String diagnosis, String condition,
                              String accessories, String note, LocalDate received, LocalDate expected,
                              LocalDate completed, BigDecimal laborCost) {
        RepairOrder o = new RepairOrder();
        o.setCode(code);
        o.setDevice(device);
        o.setTechnician(tech);
        o.setStatus(status);
        o.setIssueDescription(issue);
        o.setDiagnosis(diagnosis);
        o.setProductCondition(condition);
        o.setAccessories(accessories);
        o.setNote(note);
        o.setReceivedAt(received.atTime(LocalDateTime.now().toLocalTime()));
        o.setExpectedFinishDate(expected);
        o.setCompletedAt(completed != null ? completed.atTime(LocalDateTime.now().toLocalTime()) : null);
        if (status == RepairStatus.PAID && completed != null) {
            o.setPaidAt(completed.atTime(LocalDateTime.now().toLocalTime()));
        }
        o.setLaborCost(laborCost);
        return o;
    }
}
