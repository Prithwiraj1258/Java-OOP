class calculator{
    int square(int n){
      return   n*n;
      
    }
}
public class returning_a_value {
    
    public static void main(String[] args) {
        calculator ob1= new calculator();
        int n=5;
        int square= ob1.square(n);
        System.out.println("Number : "+n);
        System.out.println("Square : "+square);
    }

    }

