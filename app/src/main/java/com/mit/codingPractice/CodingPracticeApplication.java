package com.mit.codingPractice;

import android.app.Application;
import android.util.Log;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.mit.codingPractice.model.Problem;
import java.util.Arrays;

public class CodingPracticeApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseApp.initializeApp(this);
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        
        // Check if data already exists
        db.collection("problems").limit(1).get()
            .addOnSuccessListener(querySnapshot -> {
                if (!querySnapshot.isEmpty()) {
                    Log.d("CodingPracticeApp", "Problems already exist, skipping initialization");
                    return;
                }
                
                // Initialize problems only if collection is empty
                initializeProblems(db);
            })
            .addOnFailureListener(e -> {
                Log.e("CodingPracticeApp", "Failed to check existing problems", e);
            });
    }
    
    private void initializeProblems(FirebaseFirestore db) {
        
        Problem p1 = new Problem("1", "Two Sum", 
                        "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.\n\nYou may assume that each input would have exactly one solution, and you may not use the same element twice.\n\nYou can return the answer in any order.\n\nExample:\nInput: nums = [2,7,11,15], target = 9\nOutput: [0,1]\nExplanation: nums[0] + nums[1] = 2 + 7 = 9", 
                        "Easy");
                    p1.setTags(Arrays.asList("Array", "Hash Table"));
                    p1.setSampleInput("nums = [2,7,11,15], target = 9");
                    p1.setSampleOutput("[0,1]");
                    p1.setTestCases(Arrays.asList(
                        new Problem.TestCase("2 7 11 15\n9", "0 1"),
                        new Problem.TestCase("3 2 4\n6", "1 2"),
                        new Problem.TestCase("3 3\n6", "0 1")
                    ));
                    
                    Problem p2 = new Problem("2", "Reverse String", 
                        "Write a function that reverses a string. The input string is given as an array of characters.\n\nYou must do this by modifying the input array in-place with O(1) extra memory.\n\nExample:\nInput: \"hello\"\nOutput: \"olleh\"", 
                        "Easy");
                    p2.setTags(Arrays.asList("String", "Two Pointers"));
                    p2.setSampleInput("\"hello\"");
                    p2.setSampleOutput("\"olleh\"");
                    p2.setTestCases(Arrays.asList(
                        new Problem.TestCase("hello", "olleh"),
                        new Problem.TestCase("world", "dlrow"),
                        new Problem.TestCase("a", "a")
                    ));
                    
                    Problem p3 = new Problem("3", "Valid Parentheses", 
                        "Given a string containing just the characters '(', ')', '{', '}', '[' and ']', determine if the input string is valid.\n\nAn input string is valid if:\n1. Open brackets must be closed by the same type of brackets.\n2. Open brackets must be closed in the correct order.\n3. Every close bracket has a corresponding open bracket of the same type.\n\nExample:\nInput: \"()\"\nOutput: true", 
                        "Medium");
                    p3.setTags(Arrays.asList("String", "Stack"));
                    p3.setSampleInput("\"()\"");
                    p3.setSampleOutput("true");
                    p3.setTestCases(Arrays.asList(
                        new Problem.TestCase("()", "true"),
                        new Problem.TestCase("()[]{}", "true"),
                        new Problem.TestCase("(]", "false")
                    ));
                    
                    Problem p4 = new Problem("4", "Fibonacci Number", 
                        "The Fibonacci numbers form a sequence, such that each number is the sum of the two preceding ones, starting from 0 and 1.\n\nGiven n, calculate F(n).\n\nF(0) = 0, F(1) = 1\nF(n) = F(n - 1) + F(n - 2), for n > 1\n\nExample:\nInput: n = 5\nOutput: 5\nExplanation: F(5) = F(4) + F(3) = 3 + 2 = 5", 
                        "Medium");
                    p4.setTags(Arrays.asList("Math", "Recursion"));
                    p4.setSampleInput("5");
                    p4.setSampleOutput("5");
                    p4.setTestCases(Arrays.asList(
                        new Problem.TestCase("5", "5"),
                        new Problem.TestCase("10", "55"),
                        new Problem.TestCase("0", "0")
                    ));
                    
                    Problem p5 = new Problem("5", "Palindrome Number", 
                        "Given an integer x, return true if x is a palindrome, and false otherwise.\n\nAn integer is a palindrome when it reads the same forward and backward.\n\nFor example, 121 is a palindrome while 123 is not.\n\nExample:\nInput: 121\nOutput: true", 
                        "Hard");
                    p5.setTags(Arrays.asList("Math"));
                    p5.setSampleInput("121");
                    p5.setSampleOutput("true");
                    p5.setTestCases(Arrays.asList(
                        new Problem.TestCase("121", "true"),
                        new Problem.TestCase("-121", "false"),
                        new Problem.TestCase("10", "false")
                    ));
                    
                    Problem p6 = new Problem("6", "Maximum Subarray", 
                        "Given an integer array nums, find the contiguous subarray which has the largest sum and return its sum.\n\nA subarray is a contiguous part of an array.\n\nExample:\nInput: [-2,1,-3,4,-1,2,1,-5,4]\nOutput: 6\nExplanation: The subarray [4,-1,2,1] has the largest sum = 6", 
                        "Medium");
                    p6.setTags(Arrays.asList("Array", "Dynamic Programming"));
                    p6.setSampleInput("-2 1 -3 4 -1 2 1 -5 4");
                    p6.setSampleOutput("6");
                    p6.setTestCases(Arrays.asList(
                        new Problem.TestCase("-2 1 -3 4 -1 2 1 -5 4", "6"),
                        new Problem.TestCase("1", "1"),
                        new Problem.TestCase("5 4 -1 7 8", "23")
                    ));
                    
                    Problem p7 = new Problem("7", "Merge Two Sorted Lists", 
                        "You are given the heads of two sorted linked lists list1 and list2.\n\nMerge the two lists into one sorted list. The list should be made by splicing together the nodes of the first two lists.\n\nReturn the head of the merged linked list.\n\nExample:\nInput: list1 = [1,2,4], list2 = [1,3,4]\nOutput: [1,1,2,3,4,4]", 
                        "Easy");
                    p7.setTags(Arrays.asList("Linked List", "Recursion"));
                    p7.setSampleInput("1 2 4\n1 3 4");
                    p7.setSampleOutput("1 1 2 3 4 4");
                    p7.setTestCases(Arrays.asList(
                        new Problem.TestCase("1 2 4\n1 3 4", "1 1 2 3 4 4"),
                        new Problem.TestCase("\n", ""),
                        new Problem.TestCase("\n0", "0")
                    ));
                    
                    Problem p8 = new Problem("8", "Binary Search", 
                        "Given an array of integers nums which is sorted in ascending order, and an integer target, write a function to search target in nums.\n\nIf target exists, then return its index. Otherwise, return -1.\n\nYou must write an algorithm with O(log n) runtime complexity.\n\nExample:\nInput: nums = [-1,0,3,5,9,12], target = 9\nOutput: 4\nExplanation: 9 exists in nums and its index is 4", 
                        "Easy");
                    p8.setTags(Arrays.asList("Array", "Binary Search"));
                    p8.setSampleInput("-1 0 3 5 9 12\n9");
                    p8.setSampleOutput("4");
                    p8.setTestCases(Arrays.asList(
                        new Problem.TestCase("-1 0 3 5 9 12\n9", "4"),
                        new Problem.TestCase("-1 0 3 5 9 12\n2", "-1"),
                        new Problem.TestCase("5\n5", "0")
                    ));
                    
                    Problem p9 = new Problem("9", "Longest Common Prefix", 
                        "Write a function to find the longest common prefix string amongst an array of strings.\n\nIf there is no common prefix, return an empty string \"\".\n\nExample:\nInput: strs = [\"flower\",\"flow\",\"flight\"]\nOutput: \"fl\"\nExplanation: The longest common prefix is \"fl\".", 
                        "Easy");
                    p9.setTags(Arrays.asList("String"));
                    p9.setSampleInput("flower flow flight");
                    p9.setSampleOutput("fl");
                    p9.setTestCases(Arrays.asList(
                        new Problem.TestCase("flower flow flight", "fl"),
                        new Problem.TestCase("dog racecar car", ""),
                        new Problem.TestCase("a", "a")
                    ));
                    
                    Problem p10 = new Problem("10", "Climbing Stairs", 
                        "You are climbing a staircase. It takes n steps to reach the top.\n\nEach time you can either climb 1 or 2 steps. In how many distinct ways can you climb to the top?\n\nExample:\nInput: n = 3\nOutput: 3\nExplanation: There are three ways to climb to the top:\n1. 1 step + 1 step + 1 step\n2. 1 step + 2 steps\n3. 2 steps + 1 step", 
                        "Easy");
                    p10.setTags(Arrays.asList("Dynamic Programming", "Math"));
                    p10.setSampleInput("3");
                    p10.setSampleOutput("3");
                    p10.setTestCases(Arrays.asList(
                        new Problem.TestCase("3", "3"),
                        new Problem.TestCase("2", "2"),
                        new Problem.TestCase("5", "8")
                    ));
                    
                    Problem p11 = new Problem("11", "Best Time to Buy and Sell Stock", 
                        "You are given an array prices where prices[i] is the price of a given stock on the ith day.\n\nYou want to maximize your profit by choosing a single day to buy one stock and choosing a different day in the future to sell that stock.\n\nReturn the maximum profit you can achieve from this transaction. If you cannot achieve any profit, return 0.\n\nExample:\nInput: prices = [7,1,5,3,6,4]\nOutput: 5\nExplanation: Buy on day 2 (price = 1) and sell on day 5 (price = 6), profit = 6-1 = 5", 
                        "Easy");
                    p11.setTags(Arrays.asList("Array", "Dynamic Programming"));
                    p11.setSampleInput("7 1 5 3 6 4");
                    p11.setSampleOutput("5");
                    p11.setTestCases(Arrays.asList(
                        new Problem.TestCase("7 1 5 3 6 4", "5"),
                        new Problem.TestCase("7 6 4 3 1", "0"),
                        new Problem.TestCase("1 2", "1")
                    ));
                    
                    Problem p12 = new Problem("12", "Contains Duplicate", 
                        "Given an integer array nums, return true if any value appears at least twice in the array, and return false if every element is distinct.\n\nExample:\nInput: nums = [1,2,3,1]\nOutput: true\nExplanation: The element 1 occurs at the indices 0 and 3.", 
                        "Easy");
                    p12.setTags(Arrays.asList("Array", "Hash Table"));
                    p12.setSampleInput("1 2 3 1");
                    p12.setSampleOutput("true");
                    p12.setTestCases(Arrays.asList(
                        new Problem.TestCase("1 2 3 1", "true"),
                        new Problem.TestCase("1 2 3 4", "false"),
                        new Problem.TestCase("1 1 1 3 3 4 3 2 4 2", "true")
                    ));
                    
                    Problem p13 = new Problem("13", "Product of Array Except Self", 
                        "Given an integer array nums, return an array answer such that answer[i] is equal to the product of all the elements of nums except nums[i].\n\nThe product of any prefix or suffix of nums is guaranteed to fit in a 32-bit integer.\n\nYou must write an algorithm that runs in O(n) time and without using the division operation.\n\nExample:\nInput: nums = [1,2,3,4]\nOutput: [24,12,8,6]", 
                        "Medium");
                    p13.setTags(Arrays.asList("Array"));
                    p13.setSampleInput("1 2 3 4");
                    p13.setSampleOutput("24 12 8 6");
                    p13.setTestCases(Arrays.asList(
                        new Problem.TestCase("1 2 3 4", "24 12 8 6"),
                        new Problem.TestCase("-1 1 0 -3 3", "0 0 9 0 0"),
                        new Problem.TestCase("2 3", "3 2")
                    ));
                    
                    Problem p14 = new Problem("14", "3Sum", 
                        "Given an integer array nums, return all the triplets [nums[i], nums[j], nums[k]] such that i != j, i != k, and j != k, and nums[i] + nums[j] + nums[k] == 0.\n\nNotice that the solution set must not contain duplicate triplets.\n\nExample:\nInput: nums = [-1,0,1,2,-1,-4]\nOutput: [[-1,-1,2],[-1,0,1]]\nExplanation: The distinct triplets are [-1,0,1] and [-1,-1,2].", 
                        "Medium");
                    p14.setTags(Arrays.asList("Array", "Two Pointers"));
                    p14.setSampleInput("-1 0 1 2 -1 -4");
                    p14.setSampleOutput("-1 -1 2\n-1 0 1");
                    p14.setTestCases(Arrays.asList(
                        new Problem.TestCase("-1 0 1 2 -1 -4", "-1 -1 2\n-1 0 1"),
                        new Problem.TestCase("0 1 1", ""),
                        new Problem.TestCase("0 0 0", "0 0 0")
                    ));
                    
                    Problem p15 = new Problem("15", "Longest Palindromic Substring", 
                        "Given a string s, return the longest palindromic substring in s.\n\nA string is palindromic if it reads the same forward and backward.\n\nExample:\nInput: s = \"babad\"\nOutput: \"bab\"\nExplanation: \"aba\" is also a valid answer.", 
                        "Hard");
                    p15.setTags(Arrays.asList("String", "Dynamic Programming"));
                    p15.setSampleInput("babad");
                    p15.setSampleOutput("bab");
                    p15.setTestCases(Arrays.asList(
                        new Problem.TestCase("babad", "bab"),
                        new Problem.TestCase("cbbd", "bb"),
                        new Problem.TestCase("a", "a")
                    ));
                    
        db.collection("problems").document("1").set(p1)
            .addOnSuccessListener(aVoid -> Log.d("CodingPracticeApp", "Problem 1 created"))
            .addOnFailureListener(e -> Log.e("CodingPracticeApp", "Failed to create problem 1", e));
        db.collection("problems").document("2").set(p2);
        db.collection("problems").document("3").set(p3);
        db.collection("problems").document("4").set(p4);
        db.collection("problems").document("5").set(p5);
        db.collection("problems").document("6").set(p6);
        db.collection("problems").document("7").set(p7);
        db.collection("problems").document("8").set(p8);
        db.collection("problems").document("9").set(p9);
        db.collection("problems").document("10").set(p10);
        db.collection("problems").document("11").set(p11);
        db.collection("problems").document("12").set(p12);
        db.collection("problems").document("13").set(p13);
        db.collection("problems").document("14").set(p14);
        db.collection("problems").document("15").set(p15)
            .addOnSuccessListener(aVoid -> Log.d("CodingPracticeApp", "All 15 problems initialized"))
            .addOnFailureListener(e -> Log.e("CodingPracticeApp", "Failed to initialize problems", e));
    }
}