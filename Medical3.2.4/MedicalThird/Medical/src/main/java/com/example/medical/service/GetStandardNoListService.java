package com.example.medical.service;

import com.example.medical.mapper.GetStandardNoListMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class GetStandardNoListService {

    @Autowired
    private GetStandardNoListMapper getStandardNoListMapper;

    /**
     * 获取所有标准编号列表
     * @return 标准编号列表
     */
    public List<String> getAllStandardNos() {
        return getStandardNoListMapper.getAllStandardNos();
    }
}