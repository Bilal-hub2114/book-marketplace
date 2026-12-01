package com.bilalay.book_marketplace.dto;

import com.bilalay.book_marketplace.entity.User;

public class UserResponse {

    private Long id;
    private String fullName;
    private String city;

    public UserResponse(Long id, String fullName, String city){
        this.id=id;
        this.fullName=fullName;
        this.city=city;
    }

    public static UserResponse fromEntity(User user){
        return new UserResponse(user.getId(), user.getFullName(),user.getCity());
    }

    public Long getID(){return id;}
    public String getFullName(){return fullName;}
    public String getCity(){return city;}

}
