import java.util.Arrays;

public class ChppNumArray {
    public double[] data;
    public int[] shape;
    public int[] strides; // how many elements to jump per increase in index, like if list is [[2, 3], [4, 5]] the raw value is [2, 3, 4, 5]. but for each increase in index you need to jump 2 elements.
    public int offset;

    public ChppNumArray(double[] data, int[] shape, int[] strides, int offset){
        this.data = data;
        this.shape = shape;
        this.strides = strides;
        this.offset = offset;
    }

    public ChppNumArray(double[] data, int[] shape){
        this.data = data;
        this.shape = shape;
        this.strides = new int[shape.length];
        offset = 0;

        for (int i = this.shape.length-1; i >= 0; i--){
            if (i == this.shape.length-1){
                strides[i] = 1;
            } else {
                strides[i] = this.shape[i+1] * strides[i+1];
            }
        }
    }

    // list creation methods

    public static ChppNumArray from1D(double...values){
        double[] newData = values;
        int[] newShape = {values.length};
        return new ChppNumArray(newData, newShape);
    }

    public static ChppNumArray subArr(ChppNumArray...slices){
        int[] standardShape = slices[0].shape;

        // checking if empty list and returning null if there is, or if non-matching tensor sizes
        for (ChppNumArray slice : slices){
            if (slice.data == null){
                return null;
            }
            if (!Arrays.equals(slice.shape, standardShape)){
                return null;
            }
        }

        int sliceSize = 1;
        for (int i : standardShape){
            sliceSize *= i;
        }

        // getting the new combined raw data
        double[] newArr = new  double[slices.length * sliceSize];
        int index = 0;
        for (ChppNumArray slice : slices){
            for (int i = slice.offset; i < slice.offset + sliceSize; i++){
                newArr[index++] = slice.data[i];
            }
        }

        // getting the new shape
        int[] newShape = new int[1 + standardShape.length];
        newShape[0] = slices.length;
        for (int i = 0; i < standardShape.length; i++){
            newShape[i+1] = standardShape[i];
        }

        return new ChppNumArray(newArr, newShape);
    }

    // indexing methods

    public double getDouble(int index){
        if (index > shape[0]-1 && index >= 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index + shape[0] < 0 && index < 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index >= 0){
            return data[index + offset];
        } else {
            return data[offset + (index + shape[0])];
        }
        
    }

    public double setDouble(int index, double value){
        if (index > shape[0]-1 && index >= 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index + shape[0] < 0 && index < 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index >= 0){
            data[index + offset] = value;
        } else {
            data[offset + (index + shape[0])] = value;
        }
        return value;
    }

    public ChppNumArray getSlice(int index){
        if (index > shape[0]-1 && index >= 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index + shape[0] < 0 && index < 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index < 0){
            index = index + shape[0];
        }

        int[] newShape = new int[shape.length-1];
        for (int i = 0; i < shape.length-1; i++){
            newShape[i] = shape[i+1];
        }
        int[] newStrides = new int[shape.length-1];
        for (int i = 0; i < strides.length-1; i++){
            newStrides[i] = strides[i+1];
        }
        return new ChppNumArray(data, newShape, newStrides, offset + index * strides[0]);
    }

    public ChppNumArray setSlice(int index, ChppNumArray slice){
        if (index > shape[0]-1 && index >= 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index + shape[0] < 0 && index < 0){
            System.err.println("Index '" + index + "' out of bounds for array length '" + shape[0] + "'");
            System.exit(1);
        }
        if (index < 0){
            index = index + shape[0];
        }

        // ensuring proper shape
        int[] intendedShape = new int[shape.length-1];
        for (int i = 0; i < shape.length-1; i++){
            intendedShape[i] = shape[i+1];
        }
        if (!Arrays.equals(intendedShape, slice.shape)){
            System.err.println("Mismatched array shapes '" + Arrays.toString(intendedShape) + "' and '" + Arrays.toString(slice.shape) + "'");
            System.exit(1);
        }

        int numElements = slice.shape[0] * slice.strides[0];
        int tempOffset = offset + index * strides[0];
        for (int i = 0; i < numElements; i++){
            data[i+tempOffset] = slice.data[slice.offset + i];
        }

        return slice;
    }

    // math methods

    public static ChppNumArray addScalar(double scalar, ChppNumArray arr){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = arr.data[i + arr.offset] + scalar;
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray addScalar(ChppNumArray arr, double scalar){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = arr.data[i + arr.offset] + scalar;
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray subScalar(double scalar, ChppNumArray arr){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = scalar - arr.data[i + arr.offset];
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray subScalar(ChppNumArray arr, double scalar){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = arr.data[i + arr.offset] - scalar;
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray multScalar(double scalar, ChppNumArray arr){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = scalar * arr.data[i + arr.offset];
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray multScalar(ChppNumArray arr, double scalar){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = arr.data[i + arr.offset] * scalar;
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray divScalar(double scalar, ChppNumArray arr){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = scalar / arr.data[i + arr.offset];
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray divScalar(ChppNumArray arr, double scalar){
        int arrSize = 1;
        for (int i : arr.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];
        
        for (int i = 0; i < arrSize; i++){
            newData[i] = arr.data[i + arr.offset] / scalar;
        }

        return new ChppNumArray(newData, arr.shape.clone());
    }

    public static ChppNumArray addElements(ChppNumArray arr1, ChppNumArray arr2){
        if (!Arrays.equals(arr1.shape, arr2.shape)){
            System.err.println("Mismatched matrix shapes for element-wise operation");
            System.exit(1);
        }

        int arrSize = 1;
        for (int i : arr1.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];

        for (int i = 0; i < arrSize; i++){
            newData[i] = arr1.data[i + arr1.offset] + arr2.data[i + arr2.offset];
        }

        return new ChppNumArray(newData, arr1.shape.clone());
    }

    public static ChppNumArray subElements(ChppNumArray arr1, ChppNumArray arr2){
        if (!Arrays.equals(arr1.shape, arr2.shape)){
            System.err.println("Mismatched matrix shapes for element-wise operation");
            System.exit(1);
        }

        int arrSize = 1;
        for (int i : arr1.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];

        for (int i = 0; i < arrSize; i++){
            newData[i] = arr1.data[i + arr1.offset] - arr2.data[i + arr2.offset];
        }

        return new ChppNumArray(newData, arr1.shape.clone());
    }

    public static ChppNumArray multElements(ChppNumArray arr1, ChppNumArray arr2){
        if (!Arrays.equals(arr1.shape, arr2.shape)){
            System.err.println("Mismatched matrix shapes for element-wise operation");
            System.exit(1);
        }

        int arrSize = 1;
        for (int i : arr1.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];

        for (int i = 0; i < arrSize; i++){
            newData[i] = arr1.data[i + arr1.offset] * arr2.data[i + arr2.offset];
        }

        return new ChppNumArray(newData, arr1.shape.clone());
    }

    public static ChppNumArray divElements(ChppNumArray arr1, ChppNumArray arr2){
        if (!Arrays.equals(arr1.shape, arr2.shape)){
            System.err.println("Mismatched matrix shapes for element-wise operation");
            System.exit(1);
        }

        int arrSize = 1;
        for (int i : arr1.shape){
            arrSize *= i;
        }

        double[] newData = new double[arrSize];

        for (int i = 0; i < arrSize; i++){
            newData[i] = arr1.data[i + arr1.offset] / arr2.data[i + arr2.offset];
        }

        return new ChppNumArray(newData, arr1.shape.clone());
    }

    public static double dot(ChppNumArray arr1, ChppNumArray arr2){
        if (!Arrays.equals(arr1.shape, arr2.shape)){
            System.err.println("Mismatched matrix shapes for dot-product multiplication");
            System.exit(1);
        }

        double product = 0;

        for (int i = 0; i < arr1.shape[0]; i++){
            product += arr1.data[i+arr1.offset] * arr2.data[i+arr2.offset];
        }

        return product;
    }

    public static ChppNumArray matmul(ChppNumArray arr1, ChppNumArray arr2){
        if (arr1.shape.length != arr2.shape.length){
            System.err.println("Mismatched matrix shapes for dot-product multiplication");
            System.exit(1);
        }

        

        if (arr1.shape.length > 2){
            if (arr1.shape[0] != arr2.shape[0]){
                System.err.println("Mismatched matrix shapes for dot-product multiplication");
                System.exit(1);
            }
            ChppNumArray[] slices = new ChppNumArray[arr1.shape[0]];
            for (int i = 0; i < arr1.shape[0]; i++){
                slices[i] = matmul(arr1.getSlice(i), arr2.getSlice(i));
            }
            return subArr(slices);
        } else {
            if (arr1.shape.length != 2 || arr2.shape.length != 2){
                System.err.println("Invalid matrix shapes for dot-product multiplication");
                System.exit(1);
            }
            if (arr1.shape[1] != arr2.shape[0]){
                System.err.println("Invalid matrix shapes for dot-product multiplication");
                System.exit(1);
            }



            int M = arr1.shape[0];
            int K = arr1.shape[1];
            int N = arr2.shape[1];

            double[] newData = new double[arr1.shape[0] * arr2.shape[1]];
            int[] newShape = new int[]{M, N};

            int index = 0;

            for (int i = 0; i < M; i++){
                
                for (int j = 0; j < N; j++){
                    double sum = 0;
                    
                    for (int k = 0; k < K; k++){
                        sum += arr1.data[arr1.offset + i * K + k] * arr2.data[arr2.offset + k * N + j];
                        
                    }

                    newData[index++] = sum;
                }
                
            }

            return new ChppNumArray(newData, newShape);
        }
    }

    // utility methods
    public ChppNumArray copy(){
        int totalSize = 1;
        for (int i = 0; i < shape.length; i++){
            totalSize *= shape[i];
        }
        return new ChppNumArray(Arrays.copyOfRange(data, offset, offset + totalSize), shape.clone(), strides.clone(), 0);
    }

    public static ChppNumArray append(ChppNumArray arr1, ChppNumArray arr2){
        if (arr1.shape.length - 1 != arr2.shape.length){
            
            if (arr1.shape[0] == 0){
                return subArr(arr2);
            }
            
            System.err.println("Mismatched array shapes for for array append");
            System.exit(1);
        }
        for (int i = 0; i < arr2.shape.length; i++){
            if (arr1.shape[i+1] != arr2.shape[i]){
                System.err.println("Mismatched array shapes for for array append");
                System.exit(1);
            }
        }
        int arr1Size = 1;
        for (int i : arr1.shape){
            arr1Size *= i;
        }

        int arr2Size = 1;
        for (int i : arr2.shape){
            arr2Size *= i;
        }

        double[] newData = new double[arr1Size + arr2Size];

        for (int i = 0; i < arr1Size; i++){
            newData[i] = arr1.data[i + arr1.offset];
        }

        for (int i = 0; i < arr2Size; i++){
            newData[i+arr1Size] = arr2.data[i + arr2.offset];
        }

        int[] newShape = arr1.shape.clone();
        newShape[0] += 1;

        return new ChppNumArray(newData, newShape);
    }

    public static ChppNumArray append(ChppNumArray arr1, double val){
        if (arr1.shape.length != 1){
            System.err.println("Needed 1D matrix for double append");
            System.exit(1);
        }

        double[] newData = new double[arr1.shape[0] + 1];

        for (int i = 0; i < arr1.shape[0]; i++){
            newData[i] = arr1.data[arr1.offset + i];
        }
        newData[newData.length-1] = val;

        int[] newShape = new int[1];
        newShape[0] = arr1.shape[0]+1;

        return new ChppNumArray(newData, newShape);
    }

    public static ChppNumArray concat(ChppNumArray arr1, ChppNumArray arr2){
        if (arr1.shape.length != arr2.shape.length){
            System.err.println("Mismatched array shapes for concatenation");
            System.exit(1);
        }
        for (int i = 1; i < arr1.shape.length; i++){
            if (arr1.shape[i] != arr2.shape[i]){
                System.err.println("Mismatched array shapes for concatenation");
                System.exit(1);
            }
        }

        int[] newShape = arr1.shape.clone();
        newShape[0] += arr2.shape[0];

        int arr1Size = 1;
        for (int i : arr1.shape){
            arr1Size *= i;
        }

        int arr2Size = 1;
        for (int i : arr2.shape){
            arr2Size *= i;
        }

        double[] newData = new double[arr2Size + arr1Size];
        for (int i = 0; i < arr1Size; i++){
            newData[i] = arr1.data[arr1.offset + i];
        }
        for (int i = 0; i < arr2Size; i++){
            newData[i+arr1Size] = arr2.data[arr2.offset + i];
        }

        return new ChppNumArray(newData, newShape);
    }

    public ChppNumArray shape(){
        double[] newData = new double[shape.length];
        for (int i = 0; i < shape.length; i++){
            newData[i] = shape[i];
        }
        return new ChppNumArray(newData, new int[]{shape.length});
    }

    public double dim(){
        return shape.length;
    }





    @Override
    public String toString(){
        String newString = "[";
        if (shape.length == 0){
            return "[]";
        }
        if (shape.length == 1){
            for (int i = 0; i < shape[0]; i++){
                if (i == shape[0] - 1){
                    newString += getDouble(i);
                } else {
                    newString += getDouble(i) + ", ";
                }
            }
        } else {
            for (int i = 0; i < shape[0]; i++){
                if (i == shape[0] - 1){
                    newString += getSlice(i).toString();
                } else {
                    newString += getSlice(i).toString() + ", ";
                }
            }
        }
        newString += "]";
        return newString;
    }



    


}