package com.example.medical.service;



import com.example.medical.mapper.FeedBackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 数据输入员反馈相关业务逻辑
 */
@Service
public class FeedBackService {

    @Autowired
    private FeedBackMapper feedBackMapper;

    /**
     * 更新错误数据的修改状态
     * @param errorId 错误ID
     * @param errorStatus 错误修改状态（如"fixed"/"completed"）
     * @param standNo 关联文件编号（可选）
     * @return 是否更新成功
     */
    public boolean updateErrorFixStatus(Integer errorId, String errorStatus, String standNo) {
        // 调用Mapper执行更新操作，返回影响行数
        int affectedRows = feedBackMapper.updateErrorStatusById(errorId, errorStatus, standNo);
        // 影响行数>0表示更新成功
        return affectedRows > 0;
    }
}