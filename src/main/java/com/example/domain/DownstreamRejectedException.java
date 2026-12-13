package com.example.domain;

public class DownstreamRejectedException extends RuntimeException {
    public DownstreamRejectedException(String message) {
        super(message);
    }
}