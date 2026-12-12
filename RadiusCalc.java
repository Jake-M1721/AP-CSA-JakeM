import java.util.Scanner;

public class RadiusCalc {

    // FIX: Moved Scanner to a static variable so all methods can access it
    // (previously declared inside main, causing errors in the other methods that were trying to use it)
    static Scanner s = new Scanner(System.in);

    /**
     * @param args the command line arguments
     */
    // Carry out calculations for circular items
    // such as a circle, a sphere, a cone, and a column
    public static void main(String[] args) {
        System.out.println("This program calculates round item numbers such as \n" +
                "1 - Area of a circle (pi r^2)\n" +
                "2 - Volume of a sphere (4/3 pi r^3)\n" +
                "3 - Volume of a cone (pi r^2 h/3)\n" +
                "4 - Volume of a column (pi r^2 h)");
        System.out.println("Type the number for which one you want to calculate");
        int i = s.nextInt();

        if (i == 1) {
            cCalc();
        } else if (i == 2) {
            sCalc();
        } else if (i == 3) {
            cCalc2();
        } else if (i == 4) {
            cCalc3();
        } else {
            // FIX: Added else branch to handle invalid menu choices
            System.out.println("Invalid selection. Please enter a number from 1 to 4.");
        }

        s.close(); // FIX: Closed the Scanner
    }

    // Volume of a column
    public static void cCalc3() {
        // FIX: Changed prompt from "cone" to "column" to match menu option 4
        System.out.println("Enter the radius of your column, then height of your column");
        int r = s.nextInt();
        // FIX: Added missing input for 'h' (was used in formula without being declared)
        int h = s.nextInt();
        double result = Math.PI * Math.pow(r, 2) * h;
        System.out.println(result);
    }

    // Volume of a cone
    public static void cCalc2() {
        System.out.println("Enter the radius of your cone, then height of your cone");
        int r = s.nextInt();
        int h = s.nextInt();
        // FIX: Added "/ 3.0" to match the cone volume formula (pi * r^2 * h / 3)
        double result = Math.PI * Math.pow(r, 2) * h / 3.0;
        // FIX: Changed print statement from 'r' to 'result' so the volume is displayed
        System.out.println(result);
    }

    // Area of a circle
    public static void cCalc() {
        System.out.println("Enter the radius of your circle");
        int r = s.nextInt();
        double result = Math.PI * Math.pow(r, 2);
        System.out.println(result);
    }

    // Volume of a sphere
    public static void sCalc() {
        // FIX: Changed prompt from "circle" to "sphere" to match menu option 2
        System.out.println("Enter the radius of your sphere");
        int r = s.nextInt();
        // FIX: Changed (4/3) to (4.0/3.0) to avoid integer division (4/3 evaluated to 1)
        double result = (4.0 / 3.0) * Math.PI * Math.pow(r, 3);
        // FIX: Changed print statement from 'r' to 'result' so the volume is displayed
        System.out.println(result);
    }
}