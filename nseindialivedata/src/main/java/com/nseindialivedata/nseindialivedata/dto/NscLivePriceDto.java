package com.nseindialivedata.nseindialivedata.dto;

public class NscLivePriceDto {

    private String indexSymbol;
    private double last;
    private double variation;
    private double percentChange;

    private String date;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getIndexSymbol() {
        return indexSymbol;
    }
    public void setIndexSymbol(String indexSymbol) {
        this.indexSymbol = indexSymbol;
    }
    public double getLast() {
        return last;
    }
    public void setLast(double last) {
        this.last = last;
    }
    public double getVariation() {
        return variation;
    }
    public void setVariation(double variation) {
        this.variation = variation;
    }
    public double getPercentChange() {
        return percentChange;
    }
    public void setPercentChange(double percentChange) {
        this.percentChange = percentChange;
    }
}
