package com.example.beatysalon.ui;

import androidx.lifecycle.ViewModel;
import com.example.beatysalon.BookingsUtils;

public final class LoginViewModel extends ViewModel {
    public boolean validName(String name) { return BookingsUtils.isNameValid(name); }
    public boolean validPhone(String phone) { return BookingsUtils.isPhoneValid(phone); }
}
