package com.example.bookshop.service.impl;

import com.example.bookshop.entity.Book;
import com.example.bookshop.mapper.FavouriteMapper;
import com.example.bookshop.service.FavouriteService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FavouriteServiceImpl implements FavouriteService {

    private final FavouriteMapper favouriteMapper;

    public FavouriteServiceImpl(FavouriteMapper favouriteMapper) {
        this.favouriteMapper = favouriteMapper;
    }

    @Override
    public boolean addFavourite(Integer userId, Integer bookId) {
        // 已收藏就不再插入
        if (favouriteMapper.checkExists(userId, bookId) > 0) {
            return false;
        }
        return favouriteMapper.insertFavourite(userId, bookId) > 0;
    }

    @Override
    public boolean removeFavourite(Integer userId, Integer bookId) {
        return favouriteMapper.deleteFavourite(userId, bookId) > 0;
    }

    @Override
    public List<Book> listFavourites(Integer userId) {
        return favouriteMapper.listByUserId(userId);
    }

    @Override
    public boolean isFavourited(Integer userId, Integer bookId) {
        return favouriteMapper.checkExists(userId, bookId) > 0;
    }
}
