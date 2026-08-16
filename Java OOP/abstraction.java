// · What is Abstraction ?
// . Abstraction is the process of hiding the implementation details
// and showing only the functionality to the user.
abstract class MobileUser {
    abstract void sendMsg();  // abstract method - কোনো body নেই
    
    void call() {              // normal method - body আছে
        System.out.println("Calling method");
    }
}

class Rahim extends MobileUser {
    //call(),sendMsg() both are here
    @Override //must override korte hobe
    void sendMsg() {
        System.out.println("Rahim is sending a message");
    }
}
class Karim extends MobileUser {
      //call(),sendMsg() both are here
    @Override //must override korte hobe
    void sendMsg() {
        System.out.println("Karim is sending a message");
    }
}


public class abstraction {
    public static void main(String[] args) {
        MobileUser mu;  // reference method
        mu =new Rahim();
        mu.sendMsg();
        mu.call();

        mu=new Karim();
        mu.sendMsg();
      
    }
}
// · Abstract class : abstract class A { }
// . Abstract class can't be instantiated.
// . Abstract class can have abstract and non abstract method(
// concrete method)
// . If you extend an abstract class you have to use all its abstract
// methods or you have to declare the class as Abstract itself.

//Output
// Rahim is sending a message
// Calling method
// Karim is sending a message