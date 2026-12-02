package com.example.btl;

import com.example.btl.entity.Customer;
import com.example.btl.entity.Device;
import com.example.btl.entity.DeviceType;
import com.example.btl.entity.RepairItem;
import com.example.btl.entity.RepairOrder;
import com.example.btl.entity.RepairStatus;
import com.example.btl.entity.SparePart;
import com.example.btl.repository.AuditLogRepository;
import com.example.btl.repository.CustomerRepository;
import com.example.btl.repository.DeviceRepository;
import com.example.btl.repository.SparePartRepository;
import com.example.btl.service.CryptoService;
import com.example.btl.service.RepairService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Kiểm thử chuyên sâu các thành phần kỹ thuật cốt lõi:
 * 1. Mã hóa AES-256-GCM ngẫu nhiên IV + băm một chiều SHA-256 (phone_hash)
 * 2. Luồng trạng thái phiếu sửa chữa & trừ/hoàn tồn kho linh kiện tự động
 * 3. Ghi nhận Audit Log tự động qua Spring AOP (@Auditable)
 */
@SpringBootTest
@Transactional
class SecurityAndWorkflowServiceTests {

    @Autowired
    private CryptoService cryptoService;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private DeviceRepository deviceRepository;

    @Autowired
    private SparePartRepository sparePartRepository;

    @Autowired
    private RepairService repairService;

    @Autowired
    private AuditLogRepository auditLogRepository;

    @Test
    void aesGcmProducesDistinctCiphertextsWithDeterministicSha256Hash() {
        String rawPhone = "0356198184";

        String cipher1 = cryptoService.encrypt(rawPhone);
        String cipher2 = cryptoService.encrypt(rawPhone);

        assertNotNull(cipher1);
        assertTrue(cipher1.startsWith(CryptoService.PREFIX));
        // Cùng plaintext nhưng IV ngẫu nhiên 12-byte -> 2 bản mã phải khác nhau
        assertNotEquals(cipher1, cipher2);

        // Giải mã đều trả về đúng SĐT gốc
        assertEquals(rawPhone, cryptoService.decrypt(cipher1));
        assertEquals(rawPhone, cryptoService.decrypt(cipher2));

        // Băm SHA-256 cố định để đánh Index tra cứu và chống trùng lặp
        assertEquals(cryptoService.sha256Hex(rawPhone), cryptoService.sha256Hex(rawPhone));
    }

    @Test
    void repairWorkflowDeductsAndRestoresInventoryAndLogsAudit() {
        Customer customer = new Customer();
        customer.setFullName("Trinh Phan Chinh");
        customer.setPhone("0988777666");
        customer.setEmail("chinh.test@example.com");
        customer = customerRepository.saveAndFlush(customer);
        assertNotNull(customer.getPhoneHash());

        Device device = new Device();
        device.setCustomer(customer);
        device.setSerialNumber("SN-WORKFLOW-2026");
        device.setDeviceType(DeviceType.LAPTOP);
        device.setBrand("Dell");
        device.setModel("XPS 15");
        device = deviceRepository.saveAndFlush(device);

        SparePart part = new SparePart();
        part.setCode("PART-SSD-512");
        part.setName("SSD NVMe 512GB");
        part.setUnitPrice(new BigDecimal("1200000"));
        part.setQuantityInStock(5);
        part.setMinStock(2);
        part = sparePartRepository.saveAndFlush(part);

        long auditCountBefore = auditLogRepository.count();

        RepairOrder order = new RepairOrder();
        order.setDevice(device);
        order.setIssueDescription("Lỗi ổ cứng không nhận boot");
        order.setLaborCost(new BigDecimal("200000"));
        order = repairService.create(order);

        assertEquals(RepairStatus.RECEIVED, order.getStatus());
        assertTrue(auditLogRepository.count() > auditCountBefore);

        // Xuất 2 linh kiện -> tồn kho giảm từ 5 còn 3
        RepairItem item = repairService.addItem(order.getId(), part.getId(), null, 2, null);
        assertEquals(3, sparePartRepository.findById(part.getId()).orElseThrow().getQuantityInStock());
        assertEquals(new BigDecimal("2600000"), order.getTotalCost());

        // Xuất vượt quá số lượng tồn kho còn lại (đòi 4 trong khi còn 3) -> chặn lỗi
        final Long orderId = order.getId();
        final Long partId = part.getId();
        assertThrows(IllegalStateException.class,
                () -> repairService.addItem(orderId, partId, null, 4, null));

        // Hủy linh kiện khỏi phiếu -> hoàn lại đúng 5 sản phẩm vào kho
        repairService.removeItem(order.getId(), item.getId());
        assertEquals(5, sparePartRepository.findById(part.getId()).orElseThrow().getQuantityInStock());

        // Luồng chuyển trạng thái hợp lệ sang PAID & chặn sửa đổi khi đã CANCELLED
        order = repairService.changeStatus(order.getId(), RepairStatus.PAID);
        assertNotNull(order.getPaidAt());
        assertNotNull(order.getCompletedAt());

        RepairOrder cancelledOrder = new RepairOrder();
        cancelledOrder.setDevice(device);
        cancelledOrder.setIssueDescription("Khách đổi ý không sửa");
        cancelledOrder = repairService.create(cancelledOrder);
        repairService.changeStatus(cancelledOrder.getId(), RepairStatus.CANCELLED);

        final Long cancelledId = cancelledOrder.getId();
        assertThrows(IllegalStateException.class,
                () -> repairService.changeStatus(cancelledId, RepairStatus.IN_PROGRESS));
    }
}
