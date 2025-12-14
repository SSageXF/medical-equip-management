// 设备使用相关API接口
import request from '@/utils/request';

// 添加使用设备
export const addEquipmentUsage = (data) => {
  return request({
    url: '/api/equipment-usage',
    method: 'POST',
    data: data
  });
};

// 获取使用设备信息
export const getEquipmentUsage = (fileId, projectNo) => {
  return request({
    url: '/api/equipment-usage',
    method: 'GET',
    params: { fileId, projectNo }
  });
};