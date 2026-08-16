// Method Overloading is a process that allows a class to have two or
// more methods having same name, as long as their parameter
// declarations are different.
// These methods are called overloaded methods.
class Test {

    void add(int a, int b) {
        System.out.println(a + b);
    }

    void add(double a, double b) {
        System.out.println(a + b);
    }

    void add(int a, int b, int c) {
        System.out.println(a + b + c);
    }

    void add() {
        System.out.println("Nothing to add");
    }
}

// Points to remember about method overloading
// 1. Same method names
// 2. Parameter lists are different
// 3. Inside the same class
public class Overload {
    public static void main(String[] args) {
        Test ob = new Test();
        ob.add();
        ob.add(2, 3);
        ob.add(2.5, 3.5);
        ob.add(1, 2, 3);
    }
}
// Nothing to add
// 5
// 6.0
// 6