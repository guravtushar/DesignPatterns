package AbstractFactoryPattern;



// The Abstract Factory Pattern is an extension of the Factory idea. The easiest way to understand it is:
// Factory creates one type of object. Abstract Factory creates a family of related objects.


//                    GUIFactory
//                   /          \
//                  /            \
//                  ↓              ↓
//          WindowsFactory        MacFactory
//              /       \             /      \
//              ↓         ↓           ↓        ↓
//      WindowsButton  WindowsCheckbox  MacButton  MacCheckbox

//Define the products
interface Button{
    void render();
}
interface Checkbox{
    void render();
}

//Concrete Products
class WindowsButton implements Button{
    @Override
    public void render(){
        System.out.println("Rendering Windows Button");
    }
}
class WindowsCheckbox implements Checkbox{
    @Override
    public void render(){
        System.out.println("Rendering Windows Checkbox");
    }
}

class MacButton implements Button{
    @Override
    public void render(){
        System.out.println("Rendering Mac Button");
    }
}
class MacCheckbox implements Checkbox{
    @Override
    public void render(){
        System.out.println("Rendering Mac Checkbox");
    }
}

//Create the abstract Factory
interface GUIFactory{
    Button createButton();
    Checkbox createCheckbox();
}

//Concrete Factories
//Windows Factory
class WindowsFactory implements GUIFactory{
    @Override
    public Button createButton(){
        return new WindowsButton();
    }

    @Override
    public Checkbox createCheckbox(){
        return new WindowsCheckbox();
    }
}
//Mac Factory
class MacFactory implements GUIFactory{
    @Override
    public Button createButton(){
        return new MacButton();
    }

    @Override
    public Checkbox createCheckbox(){
        return new MacCheckbox();
    }
}


//Application
class Application{
    private Button button;
    private Checkbox checkbox;
    public Application(GUIFactory factory){
        button = factory.createButton();
        checkbox = factory.createCheckbox();
    }
    
    public void render(){
        button.render();
        checkbox.render();
    }
}



public class main {
    public static void main(String[] args){
        //Choose the family
        GUIFactory factory = new WindowsFactory();

        //Application doesn't know concrete classes
        Application application = new Application(factory);
        application.render();
    }
}
