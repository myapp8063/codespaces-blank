package com.apitestingide.model;

import java.util.ArrayList;
import java.util.List;

public class Collection {
    private int id;
    private String name;
    private List<ApiRequest> requests;

    public Collection(String name) {
        this.name = name;
        this.requests = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<ApiRequest> getRequests() {
        return requests;
    }

    public void addRequest(ApiRequest request) {
        this.requests.add(request);
    }

    @Override
    public String toString() {
        return name;
    }
}