package com.techtitans.usman.usmanmartbuyer.helperclasses;

// Data.java
public class Data {
    private String title;
    private String body;
    private String senderId; // The Buyer's ID
    private String storeId;  // The Seller's Store ID

    public Data(String title, String body, String senderId, String storeId) {
        this.title = title;
        this.body = body;
        this.senderId = senderId;
        this.storeId = storeId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }
}
