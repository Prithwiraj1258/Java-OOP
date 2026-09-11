
class Person {
    void display() {
        System.out.println("I am a person");
    }
}

class Teacher extends Person {
    @Override
    void display() {
        System.out.println("I am a teacher");
    }
    
}

class Student extends Person {
    @Override
    void display() {
        System.out.println("I am a student");
    }
}

public class polymosphism {
    public static void main(String[] args) {
        Person p = new Person();
        p.display();
        p = new Teacher(); //parent reference,child object
        p.display();
        p = new Student(); //parent reference,child object
        p.display();
        // Polymorphism is a mechanism where a
        // parent class reference variable can take
        // many forms (It can refer object from
        // different classes.)
    }
}