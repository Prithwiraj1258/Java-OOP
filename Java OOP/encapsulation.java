// . There are four types of access modifier in java.
// 1. private
// 2. default
// 3. protected
// 4. public
class person{
   private String name; 
   private int age;
   public void setName(String name){ //setter
        this.name=name;
   }
   public String getName(){ //getter
     return name;
   }
   public void setAge(int age){ //setter
    this.age=age;
   }
   public int getAge(){ //getter
      return age;
   }
   void display(){
    System.out.println("Name :"+name);
    System.out.println("Age :"+age);
   }
}
public class encapsulation {
    public static void main(String[] args) {
        person p1=new person();
        p1.setName("Anisul");
        System.out.println(p1.getName());
        p1.setAge(27);
        System.out.println(p1.getAge());
    }
}
