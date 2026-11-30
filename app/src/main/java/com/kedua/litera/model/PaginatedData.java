package com.kedua.litera.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class PaginatedData<T> {
    @SerializedName("data")
    private List<T> data;

    public PaginatedData() {}

    public List<T> getData() {
        return data;
    }

    public void setData(List<T> data) {
        this.data = data;
    }
}
