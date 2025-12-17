package com.example.medical.controller;

import com.example.medical.service.ErrorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/error")
public class ErrorController {

    @Autowired
    private ErrorService errorService;

    @GetMapping("/get_error_messages")
    public Map<String, Object> getAllErrors() {
        Map<String, Object> response = new HashMap<>();
        List<Map<String, Object>> errors = errorService.getAllErrors();

        response.put("code", 200);
        response.put("data", errors);
        return response;
    }

    @PostMapping("/update_appendix")
    public Map<String, Object> updateAppendix(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        String standardNo = (String) request.get("standard_no");
        Object appendixIdObj = request.get("appendix_id");
        String appendixData = (String) request.get("appendix_data");

        if (standardNo == null || appendixIdObj == null || appendixData == null) {
            response.put("code", 400);
            response.put("message", "参数不完整");
            return response;
        }

        Integer appendixId;
        if (appendixIdObj instanceof Integer) {
            appendixId = (Integer) appendixIdObj;
        } else if (appendixIdObj instanceof Number) {
            appendixId = ((Number) appendixIdObj).intValue();
        } else {
            response.put("code", 400);
            response.put("message", "appendix_id 必须是整数");
            return response;
        }

        int result = errorService.updateAppendixData(standardNo, appendixId, appendixData);

        if (result > 0) {
            response.put("code", 200);
            response.put("message", "更新成功");
        } else {
            response.put("code", 404);
            response.put("message", "未找到对应记录");
        }

        return response;
    }

    /**
     * 根据主表ID删除该文件及其所有关联子表数据
     * DELETE /error/delete_file/{fileId}
     */
    @DeleteMapping("/delete_file/{fileId}")
    public Map<String, Object> deleteFile(@PathVariable Long fileId) {
        Map<String, Object> response = new HashMap<>();

        if (fileId == null) {
            response.put("code", 400);
            response.put("message", "fileId 不能为空");
            return response;
        }

        int affected = errorService.deleteFileAndRelatedRecords(fileId);

        if (affected > 0) {
            response.put("code", 200);
            response.put("message", "删除成功");
            response.put("deleted", affected);
        } else {
            response.put("code", 404);
            response.put("message", "未找到对应的文件记录");
        }

        return response;
    }

    /**
     * 根据错误ID删除错误记录
     * DELETE /error/delete/{errorId}
     */
    @DeleteMapping("/delete/{errorId}")
    public Map<String, Object> deleteError(@PathVariable Integer errorId) {
        Map<String, Object> response = new HashMap<>();

        if (errorId == null) {
            response.put("code", 400);
            response.put("message", "errorId 不能为空");
            return response;
        }

        int affected = errorService.deleteErrorById(errorId);

        if (affected > 0) {
            response.put("code", 200);
            response.put("message", "删除成功");
        } else {
            response.put("code", 404);
            response.put("message", "未找到对应的错误记录");
        }

        return response;
    }

    /**
     * 提交错误：将错误状态从0（待处理）更新为1（已提交）
     * POST /error/submit/{errorId}
     */
    @PostMapping("/submit/{errorId}")
    public Map<String, Object> submitError(@PathVariable Integer errorId) {
        Map<String, Object> response = new HashMap<>();

        if (errorId == null) {
            response.put("code", 400);
            response.put("message", "errorId 不能为空");
            return response;
        }

        int affected = errorService.submitError(errorId);

        if (affected > 0) {
            response.put("code", 200);
            response.put("message", "提交成功");
        } else {
            response.put("code", 404);
            response.put("message", "未找到对应的错误记录或错误状态不是待处理（0）");
        }

        return response;
    }

    /**
     * 新增错误记录
     * POST /error/add
     */
    @PostMapping("/add")
    public Map<String, Object> addError(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();

        String standardNo = (String) request.get("standard_no");
        String standardName = (String) request.get("standard_name");
        String errorInfo = (String) request.get("error_info");

        // 参数校验
        if (standardNo == null || standardNo.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "standard_no（国标编号）不能为空");
            return response;
        }

        if (standardName == null || standardName.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "standard_name（国标名称）不能为空");
            return response;
        }

        if (errorInfo == null || errorInfo.trim().isEmpty()) {
            response.put("code", 400);
            response.put("message", "error_info（报错信息）不能为空");
            return response;
        }

        int affected = errorService.addError(standardNo, standardName, errorInfo);

        if (affected > 0) {
            response.put("code", 200);
            response.put("message", "新增成功");
        } else if (affected == -2) {
            response.put("code", 400);
            response.put("message", "该标准编号在标准库中不存在（可能是空格/破折号格式不同），请确认标准已入库后再报错");
        } else {
            response.put("code", 500);
            response.put("message", "新增失败，请检查数据格式或数据库连接");
        }

        return response;
    }
}

