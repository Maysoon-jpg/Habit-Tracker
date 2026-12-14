//unit testing using JUnit 5

package src; //belongs to a package called src

import static org.junit.jupiter.api.Assertions.*; //gives access to assertTrue, assertFalse, assertEquals etc. (these replace the old check() method)
import org.junit.jupiter.api.Test; //the @Test annotation, tells JUnit which methods are tests

import java.time.LocalDate; //built in java package that allows to work with dates https://www.w3schools.com/java/java_date.asp
import src.model.Completion; //imports the classes being tested from the model package
import src.model.Habit;


public class HabitTrackerTest { //habit tracker test class


    //Test that a valid habit name is accepted.
    @Test
    void testValidName() {
        assertTrue(Habit.isValidName("Reading")); //"Reading" should be a valid name
    }
    //Test if only spaces is rejected
    @Test
    void testSpaceName() {
        assertFalse(Habit.isValidName(" ")); //" " should be invalid name
    }

    //Test if dash in the middle of habit name is rejected
    @Test
    void testDashName() {
        assertFalse(Habit.isValidName("Read - books")); //name with - in the middle like that shouldn't be allowed
    }
    

    //Test that an empty habit name is rejected.
    @Test
    void testEmptyName() {
        assertFalse(Habit.isValidName("")); //an empty name should be rejected
    }

    //Test that a completion can be added.
    @Test
    void testAddCompletion() {
      
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate today = LocalDate.now();

        boolean result = habit.addCompletion(new Completion(today, 10));
        assertTrue(result); //completion is added
        assertEquals(1, habit.getTotalCompletions()); //habit has one completion
    }
    @Test
    //Test logging valid completion date
       void testAddValidCompletionDate() {
      
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate date = LocalDate.of(2026, 11, 05);

        boolean result = habit.addCompletion(new Completion(date, 10));
        assertTrue(result); //completion is added
        assertEquals(1, habit.getTotalCompletions()); //habit has one completion
    }

    @Test
       //Test logging future completion date
       void testAddFutureCompletionDate() {
      
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate date = LocalDate.of(2027, 11, 05);

        boolean result = habit.addCompletion(new Completion(date, 10));
        assertFalse(result); 
        assertEquals(0, habit.getTotalCompletions()); //habit has one completion
    }

    //Test that two completions cannot be added on the same date.
    @Test
    void testDuplicateCompletion() {
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate today = LocalDate.now();
        habit.addCompletion(new Completion(today, 10));

        //try to add a second completion on the same date
        boolean result = habit.addCompletion(new Completion(today, 15));

  
        assertFalse(result); //duplicate completion is rejected
        assertEquals(1, habit.getTotalCompletions()); //habit still has one completion
    }


    //Test that a name ending in " -" is rejected.
    @Test
    void testNameEndingInDash() {
        assertFalse(Habit.isValidName("Run -")); //"Run -" should not be a valid name
    }

    //test average minutes statistics
    @Test
      void testAverageMinuteStatistics() {
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate today = LocalDate.now();
        habit.addCompletion(new Completion(today.minusDays(1), 30)); //using minusDays so that dates are different so that 
        //adding completion dates isnt rejected due to adding on the same day
        habit.addCompletion(new Completion(today.minusDays(2), 60));
        habit.addCompletion(new Completion(today, 0));
    
        assertEquals(45.0, habit.getAverageMinutes()); 
    }
    //test whether gap ends a streak
    @Test
      void testStreakGap() {
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate today = LocalDate.now();
        habit.addCompletion(new Completion(today.minusDays(1), 30)); //these completions are all consequtive within 3 days, hence should have streak of 3 days
        habit.addCompletion(new Completion(today.minusDays(2), 60));
        habit.addCompletion(new Completion(today, 0));

        //breaking streak
        habit.addCompletion(new Completion(today.plusDays(3), 0));
    
        assertEquals(3, habit.getCurrentStreak()); 
    }

    //testing completion rate statistics
    @Test
        void testCompletionRate() {
        Habit habit = new Habit("Reading", "Read every day");
        LocalDate today = LocalDate.now();
        habit.addCompletion(new Completion(today.minusDays(1), 30)); //these completions are all consequtive within 3 days, hence should have streak of 3 days
        habit.addCompletion(new Completion(today.minusDays(2), 60));
        habit.addCompletion(new Completion(today, 0));

     
    
        assertEquals(100.0, habit.getCompletionRate()); 
    }



 
}
