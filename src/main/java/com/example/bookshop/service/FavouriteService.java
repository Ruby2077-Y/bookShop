package com.example.bookshop.service;

import com.example.bookshop.entity.Book;
import java.util.List;

public interface FavouriteService {

    boolean addFavourite(Integer userId, Integer bookId);

    boolean removeFavourite(Integer userId, Integer bookId);

    List<Book> listFavourites(Integer userId);

    boolean isFavourited(Integer userId, Integer bookId);
}
