class Shape{
    double area(){
        System.out.println("Shape area");
        return 0;
    }

}
class rectangle extends Shape{
    double length,width;
   rectangle(double length , double width){
        this.length=length;
        this.width=width;
   }
   double area(){
    System.out.println("Area for rectangle");
    return length*width;
   }
}
class Triangle extends Shape{
    double base,height;
    Triangle(double base, double height){
        this.base=base;
        this.height=height;
    }
    double area (){
        System.out.println("Area for triangle");
        return 0.5*base*height;
    }
}

public class polymorphism2 {
    public static void main(String[] args) {
        Shape[] s= new Shape[3];
        s[0] = new Shape () ;
        s[1] = new rectangle (10,20) ;
        s[2] = new Triangle (10,20) ;

        for (int i = 0; i < 3; i++) {
        System. out.println (s[i].area ()) ;
                
            
            }
}
}
