class Student{
    String name;
    int id;
    static String university="PSTU";// same for all object
    Student (String n, int i){
        name=n;
        id=i;
    }
    void displayInfo(){
        System.out.println("Name :"+name);
        System.out.println("Id : "+id);
        System.out.println("University :" +university);
    }
}
public class static_variable {
    //static keyword is used for memory management
    //it makes the program more efficient by saving memory
    public static void main(String[] args) {
    Student s1= new Student("Anisul",101);
    s1.displayInfo();
    Student s2= new Student("Prithwi",102);
    s2.displayInfo();
    }
    
}
// Name :Anisul
// Id : 101
// University :PSTU ->sobar jonno same
// Name :Prithwi
// Id : 102
// University :PSTU