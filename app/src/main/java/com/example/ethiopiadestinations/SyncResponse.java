package com.example.ethiopiadestinations;

public class SyncResponse {
    private boolean success;
    private int serverBookingId;
    private String error;

    public boolean isSuccess() { return success; }
    public int getServerBookingId() { return serverBookingId; }
    public String getError() { return error; }
}