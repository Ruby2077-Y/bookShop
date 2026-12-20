package com.example.bookshop.mapper;

import com.example.bookshop.entity.Order;
import com.example.bookshop.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrderMapper {

    // 插入订单，回填订单 id
    int insertOrder(Order order);

    // 插入一条明细
    int insertItem(OrderItem item);

    // 我的订单列表
    List<Order> listByUserId(@Param("userId") Integer userId);

    // 订单主表信息
    Order getOrderById(@Param("id") Integer id);

    // 订单明细列表（联表带书名）
    List<OrderItem> listItemsByOrderId(@Param("orderId") Integer orderId);

    // 扣库存，库存不足时返回 0
    int decreaseStock(@Param("bookId") Integer bookId,
                      @Param("count") Integer count);
}
