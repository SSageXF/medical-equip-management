// ========== 全局模拟数据开关（集中管理） ==========
export const useMock = true; // true=启用模拟 | false=关闭模拟
// =================================================

// 模拟项目原始数据（匹配真实接口返回格式）
export const mockProjectList = [
  { fileId: 1, standardNo: 'YY/T 0002-2025', standardName: '医用防护服技术要求及检测方法', projectNo: '6.1.1', projectName: '液体阻隔效率' },
  { fileId: 1, standardNo: 'YY/T 0002-2025', standardName: '医用防护服技术要求及检测方法', projectNo: '6.1.2', projectName: '透气率' },
  { fileId: 1, standardNo: 'YY/T 0002-2025', standardName: '医用防护服技术要求及检测方法', projectNo: '6.1.3', projectName: '断裂强力' },
  { fileId: 2, standardNo: 'GB 19083-2010', standardName: '医用防护口罩技术要求', projectNo: '5.1', projectName: '过滤效率' },
  { fileId: 2, standardNo: 'GB 19083-2010', standardName: '医用防护口罩技术要求', projectNo: '5.2', projectName: '呼吸阻力' },
  { fileId: 2, standardNo: 'GB 19083-2010', standardName: '医用防护口罩技术要求', projectNo: '5.3', projectName: '密合性' },
  { fileId: 3, standardNo: 'YY/T 1499-2016', standardName: '医用外科口罩', projectNo: '4.1', projectName: '细菌过滤效率' },
  { fileId: 3, standardNo: 'YY/T 1499-2016', standardName: '医用外科口罩', projectNo: '4.2', projectName: '压力差' }
];

// 模拟获取项目列表（模拟网络延迟+返回数据）
export const mockGetProjectList = async () => {
  // 模拟800ms网络延迟
  await new Promise(resolve => setTimeout(resolve, 800));
  return { code: 200, data: mockProjectList };
};

// 模拟导出Excel（返回Blob格式，触发下载）
export const mockExportSelectedProjects = async (selectedItems) => {
  await new Promise(resolve => setTimeout(resolve, 500));
  // 模拟Excel内容（包含选中项目信息）
  const content = `模拟导出数据：\n${JSON.stringify(selectedItems, null, 2)}`;
  return new Blob([content], {
    type: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
  });
};