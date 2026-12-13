//unit testing

package src; //belongs to a package called src

import java.time.LocalDate; //built in java package that allows to work with dates
import src.model.Completion; //imports the classes being tested from the model package
import src.model.Habit;

public class HabitTrackerTest { //habit tracker test class, other classes can access this class because it is public

    static int passed = 0; //checks how many tests have passed
    static int failed = 0; //checks how many tests have failed

    // Checks whether a test passes or fails.
    static void check(String description, boolean result) {
        //takes a description of the test and a boolean result indicating whether the test passed or failed
        if (result) {
            passed++; //if result is true, increments the passed counter and prints a message indicating that the test passed
            System.out.println("PASS: " + description); //prints a message indicating that the test passed
        } else {
            failed++; //if result is false, increments the failed counter and prints a message indicating that the test failed
            System.out.println("FAIL: " + description); //prints a message indicating that the test failed
        }
    }

    // Test that a valid habit name is accepted.
    static void testValidName() { //method that tests whether a valid habit name is accepted by the Habit class
        System.out.println("\nTesting valid name"); //prints a message indicating that the test for a valid habit name is starting

        check("Reading is accepted", //checks if the habit name "Reading" is valid
                Habit.isValidName("Reading")); 
    }

    // Test that an empty habit name is rejected.
    static void testEmptyName() {
        System.out.println("\nTesting empty name"); //prints a message indicating that the test for an empty habit name is starting

        check("Empty name is rejected",
                !Habit.isValidName("")); //checks if an empty habit name is rejected by the Habit class
    }

    // Test that a completion can be added.
    static void testAddCompletion() {
        System.out.println("\nTesting add completion"); //prints a message indicating that the test for adding a completion is starting

        Habit habit = new Habit("Reading", "Read every day");   //creates a new Habit object with the name "Reading" and description "Read every day"

        LocalDate today = LocalDate.now(); //gets the current date using the LocalDate class from the java.time package
        boolean result = habit.addCompletion( //adds a new Completion object to the habit with the current date and a duration of 10 minutes, and stores the result in a boolean variable
                new Completion(today, 10) 
        );

        check("Completion is added", result); //checks if the completion was successfully added to the habit
        check("Habit has one completion", //checks if the habit has exactly one completion after adding the new completion
                habit.getTotalCompletions() == 1);
    }

    // Test that two completions cannot be added on the same date.
    static void testDuplicateCompletion() {
        System.out.println("\nTesting duplicate completion"); //prints a message indicating that the test for adding a duplicate completion is starting

        Habit habit = new Habit("Reading", "Read every day"); //creates a new Habit object with the name "Reading" and description "Read every day"
        LocalDate today = LocalDate.now(); //gets the current date using the LocalDate class from the java.time package

        habit.addCompletion(new Completion(today, 10)); //adds a new Completion object to the habit with the current date and a duration of 10 minutes

        boolean result = habit.addCompletion(
                new Completion(today, 15) //attempts to add another Completion object to the habit with the same date but a different duration, and stores the result in a boolean variable
        );

        check("Duplicate completion is rejected", !result); //checks if the duplicate completion was rejected by the Habit class
        check("Habit still has one completion", //checks if the habit still has exactly one completion after attempting to add the duplicate completion
                habit.getTotalCompletions() == 1); 
    }


   static void testNameEndingInDash() {
    System.out.println("\nTesting name ending in ' -'");
    check("Name ending in ' -' is rejected", !Habit.isValidName("Run -")); //checking if run - is not a valid name as it shouldnt be
  }

    // Runs all the tests.
    public static void main(String[] args) {
        //main method that runs all the tests in the HabitTrackerTest class
        testValidName(); 
        testEmptyName();
        testAddCompletion();
        testDuplicateCompletion();
        testNameEndingInDash();

        //prints the final test results, including the number of tests that passed and failed

        System.out.println("\nTest results:");
        System.out.println(passed + " passed"); 
        System.out.println(failed + " failed");
    }
}
