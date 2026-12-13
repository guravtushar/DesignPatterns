package SingletonPattern;

/*
The Singleton Pattern is used when you want to ensure that:
A Class has exactly one object throughout the application, and everyone gets access to that object.
A Common example is configuration manager, logger, or certain kinds of shared resource managers.
*/

class Logger{
    private static Logger instance;

    //Private constructor so as to block new Logger();
    private Logger(){
    }

    public static Logger getInstance(){
        if(instance == null){
            instance = new Logger();
        }
        return instance;
    }

    public void log(String message){
        System.out.println(message);
    }
}

public class main {
    public static void main(String[] args){
        Logger logger1 = Logger.getInstance();
        Logger logger2 = Logger.getInstance();

        logger1.log("Hello");
        System.out.println(logger1 == logger2);
    }
    
}
