package org.example.project.service;

import static org.example.project.utils.ApplicationConstants.*;

public class NotificationService {


    public String sendNotificationMessage(){
        try {
            System.out.println(NOTOFICATION_MESSAGE);
            return SUCCESS_CODE;
        } catch (Exception e){
            return ERROR_CODE;
        }
    }
}
