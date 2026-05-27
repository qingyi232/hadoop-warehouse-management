import request from './request'

// 认证
export const authApi = {
  login: (data) => request.post('/auth/login', data),
  getUserInfo: () => request.get('/auth/info'),
}

// Dashboard
export const dashboardApi = {
  getOverview: () => request.get('/dashboard/overview'),
  getTrends: (days = 7) => request.get('/dashboard/trends', { params: { days } }),
  getTopInventory: (warehouseId) => request.get('/dashboard/top-inventory', { params: { warehouseId } }),
}

// 入库管理
export const inboundApi = {
  list: (params) => request.get('/inbound', { params }),
  getDetail: (id) => request.get(`/inbound/${id}`),
  create: (data) => request.post('/inbound', data),
  approve: (id) => request.put(`/inbound/${id}/approve`),
  receive: (id, data) => request.put(`/inbound/${id}/receive`, data),
  putOnShelf: (id) => request.put(`/inbound/${id}/shelf`),
  recommendLocations: (warehouseId, limit = 5) =>
    request.get('/inbound/locations/recommend', { params: { warehouseId, limit } }),
}

// 出库管理
export const outboundApi = {
  list: (params) => request.get('/outbound', { params }),
  getDetail: (id) => request.get(`/outbound/${id}`),
  create: (data) => request.post('/outbound', data),
  approve: (id) => request.put(`/outbound/${id}/approve`),
  pick: (id, params) => request.put(`/outbound/${id}/pick`, null, { params }),
  confirm: (id) => request.put(`/outbound/${id}/confirm`),
}

// 库存管理
export const inventoryApi = {
  list: (params) => request.get('/inventory', { params }),
  getTotal: (productId, warehouseId) =>
    request.get('/inventory/total', { params: { productId, warehouseId } }),
  getLowStock: () => request.get('/inventory/low-stock'),
  getTop: (warehouseId) => request.get('/inventory/top', { params: { warehouseId } }),
}

// 盘点管理
export const stockCheckApi = {
  list: (params) => request.get('/stock-check', { params }),
  getDetail: (id) => request.get(`/stock-check/${id}`),
  create: (data) => request.post('/stock-check', data),
  submit: (id, data) => request.put(`/stock-check/${id}/submit`, data),
  approve: (id) => request.put(`/stock-check/${id}/approve`),
}

// 商品管理
export const productApi = {
  list: (params) => request.get('/products', { params }),
  listAll: () => request.get('/products/all'),
  getById: (id) => request.get(`/products/${id}`),
  getByBarcode: (barcode) => request.get(`/products/barcode/${barcode}`),
  create: (data) => request.post('/products', data),
  update: (id, data) => request.put(`/products/${id}`, data),
  delete: (id) => request.delete(`/products/${id}`),
}

// 仓库管理
export const warehouseApi = {
  list: (params) => request.get('/warehouses', { params }),
  listAll: () => request.get('/warehouses/all'),
  getById: (id) => request.get(`/warehouses/${id}`),
  create: (data) => request.post('/warehouses', data),
  update: (id, data) => request.put(`/warehouses/${id}`, data),
  delete: (id) => request.delete(`/warehouses/${id}`),
  // 库位
  listLocations: (params) => request.get('/warehouses/locations', { params }),
  createLocation: (data) => request.post('/warehouses/locations', data),
  updateLocation: (id, data) => request.put(`/warehouses/locations/${id}`, data),
  deleteLocation: (id) => request.delete(`/warehouses/locations/${id}`),
}

// 用户管理
export const userApi = {
  list: (params) => request.get('/users', { params }),
  create: (data) => request.post('/users', data),
  update: (id, data) => request.put(`/users/${id}`, data),
  delete: (id) => request.delete(`/users/${id}`),
  updateStatus: (id, status) => request.put(`/users/${id}/status`, { status }),
  resetPassword: (id, password) => request.put(`/users/${id}/reset-password`, { password }),
}

// Hadoop状态
export const hadoopApi = {
  getStatus: () => request.get('/hadoop/status'),
  queryHBaseInventory: (warehouseId, productId, batchNo) =>
    request.get('/hadoop/hbase/inventory', { params: { warehouseId, productId, batchNo } }),
  scanHBaseInventory: (warehouseId) =>
    request.get('/hadoop/hbase/inventory/scan', { params: { warehouseId } }),
  getInventoryHistory: (warehouseId, productId, batchNo) =>
    request.get('/hadoop/hbase/inventory/history', { params: { warehouseId, productId, batchNo } }),
  getRecentFlows: (limit = 50) => request.get('/hadoop/hbase/flows', { params: { limit } }),
  getFlowsByType: (type, limit = 50) =>
    request.get('/hadoop/hbase/flows/type', { params: { type, limit } }),
  listHdfsFiles: (path = '/warehouse') => request.get('/hadoop/hdfs/files', { params: { path } }),
  readHdfsFile: (path) => request.get('/hadoop/hdfs/read', { params: { path } }),
}

// 报表
export const reportApi = {
  generate: (type, startDate, endDate) =>
    request.get('/reports/generate', { params: { type, startDate, endDate } }),
  triggerDaily: () => request.post('/reports/daily'),
  triggerWeekly: () => request.post('/reports/weekly'),
  triggerMonthly: () => request.post('/reports/monthly'),
}
