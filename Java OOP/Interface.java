interface Animal  {
    public abstract void eat();
    
}
class Dog implements Animal{
    public void eat(){
        System.out.println("Dogs can eat egg");
    }
}
class Cat implements Animal{
    public void eat(){
        System.out.println("Cats can eat fish");
    }
}
public class Interface {
    public static void main(String[] args) {
        Dog d= new Dog();
        d.eat();
        Cat c= new Cat();
        c.eat();
        // Animal a = new Animal();//Interface er object create kora jay na


    }
}



// 3

// Interface
// 1. can only have abstract methods.

// 2. It supports multiple inheritance.
// 3. Can only have static and final variable.

// 4. Fully abstract.
// 5. Example

// interface Animal{
// void eat();
// }
// Abstract class
// 1. Can have abstract and non abstract
// methods.
// 2. It doesn't supports multiple inheritance.
// 3. Can have static, non static, final and non
// final variable.
// 4. Partial abstraction.
// 5. Example

// abstract class Animal{
// abstract void eat();
//}