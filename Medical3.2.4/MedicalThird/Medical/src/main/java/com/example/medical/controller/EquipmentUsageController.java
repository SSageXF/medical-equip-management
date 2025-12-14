package com.example.medical.controller;

import com.example.medical.entity.ExcelEquipmentUsage;
import com.example.medical.service.EquipmentUsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

// Spring Boot 3.x 使用 jakarta.validation

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/equipment-usage")
@RequiredArgsConstructor
public class EquipmentUsageController {

    private final EquipmentUsageService equipmentUsageService;

    /**
     * 根据ID查询使用设备
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getById(
            @PathVariable  Long id) {

        try {
            ExcelEquipmentUsage equipmentUsage = equipmentUsageService.getById(id);

            if (equipmentUsage == null) {
                return ResponseEntity.ok(buildResponse(404, false, "记录不存在", null));
            }

            return ResponseEntity.ok(buildResponse(200, true, "查询成功", equipmentUsage));
        } catch (Exception e) {
            log.error("查询使用设备记录失败, ID: {}", id, e);
            return ResponseEntity.ok(buildResponse(500, false, "查询失败: " + e.getMessage(), null));
        }
    }

    /**
     * 根据项目编号查询使用设备
     */
    @GetMapping("/project/{projectNo}")
    public ResponseEntity<Map<String, Object>> getByProjectNo(
            @PathVariable  String projectNo) {

        try {
            List<ExcelEquipmentUsage> list = equipmentUsageService.getByProjectNo(projectNo);
            return ResponseEntity.ok(buildResponse(200, true, "查询成功", list));
        } catch (Exception e) {
            log.error("根据项目编号查询使用设备失败, projectNo: {}", projectNo, e);
            return ResponseEntity.ok(buildResponse(500, false, "查询失败: " + e.getMessage(), null));
        }
    }

    /**
     * 根据文件ID和项目编号查询使用设备
     */
    @GetMapping("/file/{fileId}/project/{projectNo}")
    public ResponseEntity<Map<String, Object>> getByFileAndProject(
            @PathVariable  Long fileId,
            @PathVariable  String projectNo) {

        try {
            ExcelEquipmentUsage equipmentUsage = equipmentUsageService.getByFileAndProject(fileId, projectNo);

            if (equipmentUsage == null) {
                return ResponseEntity.ok(buildResponse(404, false, "记录不存在", null));
            }

            return ResponseEntity.ok(buildResponse(200, true, "查询成功", equipmentUsage));
        } catch (Exception e) {
            log.error("根据文件和项目查询使用设备失败, fileId: {}, projectNo: {}", fileId, projectNo, e);
            return ResponseEntity.ok(buildResponse(500, false, "查询失败: " + e.getMessage(), null));
        }
    }

    /**
     * 更新使用设备字段（通过ID）
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateUseEquipment(
            @PathVariable  Long id,
            @RequestParam  String useEquipment) {

        try {
            boolean success = equipmentUsageService.updateUseEquipment(id, useEquipment);

            if (success) {
                return ResponseEntity.ok(buildResponse(200, true, "更新成功", null));
            } else {
                return ResponseEntity.ok(buildResponse(404, false, "更新失败，记录不存在", null));
            }
        } catch (Exception e) {
            log.error("更新使用设备失败, ID: {}, 设备: {}", id, useEquipment, e);
            return ResponseEntity.ok(buildResponse(500, false, "更新失败: " + e.getMessage(), null));
        }
    }

    /**
     * 更新使用设备字段（通过文件ID和项目编号）
     */
    @PutMapping("/file/{fileId}/project/{projectNo}")
    public ResponseEntity<Map<String, Object>> updateUseEquipmentByProject(
            @PathVariable Long fileId,
            @PathVariable  String projectNo,
            @RequestParam  String useEquipment) {

        try {
            boolean success = equipmentUsageService.updateUseEquipmentByProject(fileId, projectNo, useEquipment);

            if (success) {
                return ResponseEntity.ok(buildResponse(200, true, "保存成功", null));
            } else {
                return ResponseEntity.ok(buildResponse(500, false, "保存失败", null));
            }
        } catch (Exception e) {
            log.error("保存使用设备失败, fileId: {}, projectNo: {}, 设备: {}",
                    fileId, projectNo, useEquipment, e);
            return ResponseEntity.ok(buildResponse(500, false, "保存失败: " + e.getMessage(), null));
        }
    }

    /**
     * 新增或更新使用设备记录
     * 修改说明：现在支持存在则更新，不存在则新增
     * 同一个(fileId, projectNo)只会有一条记录
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> addOrUpdateEquipmentUsage(
            @RequestBody  ExcelEquipmentUsage equipmentUsage) {

        try {
            log.info("接收设备使用请求: fileId={}, projectNo={}, useEquipment={}",
                    equipmentUsage.getFileId(), equipmentUsage.getProjectNo(), equipmentUsage.getUseEquipment());

            // 1. 先检查是否已存在相同 fileId 和 projectNo 的记录
            ExcelEquipmentUsage existing = equipmentUsageService.getByFileAndProject(
                    equipmentUsage.getFileId(),
                    equipmentUsage.getProjectNo()
            );

            boolean success;
            String operation;

            if (existing != null) {
                // 2. 存在则更新
                log.info("找到已存在的记录: id={}, 当前设备: {}", existing.getId(), existing.getUseEquipment());
                operation = "更新";

                // 更新现有记录的 useEquipment 字段
                existing.setUseEquipment(equipmentUsage.getUseEquipment());
                success = equipmentUsageService.updateEquipmentUsage(existing);

                if (success) {
                    log.info("更新成功: id={}, 新设备: {}", existing.getId(), equipmentUsage.getUseEquipment());
                }
            } else {
                // 3. 不存在则新增
                log.info("未找到现有记录，将创建新记录");
                operation = "新增";
                success = equipmentUsageService.addEquipmentUsage(equipmentUsage);

                if (success) {
                    log.info("新增成功: fileId={}, projectNo={}",
                            equipmentUsage.getFileId(), equipmentUsage.getProjectNo());
                }
            }

            if (success) {
                return ResponseEntity.ok(buildResponse(200, true, operation + "成功", null));
            } else {
                return ResponseEntity.ok(buildResponse(400, false, operation + "失败", null));
            }
        } catch (Exception e) {
            log.error("保存使用设备记录失败, fileId: {}, projectNo: {}, 错误: {}",
                    equipmentUsage.getFileId(), equipmentUsage.getProjectNo(), e.getMessage(), e);
            return ResponseEntity.ok(buildResponse(500, false, "保存失败: " + e.getMessage(), null));
        }
    }

    /**
     * 构建统一响应格式
     */
    private Map<String, Object> buildResponse(int code, boolean success, String message, Object data) {
        Map<String, Object> result = new HashMap<>(4);
        result.put("code", code);
        result.put("success", success);
        result.put("message", message);
        result.put("data", data);
        return result;
    }
}