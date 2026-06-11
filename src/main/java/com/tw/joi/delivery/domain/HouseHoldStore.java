package com.tw.joi.delivery.domain;

import lombok.Builder;

import java.util.HashSet;
import java.util.Set;

public class HouseHoldStore extends Outlet{

    private Set<HouseHoldProduct> inventory=new HashSet<>();

    @Builder
    public HouseHoldStore(String name, String description, String outletId) {
        super(name, description, outletId);
        this.inventory = new HashSet<>();
    }

}
