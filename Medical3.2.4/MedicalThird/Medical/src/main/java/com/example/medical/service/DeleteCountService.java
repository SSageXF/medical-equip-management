package com.example.medical.service;

import com.example.medical.mapper.DeleteCountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 删除账号相关服务
 */
@Service
public class DeleteCountService {

    @Autowired
    private DeleteCountMapper deleteCountMapper;

    /**
     * 根据用户ID删除账号
     *
     * @param userId 要删除的用户ID
     * @return 返回一个布尔值，表示删除操作是否成功
     */
    public boolean deleteUserAccount(String userId) {
        // 调用Mapper执行删除操作，并获取受影响的行数
        int affectedRows = deleteCountMapper.deleteUserByUserId(userId);

        // 如果受影响的行数大于0，说明删除成功，返回true；否则返回false
        return affectedRows > 0;
    }
}