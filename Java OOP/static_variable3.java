class Student{
    static int count = 0; //non static
    Student(){
        count++;
    }
    void totalStudent(){
        System.out.println("Total Student : "+count);
    }


}
public class static_variable3 {
    public static void main(String[] args) {
        Student s1=new Student();
        s1.totalStudent();
        Student s2=new Student();
        s2.totalStudent();
        Student s3=new Student();
        s3.totalStudent();
    }
    
}
//for non static
// Total Student : 1
// Total Student : 1 .reset hoy sob bar

// static
// Total Student : 1
// Total Student : 2
// Total Student : 3
