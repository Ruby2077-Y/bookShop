package com.example.bookshop.controller;

import com.example.bookshop.common.Result;
import com.example.bookshop.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // 提交订单：userId 从 token 取，Body 只需要 items
@PostMapping("/add")
public Result add(HttpServletRequest request, @RequestBody Map<String, Object> body){
        Integer userId = (Integer) request.getAttribute("userId");
        List<Map<String, Object>> items = (List<Map<String, Object>>) body.get("items");
        Integer orderId =orderService.createOrder(userId,items);
        return Result.success(orderId);
}

    // 我的订单列表：只查当前登录用户，不再接收 userId
    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(orderService.listMyOrders(userId));
    }

    // 订单详情
    @GetMapping("/detail")
    public Result detail(HttpServletRequest request,
                         @RequestParam Integer orderId) {
        Integer userId = (Integer) request.getAttribute("userId");
        return Result.success(orderService.getOrderDetail(orderId, userId));
    }
}