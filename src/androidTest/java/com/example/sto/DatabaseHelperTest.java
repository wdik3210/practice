package com.example.sto;

import static org.junit.Assert.*;
import android.content.Context;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import com.example.sto.database.DatabaseHelper;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class DatabaseHelperTest {
    private DatabaseHelper dbHelper;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        dbHelper = new DatabaseHelper(context);
    }
    @Test
    public void testUserRegistrationAndLogin() {
        String testLogin = "test_user_" + System.currentTimeMillis();
        String testPass = "password123";
        String testRole = "client";
        boolean isRegistered = dbHelper.registerUser(testLogin, testPass, testRole);
        assertTrue("Пользователь должен успешно зарегистрироваться", isRegistered);

        String[] userData = dbHelper.checkUser(testLogin, testPass);

        assertNotNull("Данные пользователя не должны быть null", userData);
        assertEquals("Роль должна совпадать с зарегистрированной", testRole, userData[1]);
    }
    @Test
    public void testLoginWithWrongPassword() {
        String[] userData = dbHelper.checkUser("admin", "wrong_password_123");
        assertNull("Вход с неверным паролем должен возвращать null", userData);
    }
}