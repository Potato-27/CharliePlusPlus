public class Main {
	public static final java.util.Scanner _in = new java.util.Scanner(System.in);	public static void main(String[] args) {
		System.out.println("Enter coefficient a:");
	double a = Double.parseDouble(_in.nextLine());
		System.out.println("Enter coefficient b:");
	double b = Double.parseDouble(_in.nextLine());
		System.out.println("Enter coefficient c:");
	double c = Double.parseDouble(_in.nextLine());
		if (a == 0.0) {
		if (b == 0.0) {
		if (c == 0.0) {
		System.out.println("Infinite solutions");
}
 else  {
		System.out.println("No solution");
}
}
 else  {
	double linearRoot = -c / b;
		System.out.println("Linear equation solution:");
		System.out.println(linearRoot);
}
}
 else  {
	double disc = Math.pow(b, 2.0) - 4.0 * a * c;
		if (disc > 0.0) {
	double r1 = (-b + Math.sqrt(disc)) / (2.0 * a);
	double r2 = (-b - Math.sqrt(disc)) / (2.0 * a);
		System.out.println("Two real solutions:");
		System.out.println(r1);
		System.out.println(r2);
}
 else if (disc == 0.0) {
	double r = -b / (2.0 * a);
		System.out.println("One repeated real solution:");
		System.out.println(r);
}
 else  {
	double realPart = -b / (2.0 * a);
	double imagPart = Math.abs(Math.sqrt(Math.abs(disc)) / (2.0 * a));
		System.out.println("Complex solutions:");
		System.out.println(realPart + " + " + imagPart + "i");
		System.out.println(realPart + " - " + imagPart + "i");
}
}
}
}
