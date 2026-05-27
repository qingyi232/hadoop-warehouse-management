import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import MainLayout from './layouts/MainLayout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import InboundList from './pages/inbound/InboundList'
import InboundDetail from './pages/inbound/InboundDetail'
import InboundCreate from './pages/inbound/InboundCreate'
import OutboundList from './pages/outbound/OutboundList'
import OutboundDetail from './pages/outbound/OutboundDetail'
import OutboundCreate from './pages/outbound/OutboundCreate'
import InventoryList from './pages/inventory/InventoryList'
import StockCheckList from './pages/stockcheck/StockCheckList'
import StockCheckDetail from './pages/stockcheck/StockCheckDetail'
import ProductList from './pages/base/ProductList'
import WarehouseList from './pages/base/WarehouseList'
import LocationList from './pages/base/LocationList'
import UserList from './pages/system/UserList'
import HadoopStatus from './pages/hadoop/HadoopStatus'
import HBaseFlows from './pages/hadoop/HBaseFlows'
import ReportPage from './pages/hadoop/ReportPage'

const PrivateRoute = ({ children }) => {
  const token = localStorage.getItem('token')
  return token ? children : <Navigate to="/login" replace />
}

const App = () => {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/" element={<PrivateRoute><MainLayout /></PrivateRoute>}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="dashboard" element={<Dashboard />} />
        <Route path="inbound" element={<InboundList />} />
        <Route path="inbound/create" element={<InboundCreate />} />
        <Route path="inbound/:id" element={<InboundDetail />} />
        <Route path="outbound" element={<OutboundList />} />
        <Route path="outbound/create" element={<OutboundCreate />} />
        <Route path="outbound/:id" element={<OutboundDetail />} />
        <Route path="inventory" element={<InventoryList />} />
        <Route path="stock-check" element={<StockCheckList />} />
        <Route path="stock-check/:id" element={<StockCheckDetail />} />
        <Route path="products" element={<ProductList />} />
        <Route path="warehouses" element={<WarehouseList />} />
        <Route path="locations" element={<LocationList />} />
        <Route path="users" element={<UserList />} />
        <Route path="hadoop-status" element={<HadoopStatus />} />
        <Route path="hbase-flows" element={<HBaseFlows />} />
        <Route path="reports" element={<ReportPage />} />
      </Route>
    </Routes>
  )
}

export default App
