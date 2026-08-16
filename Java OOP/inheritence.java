class Person {
    String name;
    int age;
}

class Teacher extends Person {
    String subject;

    void displayInfo() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Subject: " + subject);
    }
}

public class inheritence {
    public static void main(String[] args) {
        Teacher t = new Teacher();
        t.name = "Rahim";
        t.age = 35;
        t.subject = "Mathematics";

        t.displayInfo();
    }
}