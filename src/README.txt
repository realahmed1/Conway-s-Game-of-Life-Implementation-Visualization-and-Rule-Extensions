Grid.java - README

What to run:
1) Compile:
   javac Grid.java

2) Run with two command-line arguments (required):
   java Grid <rows> <cols>

   Example:
   java Grid 3 5

What the program does:
- Creates a rectangular 2-D array with the given number of rows and columns, fills it with random integers, and prints it.
- Demonstrates what printing an array object directly looks like and prints a single element.
- Creates a ragged (non-rectangular) 2-D array (rows of length 1,2,3), shows the NullPointerException when accessing a row before allocation, then fills and prints it.
- Creates three small 2x2 arrays (arr1, arr2, arr3), shows that "==" compares references, and uses gridEquals(arr1,arr3) and gridEquals(arr1,grid) to demonstrate content comparison.
- Transposes the rectangular grid and prints the transposed result (transpose assumes the rectangular grid is actually rectangular).

Usage/Errors:
- If you run the program with fewer than 2 arguments, it prints a short usage statement and exits.
- Both arguments must be positive integers.

Notes:
- Random numbers are in the range [0,100). If you want repeatable output (for testing), edit Grid.java and seed the Random with a fixed value: new Random(12345).
- README placed in the project folder p2/ as requested for the lab checkpoint.
