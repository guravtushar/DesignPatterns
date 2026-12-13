/*
The Observer Pattern is used when:
One object changes, and multiple other objects need to be notified automatically.

             change happens
                  │
                  ▼
          ┌───────────────┐
          │    Subject    │
          │               │
          │  subscribers  │
          └───────┬───────┘
                  │
          notify all observers
          ┌───────┼───────┐
          ▼       ▼       ▼
      Observer Observer Observer
         A        B        C

Real-world example
Think about a YouTube channel subscription.
You subscribe to a channel.
When the channel uploads a new video:

                    YouTube Channel
                         │
                         │ new video
                         ▼
                    notify subscribers
                         │
                    ┌────┼────┐
                    ▼    ▼    ▼
                    User1 User2 User3


2 Important concepts:
1. Subject
    The object whose state changes i.e class YouTubeChannel

2. Observer
    The objects intrested in changes i.e class Subscriber
*/



package ObserverDesignPattern;
import java.util.ArrayList;
import java.util.List;

//Observer interface
interface Observer{
    void update(String message);
}

//Concrete observer
class User implements Observer{
    private String name;
    public User(String name){
        this.name = name;
    }

    @Override
    public void update(String message){
        System.out.println(name + " received: "+ message);
    }
}

//Subject
class YouTubeChannel{
    private List<Observer> subscribers = new ArrayList<>();
    
    public void subscribe(Observer observer){
        subscribers.add(observer);
    }

    public void unsubscribe(Observer observer){
        subscribers.remove(observer);
    }

    public void uploadVideo(String video){
        System.out.println("Channel uploaded: " + video);
        notifySubscribers(video);
    }

    public void notifySubscribers(String video){
        for(Observer obs : subscribers){
            obs.update("New video uploaded : "+ video);
        }
    }
}


public class main {
    public static void main(String[] args){
        YouTubeChannel channel = new YouTubeChannel();

        Observer user1 = new User("Tushar");
        Observer user2 = new User("Rahul");
        Observer user3 = new User("John");

        channel.subscribe(user1);
        channel.subscribe(user2);
        channel.subscribe(user3);

        channel.uploadVideo("iphone 17 Review");

        channel.unsubscribe(user3);

        channel.uploadVideo("iphone 18 Review");
    }
    
}
