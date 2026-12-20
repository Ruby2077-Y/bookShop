package com.example.bookshop.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Book {
    private Integer id;
    private String title;          // 书名
    private String description;    // 简介
    private BigDecimal price;      // 价格
    private Integer sellerId;      // 卖家id
    private Integer stock;         // 库存
    private String author;         // 作者
    private Integer categoryId;     // 分类id
    private Integer likeCount;      // 收藏数
    private Integer commentCount;  // 评论数
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;

    // 关联查询出来的，表里没有
    private String sellerName;      // 卖家昵称
    private String categoryName;    // 分类名

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getSellerId() { return sellerId; }
    public void setSellerId(Integer sellerId) { this.sellerId = sellerId; }

    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Integer getCategoryId() { return categoryId; }
    public void setCategoryId(Integer categoryId) { this.categoryId = categoryId; }

    public Integer getLikeCount() { return likeCount; }
    public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }

    public Integer getCommentCount() { return commentCount; }
    public void setCommentCount(Integer commentCount) { this.commentCount = commentCount; }

    public LocalDateTime getCreatedTime() { return createdTime; }
    public void setCreatedTime(LocalDateTime createdTime) { this.createdTime = createdTime; }

    public LocalDateTime getUpdatedTime() { return updatedTime; }
    public void setUpdatedTime(LocalDateTime updatedTime) { this.updatedTime = updatedTime; }

    public String getSellerName() { return sellerName; }
    public void setSellerName(String sellerName) { this.sellerName = sellerName; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    private Integer status;   // 1上架 0下架

    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}