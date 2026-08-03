package com.example.demo.service;

import com.example.demo.entity.Medicine;
import com.example.demo.repository.MedicineRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // 1. Lấy thông tin thuốc (Cache-Aside: Đã làm ở bài trước)
    @Cacheable(value = "medicines", key = "#id")
    public Medicine getMedicineById(Long id) {
        System.out.println("======> TRUY VẤN DATABASE DƯỚI REPOSITORY CHO ID: " + id + " <======");
        return medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc có ID: " + id));
    }

    // 2. Cập nhật thông tin thuốc (Bài mới: Bổ sung @CacheEvict)
    // Khi gọi hàm này, Key "medicines::<id>" trong Redis sẽ bị XÓA NGAY LẬP TỨC
    @CacheEvict(value = "medicines", key = "#id")
    public Medicine updateMedicine(Long id, Medicine medicineDetails) {
        System.out.println("======> CẬP NHẬT DATABASE VÀ XÓA CACHE CỦA ID: " + id + " <======");

        Medicine medicine = medicineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy thuốc có ID: " + id));

        medicine.setName(medicineDetails.getName());
        medicine.setPrice(medicineDetails.getPrice());

        return medicineRepository.save(medicine);
    }

    // Hàm phụ tạo dữ liệu ban đầu
    public Medicine createMedicine(Medicine medicine) {
        return medicineRepository.save(medicine);
    }
}