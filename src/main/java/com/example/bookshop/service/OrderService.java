package com.example.bookshop.service;

import com.example.bookshop.entity.Order;
import java.util.List;
import java.util.Map;

public interface OrderService {

    // 提交订单，返回订单 id
    Integer createOrder(Integer userId, List<Map<String, Object>> items);

    // 我的订单列表
    List<Order> listMyOrders(Integer userId);

    // 订单详情（含明细）
    Order getOrderDetail(Integer orderId,Integer userId);
}
