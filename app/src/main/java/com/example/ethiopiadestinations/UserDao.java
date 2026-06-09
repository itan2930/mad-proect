package com.example.ethiopiadestinations;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {
    @Insert
    long registerUser(User user);

    @Query("SELECT * FROM users WHERE email = :email AND password = :password LIMIT 1")
    User checkLogin(String email, String password);

    @Query("SELECT * FROM users WHERE userId = :id")
    User getUserById(int id);
}