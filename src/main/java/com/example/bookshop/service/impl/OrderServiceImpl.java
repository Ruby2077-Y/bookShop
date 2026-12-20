package com.example.bookshop.service.impl;

import com.example.bookshop.entity.Book;
import com.example.bookshop.entity.Order;
import com.example.bookshop.entity.OrderItem;
import com.example.bookshop.mapper.BookMapper;
import com.example.bookshop.mapper.OrderMapper;
import com.example.bookshop.service.OrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final BookMapper bookMapper;

    public OrderServiceImpl(OrderMapper orderMapper, BookMapper bookMapper) {
        this.orderMapper = orderMapper;
        this.bookMapper = bookMapper;
    }

    @Override
    @Transactional   // 订单、明细、扣库存要么全成功，要么全回滚
    public Integer createOrder(Integer userId, List<Map<String, Object>> items) {
        if (items == null || items.isEmpty()) {
            throw new RuntimeException("下单商品不能为空");
        }

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> itemList = new ArrayList<>();

        // 先校验商品、算总价、组装明细
        for (Map<String, Object> item : items) {
            Integer bookId = ((Number) item.get("bookId")).intValue();
            Integer count = ((Number) item.get("count")).intValue();

            Book book = bookMapper.selectById(bookId);
            if (book == null) {
                throw new RuntimeException("图书不存在：" + bookId);
            }
            if (book.getStock() < count) {
                throw new RuntimeException("库存不足：" + book.getTitle());
            }

            BigDecimal itemPrice = book.getPrice().multiply(new BigDecimal(count));
            totalPrice = totalPrice.add(itemPrice);

            OrderItem orderItem = new OrderItem();
            orderItem.setBookId(bookId);
            orderItem.setCount(count);
            orderItem.setPrice(book.getPrice());
            itemList.add(orderItem);
        }

        // 1. 插入订单主表，回填 id
        Order order = new Order();
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setStatus(0);
        orderMapper.insertOrder(order);

        // 2. 插入明细，带上订单 id
        for (OrderItem orderItem : itemList) {
            orderItem.setOrderId(order.getId());
            orderMapper.insertItem(orderItem);
        }

        // 3. 扣库存
        for (OrderItem orderItem : itemList) {
            int rows = orderMapper.decreaseStock(orderItem.getBookId(), orderItem.getCount());
            if (rows == 0) {
                throw new RuntimeException("库存不足，下单失败");
            }
        }

        return order.getId();
    }


    @Override
    public List<Order> listMyOrders(Integer userId) {
        return orderMapper.listByUserId(userId);
    }

    @Override
    public Order getOrderDetail(Integer orderId, Integer userId) {
        Order order = orderMapper.getOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }
        // 归属校验：不是自己的订单，直接拒绝
        if (!userId.equals(order.getUserId())) {
            throw new RuntimeException("无权查看该订单");
        }
        order.setItems(orderMapper.listItemsByOrderId(orderId));
        return order;
    }
}
