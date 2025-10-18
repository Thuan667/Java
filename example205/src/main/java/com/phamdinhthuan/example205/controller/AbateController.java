package com.phamdinhthuan.example205.controller;

import com.phamdinhthuan.example205.dto.AbateDTO;
import com.phamdinhthuan.example205.Entity.Abate;
import com.phamdinhthuan.example205.service.AbateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/abate")
@CrossOrigin(origins = "http://localhost:3000", maxAge = 3600)
public class AbateController {

    @Autowired
    private AbateService abateService;

    // POST /abate
    @PostMapping
    public ResponseEntity<?> store(@RequestBody AbateDTO dto) {
        try {
            Abate abate = abateService.saveAbate(dto);
            return ResponseEntity.status(HttpStatus.CREATED).body(abate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Dữ liệu không hợp lệ: " + e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Lỗi hệ thống: " + e.getMessage());
        }
    }

    // GET /abate/getAll
    @GetMapping("/getAll")
    public ResponseEntity<List<Abate>> getAll() {
        return ResponseEntity.ok(abateService.getAllAbates());
    }

    // GET /abate/getAbate/{id}
    @GetMapping("/getAbate/{id}")
    public ResponseEntity<?> getAbateById(@PathVariable Long id) {
        Abate abate = abateService.getAbateById(id);
        return abate != null
                ? ResponseEntity.ok(abate)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Không tìm thấy đơn hàng với ID: " + id);
    }

    // GET /abate/getAbateUserId/{userId}  (status = 0)
    @GetMapping("/getAbateUserId/{userId}")
    public ResponseEntity<List<Abate>> getAbateByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(abateService.getAbatesByUserIdAndStatus(userId, 0));
    }

    // GET /abate/getAbateByUserId_status/{userId} (status = 1)
    @GetMapping("/getAbateByUserId_status/{userId}")
    public ResponseEntity<List<Abate>> getAbateByUserId_status(@PathVariable Long userId) {
        return ResponseEntity.ok(abateService.getAbatesByUserIdAndStatus(userId, 1));
    }

    // GET /abate/candAbate/{userId} (status = 2)
    @GetMapping("/candAbate/{userId}")
    public ResponseEntity<List<Abate>> candAbate(@PathVariable Long userId) {
        return ResponseEntity.ok(abateService.getAbatesByUserIdAndStatus(userId, 2));
    }

    // DELETE /abate/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        abateService.deleteAbate(id);
        return ResponseEntity.ok("Xóa đơn hàng thành công!");
    }

    // PUT /abate/{id}/update-status (status 0 → 1)
    @PutMapping("/{id}/update-status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id) {
        boolean updated = abateService.updateAbateStatus(id, 0, 1);
        return updated
                ? ResponseEntity.ok("Trạng thái đơn hàng đã được cập nhật thành công!")
                : ResponseEntity.badRequest().body("Không thể cập nhật trạng thái đơn hàng!");
    }

    // PUT /abate/{id}/cancel (status 0 → 2)
    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> checkCandAbate(@PathVariable Long id) {
        boolean updated = abateService.updateAbateStatus(id, 0, 2);
        return updated
                ? ResponseEntity.ok("Đơn hàng đã được hủy thành công!")
                : ResponseEntity.badRequest().body("Không thể hủy đơn hàng này!");
    }
    
    @GetMapping("/export")
    public ResponseEntity<String> exportAbatesToExcel() {
    try {
        // Lấy thư mục Downloads từ hệ thống
        String userHome = System.getProperty("user.home");
        if (userHome == null || userHome.isEmpty()) {
            return ResponseEntity.internalServerError().body("Lỗi: Không thể lấy thư mục người dùng (user.home)!");
        }

        // Định nghĩa đường dẫn tệp Excel lưu vào thư mục Downloads
        Path downloadPath = Paths.get(userHome, "Downloads", "abates.xlsx");

        // Kiểm tra xem thư mục Downloads đã tồn tại chưa, nếu chưa thì tạo mới
        File downloadDir = new File(userHome, "Downloads");
        if (!downloadDir.exists()) {
            boolean created = downloadDir.mkdirs();
            if (!created) {
                return ResponseEntity.internalServerError().body("Lỗi: Không thể tạo thư mục Downloads!");
            }
        }

        // Lấy dữ liệu abate từ cơ sở dữ liệu và xuất sang Excel
        ByteArrayInputStream in = abateService.exportAbatesToExcel();

        // Lưu tệp Excel vào thư mục Downloads
        Files.copy(in, downloadPath, java.nio.file.StandardCopyOption.REPLACE_EXISTING);

        return ResponseEntity.ok("File đã lưu thành công vào: " + downloadPath.toString());

    } catch (IOException e) {
        return ResponseEntity.internalServerError().body("Lỗi khi lưu file: " + e.getMessage());
    }
}

}
