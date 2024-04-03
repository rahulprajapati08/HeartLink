package com.example.collegeromance.Matches;

import com.example.collegeromance.R;

public class MatchesObject {
    private String userId;
    private String name;
    public String profileImageUrl;
    private String fcmtoken;

    public MatchesObject() {
    }

    public String getFcmtoken() {
        return fcmtoken;
    }

    public void setFcmtoken(String fcmtoken) {
        this.fcmtoken = fcmtoken;
    }


    public MatchesObject (String userId, String name, String profileImageUrl){
        this.userId = userId;
        this.name = name;

            this.profileImageUrl = profileImageUrl;
    }

    public String getUserId(){
        return userId;
    }
    public void setUserID(String userID){
        this.userId = userId;
    }

    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name = name;
    }

    public String getProfileImageUrl(){

        return profileImageUrl;
    }
    public void setProfileImageUrl(String profileImageUrl){

        this.profileImageUrl = profileImageUrl;
    }
}