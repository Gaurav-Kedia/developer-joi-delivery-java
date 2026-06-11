package com.tw.joi.delivery.domain;

import lombok.Builder;

import java.util.HashSet;
import java.util.Set;

public class ElectronicStore extends Outlet{
    private Set<ElectronicProduct> inventory=new HashSet<>();

    @Builder
    public ElectronicStore(String name, String description, String outletId) {
        super(name, description, outletId);
        this.inventory = new HashSet<>();
    }

}
