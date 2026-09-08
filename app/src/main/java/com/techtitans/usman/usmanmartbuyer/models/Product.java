package com.techtitans.usman.usmanmartbuyer.models;

import java.io.Serializable;

public class Product implements Serializable {
    String productId,sellerId,productTitle,productDes,category;

    String  images;
    String bulletPoints;
    String tags;
    double price;
    int quantity;
    String mainImage;
    float rating=5,totalRating=0,sale=0;
    int reviewCount=0;

    public Product(){

    }
    public Product(String sellerId, String productTitle, String productDes, String category, double price) {
        this.sellerId = sellerId;
        this.productTitle = productTitle;
        this.productDes = productDes;
        this.category = category;
        this.price = price;
    }

    public Product(String sellerId, String productTitle, String productDes, String category, String images, String bulletPoints, String tags, double price,int quantity) {
        this.sellerId = sellerId;
        this.productTitle = productTitle;
        this.productDes = productDes;
        this.category = category;
        this.images = images;
        this.bulletPoints = bulletPoints;
        this.tags = tags;
        this.price = price;
        this.quantity=quantity;
    }

    public Product(String productId, String productTitle, double price, int quantity,String images) {
        this.productId = productId;
        this.productTitle = productTitle;
        this.price = price;
        this.images = images;
        this.quantity=quantity;
    }

    public Product(Product p){
        if (p != null) {
            this.productId = p.productId;
            this.sellerId = p.sellerId;
            this.productTitle = p.productTitle;
            this.productDes = p.productDes;
            this.category = p.category;
            this.images = p.images;
            this.bulletPoints = p.bulletPoints;
            this.tags = p.tags;
            this.price = p.price;
            this.quantity = p.quantity;
            this.mainImage = p.mainImage;
            this.rating = p.rating;
            this.sale = p.sale;
        }
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSellerId() {
        return sellerId;
    }

    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getProductTitle() {
        return productTitle;
    }

    public void setProductTitle(String productTitle) {
        this.productTitle = productTitle;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getProductDes() {
        return productDes;
    }

    public void setProductDes(String productDes) {
        this.productDes = productDes;
    }

    public String getImages() {
        return images;
    }


    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public String getBulletPoints() {
        return bulletPoints;
    }

    public void setBulletPoints(String bulletPoints) {
        this.bulletPoints = bulletPoints;
    }

    public String getMainImage(){
        if(images.isEmpty())
            return "";
        else if (images.contains("&&")) {
            String[] arr=images.split("&&");
            return arr[0];
        } else
            return images;
    }

    public void setMainImage(String mainImage) {
        this.mainImage = mainImage;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public float getSale() {
        return sale;
    }

    public void setSale(float sale) {
        this.sale = sale;
    }

    public int getReviewCount() {
        return reviewCount;
    }

    public void setReviewCount(int reviewCount) {
        this.reviewCount = reviewCount;
    }

    public float getTotalRating() {
        return totalRating;
    }

    public void setTotalRating(float totalRating) {
        this.totalRating = totalRating;
    }
}
