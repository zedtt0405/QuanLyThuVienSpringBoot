package com.example.demo.dto;

public class TopBorrowerDTO {
    private String username;
    private long total;

    public TopBorrowerDTO(String username, long total) {
        this.username = username;
        this.total = total;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getTotal() {
        return total;
    }

    public void setTotal(long total) {
        this.total = total;
    }
}
