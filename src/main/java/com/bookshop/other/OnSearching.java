package com.bookshop.other;

public class OnSearching {

    private int binarySearch(int[] numArray, int number_to_search_for, int high) {
        int low = 0;
        //int high = numArray.length - 1;

        while (low <= high) {
            int middleIndex = (low + high) / 2;
            int middleIndexNumber = numArray[middleIndex];

            if (number_to_search_for == middleIndexNumber) {
                return middleIndex;
            }
            if (number_to_search_for < middleIndexNumber) {
                high = middleIndex - 1;
            }
            if (number_to_search_for > middleIndexNumber) {
                low = middleIndex + 1;
            }
        }

        return -1;
    }

    public static void main(String[] args) {
        int target = 4; // Element to search for
        int[] num = {1, 2, 3, 4, 5, 6, 7, 8, 9};
        int low = 0;
        int high = num.length - 1;
        OnSearching onSearching = new OnSearching();
        int result = onSearching.binarySearch(num, target, high);
        System.out.println("Result: " + result);
    }
}
