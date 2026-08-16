class Student {

    String name;
    int roll;
    double gpa;

   
    void setInfo(String n, int r,double g){
        name=n;
        roll=r;
        gpa=g;

    }
    void displayInformation() {
        System.out.println("Name : " + name);
        System.out.println("Roll : " + roll);
        System.out.println("Gpa : " + gpa);
        System.out.println();
    }
}
public class parameterised_method {
    public static void main(String[] args) {
        
        Student s1 = new Student();
        s1.setInfo("Mahir", 2402062, 3.32);
        s1.displayInformation();
        ;
    }

}
// Name : Mahir
// Roll : 2402062
// Gpa : 3.32
