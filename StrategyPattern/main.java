/*
The strategy pattern is used when you have multiple ways of performing the same operation, and you want to choose the 
behavior dynamically without changing the main class
*/


//Strategy Interface
interface PaymentStrategy{
    void Pay(double amount);
}

//Concrete Strategy 1
class CreditCardPayment implements PaymentStrategy{
    @Override
    public void Pay(double amount){
        System.out.println("Processing Credit Card Payment...");
        System.out.println("Pain "+amount+" using Credit Card");
    }
}

//Concrete Strategy 2
class UPIPayment implements PaymentStrategy{
    @Override
    public void Pay(double amount){
        System.out.println("Processing UPI Payment...");
        System.out.println("Paid "+amount+" using UPI");
    }
}

//Concrete Strategy 3
class PayPalPayment implements PaymentStrategy{
    @Override
    public void Pay(double amount){
        System.out.println("Processing PayPal Payment...");
        System.out.println("Paid "+amount+" using PayPal");
    }
}

//Context
class PaymentService{
    private PaymentStrategy paymentStrategy;

    //Strategy to inject through constructor
    public PaymentService(PaymentStrategy paymentStrategy){
        this.paymentStrategy = paymentStrategy;
    }

    public void makePayment(double amount){
        paymentStrategy.Pay(amount);
    }
}

//Main Class
class Main{
    public static void main(String[] args){
        PaymentService paymentService = new PaymentService(new UPIPayment());
        paymentService.makePayment(1000);

        PaymentService paymentService2 = new PaymentService(new CreditCardPayment());
        paymentService2.makePayment(20000);

    }
}

