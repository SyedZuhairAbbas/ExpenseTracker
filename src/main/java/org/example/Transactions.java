package org.example;

public class Transactions {
    private String id;
    private double amount;
    private String description;
    private String date;
    private String category;
    private boolean isIncome;

    public Transactions ( double amount , String description, String date, String category, boolean isIncome){
        this.amount = amount;
        this.description = description;
        this.date = date;
        this.category = category;
        this.isIncome = isIncome;
    }

    public void setId(String id){
        this.id = id;
    }

    public String getId(){
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public String getDate(){
        return date;
    }

    public String getCategory(){
        return category;
    }

    public boolean isIncome(){
        return isIncome;
    }


}
