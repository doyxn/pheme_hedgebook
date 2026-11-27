package com.pheme.services;

import org.springframework.stereotype.Service;

@Service
public class DailySyncService {

    public void run() {
        downloadMarkets();
        downloadEvents();
    }

    private void downloadMarkets() {}

    private void downloadEvents() {}
}