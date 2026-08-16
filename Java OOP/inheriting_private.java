class Person {
    private String name;
    private int age;

    String getName() {
        return name;
    }
    void setName(String name) {
        this.name = name;
    }
    public int getAge() {
        return age;
    }
    void setAge(int age) {
        this.age = age;
    }
}

class Teacher extends Person {
    private String qualification;

    String getQualification() {
        return qualification;
    }
    public void setQualification(String qualification) {
        this.qualification = qualification;
    }

    void displayInfo() {
        System.out.println("Name: " + getName());
        System.out.println("Age: " + getAge());
        System.out.println("Subject: " + getQualification());
    }
}

public class inheriting_private {
    public static void main(String[] args) {
        Teacher t1 = new Teacher();
        t1.setName("Anisul");
        t1.setAge(35);
        t1.setQualification("BSc in CSE");

       t1.displayInfo();

       
    }
}