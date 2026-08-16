class Teacher {
  String name,gender;
  int phone;
  Teacher(){
    System.out.println("No information");
  }
  Teacher(String n,String g){
    name=n;
    gender=g;
  }
  Teacher(String n,String g,int p){
    name=n;
    gender=g;
    phone =p;
  }
   void displayInformation() {
        System.out.println("Name : " + name);
        System.out.println("Gender : " + gender);
        System.out.println("phone : " + phone);
        System.out.println();
    }
}
public class constructor_overloading {
    public static void main(String[] args) {
        Teacher  teacher1=new Teacher();
        Teacher teacher2=new Teacher("Anisul","Male");
        teacher2.displayInformation();
        Teacher teacher3=new Teacher("Lisa","Female",12345);
        teacher3.displayInformation();
    }
}
// No information
// Name : Anisul
// Gender : Male
// phone : 0

// Name : Lisa
// Gender : Female
// phone : 12345
