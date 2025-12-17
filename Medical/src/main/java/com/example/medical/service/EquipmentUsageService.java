package com.example.medical.service;

import com.example.medical.entity.ExcelEquipmentUsage;
import com.example.medical.mapper.EquipmentUsageMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EquipmentUsageService {

    private final EquipmentUsageMapper equipmentUsageMapper;

    /**
     * 根据ID查询使用设备记录
     */
    public ExcelEquipmentUsage getById(Long id) {
        if (id == null || id <= 0) {
            log.warn("查询ID无效: {}", id);
            return null;
        }

        try {
            return equipmentUsageMapper.selectById(id);
        } catch (Exception e) {
            log.error("查询使用设备记录失败, ID: {}", id, e);
            return null;
        }
    }

    /**
     * 根据项目编号查询使用设备记录
     */
    public List<ExcelEquipmentUsage> getByProjectNo(String projectNo) {
        if (!StringUtils.hasText(projectNo)) {
            log.warn("查询项目编号为空");
            return List.of();
        }

        try {
            return equipmentUsageMapper.selectByProjectNo(projectNo);
        } catch (Exception e) {
            log.error("根据项目编号查询使用设备记录失败, projectNo: {}", projectNo, e);
            return List.of();
        }
    }

    /**
     * 根据文件ID和项目编号查询使用设备记录
     */
    public ExcelEquipmentUsage getByFileAndProject(Long fileId, String projectNo) {
        if (fileId == null || fileId <= 0 || !StringUtils.hasText(projectNo)) {
            log.warn("查询参数无效, fileId: {}, projectNo: {}", fileId, projectNo);
            return null;
        }

        try {
            return equipmentUsageMapper.selectByFileAndProject(fileId, projectNo);
        } catch (Exception e) {
            log.error("根据文件和项目查询使用设备记录失败, fileId: {}, projectNo: {}", fileId, projectNo, e);
            return null;
        }
    }

    /**
     * 更新使用设备字段（通过ID）
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUseEquipment(Long id, String useEquipment) {
        // 参数校验
        if (id == null || id <= 0) {
            log.warn("更新使用设备失败: ID无效");
            return false;
        }

        if (!StringUtils.hasText(useEquipment)) {
            log.warn("更新使用设备失败: 使用设备内容为空");
            return false;
        }

        // 检查记录是否存在
        ExcelEquipmentUsage existing = equipmentUsageMapper.selectById(id);
        if (existing == null) {
            log.warn("更新使用设备失败: 记录不存在, ID: {}", id);
            return false;
        }

        try {
            // 执行更新
            int rows = equipmentUsageMapper.updateUseEquipment(id, useEquipment);

            boolean success = rows > 0;
            if (success) {
                log.info("更新使用设备成功, ID: {}, 新设备: {}", id, useEquipment);
            } else {
                log.warn("更新使用设备未影响任何行, ID: {}", id);
            }
            return success;
        } catch (Exception e) {
            log.error("更新使用设备失败, ID: {}, 设备: {}", id, useEquipment, e);
            throw new RuntimeException("更新使用设备失败", e);
        }
    }

    /**
     * 更新使用设备记录（通过实体对象）
     * 新增方法：用于方案二的更新操作
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateEquipmentUsage(ExcelEquipmentUsage equipmentUsage) {
        if (equipmentUsage == null || equipmentUsage.getId() == null) {
            log.warn("更新使用设备记录失败: 参数无效");
            return false;
        }

        if (!StringUtils.hasText(equipmentUsage.getUseEquipment())) {
            log.warn("更新使用设备记录失败: 使用设备内容为空");
            return false;
        }

        try {
            // 检查记录是否存在
            ExcelEquipmentUsage existing = equipmentUsageMapper.selectById(equipmentUsage.getId());
            if (existing == null) {
                log.warn("更新使用设备记录失败: 记录不存在, ID: {}", equipmentUsage.getId());
                return false;
            }

            // 执行更新
            int rows = equipmentUsageMapper.updateUseEquipment(
                    equipmentUsage.getId(),
                    equipmentUsage.getUseEquipment()
            );

            boolean success = rows > 0;
            if (success) {
                log.info("更新使用设备记录成功, ID: {}, 新设备: {}",
                        equipmentUsage.getId(), equipmentUsage.getUseEquipment());
            } else {
                log.warn("更新使用设备记录未影响任何行, ID: {}", equipmentUsage.getId());
            }
            return success;
        } catch (Exception e) {
            log.error("更新使用设备记录失败, ID: {}", equipmentUsage.getId(), e);
            throw new RuntimeException("更新使用设备记录失败", e);
        }
    }

    /**
     * 更新使用设备字段（通过文件ID和项目编号）
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUseEquipmentByProject(Long fileId, String projectNo, String useEquipment) {
        // 参数校验
        if (fileId == null || fileId <= 0) {
            log.warn("更新使用设备失败: 文件ID无效");
            return false;
        }

        if (!StringUtils.hasText(projectNo)) {
            log.warn("更新使用设备失败: 项目编号为空");
            return false;
        }

        if (!StringUtils.hasText(useEquipment)) {
            log.warn("更新使用设备失败: 使用设备内容为空");
            return false;
        }

        try {
            // 1. 先查询是否已存在记录
            log.debug("开始查询设备记录, fileId: {}, projectNo: {}", fileId, projectNo);
            ExcelEquipmentUsage existing = equipmentUsageMapper.selectByFileAndProject(fileId, projectNo);

            log.debug("查询结果: {}", existing != null ? "找到记录" : "未找到记录");

            int rows;

            if (existing != null) {
                // 2. 存在则更新
                log.info("更新已存在的设备记录, fileId: {}, projectNo: {}", fileId, projectNo);
                log.info("当前设备: {}, 新设备: {}", existing.getUseEquipment(), useEquipment);
                rows = equipmentUsageMapper.updateByFileAndProject(fileId, projectNo, useEquipment);
                log.info("更新操作完成, 影响行数: {}", rows);
            } else {
                // 3. 不存在则新增
                log.info("新增设备记录, fileId: {}, projectNo: {}", fileId, projectNo);
                ExcelEquipmentUsage newRecord = new ExcelEquipmentUsage();
                newRecord.setFileId(fileId);
                newRecord.setProjectNo(projectNo);
                newRecord.setUseEquipment(useEquipment);
                rows = equipmentUsageMapper.insert(newRecord);
                log.info("新增操作完成, 影响行数: {}", rows);
            }

            boolean success = rows > 0;
            if (success) {
                log.info("保存使用设备成功, fileId: {}, projectNo: {}, 设备: {}",
                        fileId, projectNo, useEquipment);
            } else {
                log.warn("保存使用设备未影响任何行, fileId: {}, projectNo: {}", fileId, projectNo);
            }
            return success;
        } catch (Exception e) {
            log.error("保存使用设备失败, fileId: {}, projectNo: {}, 设备: {}, 错误详情: {}",
                    fileId, projectNo, useEquipment, e.getMessage(), e);
            throw new RuntimeException("保存使用设备失败", e);
        }
    }

    /**
     * 新增使用设备记录
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addEquipmentUsage(ExcelEquipmentUsage equipmentUsage) {
        if (equipmentUsage == null || equipmentUsage.getFileId() == null ||
                !StringUtils.hasText(equipmentUsage.getProjectNo()) ||
                !StringUtils.hasText(equipmentUsage.getUseEquipment())) {
            log.warn("新增使用设备记录失败: 参数无效");
            return false;
        }

        try {
            int rows = equipmentUsageMapper.insert(equipmentUsage);
            boolean success = rows > 0;
            if (success) {
                log.info("新增使用设备记录成功, fileId: {}, projectNo: {}",
                        equipmentUsage.getFileId(), equipmentUsage.getProjectNo());
            }
            return success;
        } catch (Exception e) {
            log.error("新增使用设备记录失败, fileId: {}, projectNo: {}",
                    equipmentUsage.getFileId(), equipmentUsage.getProjectNo(), e);
            throw new RuntimeException("新增使用设备记录失败", e);
        }
    }

    /**
     * 新增或更新使用设备记录
     * 统一方法：存在则更新，不存在则新增
     * 可用于简化Controller调用
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdateEquipmentUsage(ExcelEquipmentUsage equipmentUsage) {
        // 参数校验
        if (equipmentUsage == null || equipmentUsage.getFileId() == null ||
                !StringUtils.hasText(equipmentUsage.getProjectNo()) ||
                !StringUtils.hasText(equipmentUsage.getUseEquipment())) {
            log.warn("保存使用设备记录失败: 参数无效");
            return false;
        }

        try {
            // 1. 先查询是否已存在相同 fileId 和 projectNo 的记录
            ExcelEquipmentUsage existing = getByFileAndProject(
                    equipmentUsage.getFileId(),
                    equipmentUsage.getProjectNo()
            );

            boolean success;

            if (existing != null) {
                // 2. 存在则更新
                log.info("更新设备记录, id: {}, fileId: {}, projectNo: {}",
                        existing.getId(), equipmentUsage.getFileId(), equipmentUsage.getProjectNo());

                existing.setUseEquipment(equipmentUsage.getUseEquipment());
                success = updateEquipmentUsage(existing);
            } else {
                // 3. 不存在则新增
                log.info("新增设备记录, fileId: {}, projectNo: {}",
                        equipmentUsage.getFileId(), equipmentUsage.getProjectNo());
                success = addEquipmentUsage(equipmentUsage);
            }

            return success;
        } catch (Exception e) {
            log.error("保存使用设备记录失败, fileId: {}, projectNo: {}",
                    equipmentUsage.getFileId(), equipmentUsage.getProjectNo(), e);
            throw new RuntimeException("保存使用设备记录失败", e);
        }
    }
}