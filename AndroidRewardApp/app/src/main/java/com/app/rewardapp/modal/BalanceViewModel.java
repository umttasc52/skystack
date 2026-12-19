package com.app.rewardapp.modal;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import org.checkerframework.checker.nullness.qual.NonNull;

// 1. Shared ViewModel
public class BalanceViewModel extends AndroidViewModel {

    private final MutableLiveData<String> balance = new MutableLiveData<>();

    public BalanceViewModel(@NonNull Application application) {
        super(application);
    }

    public LiveData<String> getBalance() { return balance; }

    public void setBalance(String value) { balance.setValue(value); }
}