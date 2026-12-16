public class Main {
	public static final java.util.Scanner _in = new java.util.Scanner(System.in);	public static void main(String[] args) {
	double start = (System.nanoTime() / 1000000000.0);
	ChppNumArray A = ChppNumArray.subArr(ChppNumArray.from1D(2.0, 1.0, -1.0), ChppNumArray.from1D(-3.0, -1.0, 2.0), ChppNumArray.from1D(-2.0, 1.0, 2.0));
	ChppNumArray b = ChppNumArray.from1D(8.0, -11.0, -3.0);
	ChppNumArray x = linalg__solve_Listof_Listof_NUMBER_Listof_NUMBER(A, b);
	double elapsed = (System.nanoTime() / 1000000000.0) - start;
		System.out.println(x);
		System.out.println(poly_NUMBER(4.0));
		System.out.println(relu_NUMBER(-3.0));
		System.out.println(elapsed);
}
public static ChppNumArray linalg__rref_Listof_Listof_NUMBER(ChppNumArray mat) {
		if (mat.shape().getDouble((int)(0.0)) == 0.0) {
	return new ChppNumArray(new double[]{}, new int[]{0});
}

	double rows = mat.shape().getDouble((int)(0.0));
	double columns = mat.shape().getDouble((int)(1.0));
	ChppNumArray A = mat.copy();
	double lead = 0.0;
for (double r = 0.0; r <= rows - 1.0; r = r + 1) {
		if (Math.abs(A.getSlice((int)(r)).getDouble((int)(lead))) < 1.0E-9) {
for (double i = 0.0; i <= rows - 1.0 - r; i = i + 1) {
		if (!(Math.abs(A.getSlice((int)(r + i)).getDouble((int)(lead))) < 1.0E-9)) {
	ChppNumArray swap = A.getSlice((int)(r + i)).copy();
		A.setSlice((int)(r + i), A.getSlice((int)(r)).copy());
		A.setSlice((int)(r), swap);
break;
}

}
}

	double pivot = A.getSlice((int)(r)).getDouble((int)(lead));
		A.setSlice((int)(r), ChppNumArray.divScalar(A.getSlice((int)(r)), pivot));
for (double k = 0.0; k <= rows - 1.0; k = k + 1){
if (k != r) {
	double factor = A.getSlice((int)(k)).getDouble((int)(lead));
		A.setSlice((int)(k), ChppNumArray.subElements(A.getSlice((int)(k)), ChppNumArray.multScalar(factor, A.getSlice((int)(r)))));
}
}		lead = lead + 1.0;
}
	return A;
}
public static ChppNumArray linalg__solve_Listof_Listof_NUMBER_Listof_NUMBER(ChppNumArray A, ChppNumArray b) {
	double n = A.shape().getDouble((int)(0.0));
		if (n == 0.0 || n != A.shape().getDouble((int)(1.0)) || n != b.shape().getDouble((int)(0.0))) {
	return new ChppNumArray(new double[]{}, new int[]{0});
}

	ChppNumArray mat = new ChppNumArray(new double[]{}, new int[]{0});
for (double i = 0.0; i <= n - 1.0; i = i + 1) {
		mat = ChppNumArray.append(mat, ChppNumArray.append(A.getSlice((int)(i)), b.getDouble((int)(i))));
}
		mat = linalg__rref_Listof_Listof_NUMBER(mat);
	ChppNumArray vec = new ChppNumArray(new double[]{}, new int[]{0});
for (double i = 0.0; i <= n - 1.0; i = i + 1) {
		vec = ChppNumArray.append(vec, mat.getSlice((int)(i)).getDouble((int)(n)));
}
	return vec;
}
public static double poly_NUMBER(double x) {
	return Math.pow(x, 2.0) + 3.0 * x - 5.0;
}
public static double relu_NUMBER(double x) {
		if (x > 0.0) {
	return x;
}
 else  {
	return 0.0;
}
}
}
