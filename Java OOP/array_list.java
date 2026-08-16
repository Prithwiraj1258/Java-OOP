import java.util.ArrayList;

public class array_list {
    public static void main(String[] args) {
        ArrayList<Integer>number=new ArrayList<Integer>();
        System.out.println("Size ="+number.size());

        //adding elements
        number.add(10);
        number.add(20);
        number.add(30);

        number.add(3,40);

        // System.out.println(number);
        // System.out.println("Size ="+number.size());
        // for(int x : number)
        //     System.out.print(" "+x);
        // System.out.println();

        // //removing elements
        // number.remove(2);
        // System.out.println("After removing "+number);
        
        // number.removeAll(number);
        // System.out.println("After removing all"+number);
        //  number.clear();
        //  System.out.println(number);
         boolean check=number.isEmpty();
         System.out.println("arraylisy empty :"+check);

         boolean contain =number.contains(30);
         System.out.println("30 is in the list : "+contain);

        int pos = number.indexOf(40);
        System.out.println("The index of 40 is "+pos);

        number.set(3, 50); //replace
        System.out.println("after setting number"+number);

        int x =number.get(0);
        System.out.println("Index 0 :"+x);



    }
}
