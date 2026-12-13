/*
The Factory Design Pattern is used when you want to create objects without exposing the object-creation logic to the code that uses those objects.
A simple way to remember it:
Factory = "You tell me what object you want; I'll decide how to create it."
*/


package FactoryPattern;


//Common Interface
interface Notification{
    void send(String message);
}

//Concreate Implementation
class EmailNotification implements Notification{
    @Override
    public void send(String message){
        System.out.println("Sending Email: "+message);
    }
}

class SMSNotification implements Notification{
    @Override
    public void send(String message){
        System.out.println("Sending SMS: "+message);
    }
}

class PushNotification implements Notification{
    @Override
    public void send(String message){
        System.out.println("Sending Push Notification: "+ message);
    }
}

//Factory Creation
class NotificationFactory{
    public static Notification createNotification(String type){
        if(type.equals("EMAIL")){
            return new EmailNotification();
        }

        if(type.equals("SMS")){
            return new SMSNotification();
        }

        if(type.equals("PUSH")){
            return new PushNotification();
        }

        throw new IllegalArgumentException("Unknown notification type: "+type);
    }
}

public class main {
    public static void main(String[] args){
        Notification notification = NotificationFactory.createNotification("EMAIL");
        notification.send("Your order has been shipped");

        Notification notification2 = NotificationFactory.createNotification("SMS");
        notification2.send("Your OTP is 1234");
    }
    
}
