package src;
//importing libraries

import java.time.LocalDate;//represents a date without time, used to check that a completion date is a real date
import java.time.format.DateTimeParseException;  //used to catch errors when parsing a date from user input
import java.util.ArrayList;//used to store the habits and completion dates in a list, allows for dynamic resizing and easier to add and remove items from the list
import java.util.Scanner; //recieves user input from the console, used to read user input for adding habits, logging completion dates, and selecting options from the menu

import src.model.Completion;
import src.model.Habit; 
//package structure:
//src - main, habitmanager and the tests (the main program)
//src.model - habit, completion and invalidhabitnameexception (the data)
//src.storage - filemanager (saving and loading the files)
//split up like this so each package has its own job, and its easier to find things
/*

 PLAN
 Add habits
 Delete all habits
 Remove habits
 View habits
 Log completion dates
 View completion dates
 View habit statistics

 */
public class Main {

    //One shared scanner for the whole program. Creating a new Scanner(System.in) in every method
    //'private' so no other class can use or replace Main's scanner/manager (encapsulation),
    //and final so they can't accidentally be swapped for a new object while the program runs.
    private static final Scanner scanner = new Scanner(System.in);

    private static final HabitManager manager = new HabitManager();

    //main just holds a habitmanager and asks it to do things, main only deals with the menu and user input, and leaves the storing/saving to habitmanager so each class sticks to its own job
    //method to read an integer from the user input, with error handling for invalid input
    //This will run whenever the user is prompted to enter a number, such as when selecting an option from the menu or entering the number of habits to add
    static int readInt() {
        while (true) { //while(true) because theres no way of knowing how many attempts the user will need to type a proper number, it only stops once return is reached
            String input = scanner.nextLine().trim(); //cuts off any whitespace from the beginning and end of the input string, to avoid errors when parsing the input as an integer
            try {
                return Integer.parseInt(input);  //turns the input string into an integer, if the input is not a valid integer, it will throw a NumberFormatException
                //return so that the method will return the integer value to the caller, and the program can continue executing with the valid input
            } catch (NumberFormatException e) { //catches the exception and prompts the user to enter a valid integer
                System.out.println("Please enter a whole number:");
            }
        }
    }

    public static void main(String[] args) {
        manager.load(); //method from the habitmanager class that loads the habits from the file and adds them to the habits list, ensuring that the HabitManager always has the most up-to-date data

        while (true) { //while(true) so the menu keeps coming back after each option, the only way out is picking exit (option 9) which calls System.exit()
            displayMenu(); //runs the displayMenu method, which displays the main menu and prompts the user to select an option
        }
    }

    static void displayMenu() { //method that displays the main menu and prompts the user to select an option

        System.out.println("Pick an option (type the number): \n(1) Add habits \n(2) View habits \n(3) Remove a habit \n(4) Delete all habits \n(5) Edit a habit \n(6) Log completion dates \n(7) View completion dates\n(8) View habit statistics\n(9) Exit");
        //prompts the user to select an option from the menu
        int option = readInt();
        //readInt() method is called to read the user's input and return it as an integer
        //used a switch instead of a long if/else if chain, since every option is just checking the same variable against a different number
        //this makes it easier to read and to add new options later, as each one is just another case
        switch (option) {
            case 1:
                System.out.println("You selected option 1: Add habits");
                addHabits();
                break; //break stops it carrying on into the next case (fall through), without it picking 1 would also run option 2 and so on
            case 2:
                System.out.println("You selected option 2: View habits");
                viewHabits();
                break;
            case 3:
                System.out.println("You selected option 3: Remove a habit");
                removeHabit();
                break;
            case 4:
                System.out.println("You selected option 4: Delete all habits");
                removeAllHabits();
                break;
            case 5:
                System.out.println("You selected option 5: Edit a habit");
                editHabit();
                break;
            case 6:
                System.out.println("You selected option 6: Log completion dates");
                logCompletionDates();
                break;
            case 7:
                System.out.println("You selected option 7: View completion dates");
                viewCompletionDates();
                break;
            case 8:
                System.out.println("You selected option 8: View habit statistics");
                viewHabitStatistics();
                break;
            case 9:
                System.out.println("Exiting...");
                System.exit(0);
                break;
            default: //default works like the final else, it catches any number that isnt one of the options above
                System.out.println("Invalid option. Please try again.");
                break;
        }
        //for each number option, prints out a message in output saying they selected that option, and then calls the corresponding method to perform the action associated with that option. If the user selects an invalid option, it prints an error message and prompts them to try again.
    }

    static int chooseHabit() {  //method that displays a list of habits and prompts the user to select one, returns the index of the selected habit in the habits list, or -1 if the user selects an invalid option
        ArrayList<Habit> habits = manager.getHabits(); //uses the getHabits() method from the HabitManager class to retrieve the list of habits and store it in a local variable
        for (int i = 0; i < habits.size(); i++) { //Loops through the list of habits based on the size of the habits array list 
            System.out.println("(" + (i + 1) + ") " + habits.get(i).getName()); //prints out the number of the habit by doing i+1, so the first habit is 1 instead of 0, and then prints the name of the habit using the getName() method from the Habit class
            //get(i) and getName() are ran one after another, left to right, so the get(i) method is called first to retrieve the habit at index i, and then the getName() method is called on that habit object to retrieve its name
            //get(i) is a built in arraylist method, and getName() is a method from the Habit class that returns the name of the habit
            //in Habit, name is a private variable, so classes like main cannot access it directly. getName() is a public 'getter' that lets other classes read the name without being able to change it (encapsulation)
        }
        int choice = readInt(); //readInt() method called again to read the user's input and return it as an integer, which is stored in a local variable called choice
        if (choice < 1 || choice > habits.size()) { //checks if the integer the user picked is less than one or bigger than the size of the habit array, as in that case the integer wouldtn be valid.
            System.out.println("Invalid habit selection.");
            //chose to return -1 instead of throwing an exception, since picking the wrong number is a normal user mistake rather than something going wrong in the program, and -1 can never be a real index
            return -1; //returns -1 to indicate that the user selected an invalid option, this means that if the user picks an invalid option it can be handled in the calling method, such as by prompting the user to try again or returning to the main menu
        }
        return choice - 1; //returns the index of the selected habit in the habits list, which is the user's choice minus 1, since the habits are displayed starting from 1 but the array list is zero-indexed. This allows the calling method to access the selected habit using its index in the habits list.
    }

    //method that reads a habit name, trims it, and checks it is valid and not already used. Keeps asking until it gets a good name, then returns it
    //split this into its own method instead of keeping it inside addHabits(), because editHabit() needs the exact same checks, and if the rules change they only need changing in one place
    static String readValidName() {
        while (true) { //while(true) for the same reason as readInt(), the user might need any number of tries before entering a valid name
            String name = scanner.nextLine().trim(); //trims whitespace from the beginning and end of the input
            if (!Habit.isValidName(name)) { //uses isValidName() from the Habit class to check the name is valid
                System.out.println("Habit name can't be empty or contain \" - \" or \": \". Try again.");
            } else if (manager.hasHabit(name)) { //uses hasHabit() from the HabitManager class to check a habit with this name doesnt already exist
                System.out.println("You already have a habit called \"" + name + "\". Try a different name.");
            } else {
                return name; //name passed both checks so it gets returned
            }
        }
    }

    static void addHabits() { //method that prompts the user to add one or more habits, validates the input, and adds the habits to the HabitManager
        System.out.println("How many habits would you like to add?");
        int size = readInt(); //readInt() method called 
        if (size < 1) {
            System.out.println("You need to add at least 1 habit."); //prints an error message if the user enters a number less than 1
            return;
        }

        //for loop instead of a while loop here because the number of habits is already known (size), so it just needs to run that many times
        for (int i = 0; i < size; i++) { //loops through the number of habits the user wants to add, prompting them to enter the name and description for each habit
            System.out.print("Enter a habit:");
            String name = readValidName(); //readValidName() keeps asking until the name is valid and not already used
            System.out.println("What is a description of your habit?");
            String description = scanner.nextLine(); //reads the user's input for the habit description, does not trim whitespace since a description can be empty or contain whitespace, and stores it in a local variable called description

            Habit habit = new Habit(name, description);//creates a new Habit object using the name and description provided by the user, and stores it in a local variable called habit
            //habit object is initialised using the constructor from the Habit class, which creates the name and description variables and initializes the completions list to an empty ArrayList
            manager.addHabit(habit); //addHabit() method from the HabitManager class is called to add the habit to the list of habits, and save it to the file
            System.out.println("Habit added: " + habit); //notifies the user that the habit has been added, and prints out the habit object using its toString() method, which returns a string representation of the habit in the format "name - description"
            //when using + to concatenate a string with an object, Java automatically calls the object's toString() method to convert it to a string representation. This is why habit is printed as "name - description".
        }
    }

    static void viewHabits() { //method to view the list of habits, prints a message if there are no habits yet, otherwise it loops through the list of habits and prints each habit using its toString() method
        if (manager.isEmpty()) { //uses isEmpty() method from the HabitManager class to check if there are any habits in the list, if not it prints a message and returns to the main menu
            System.out.println("No habits found yet.");
            return; //returns to the main menu without doing anything else, since there are no habits to view
        }
        //if there are habits
        System.out.println("Your habits:");
        for (Habit habit : manager.getHabits()) { //for each loop that iterates through the list of habits using the getHabits() method from the HabitManager class.
            System.out.println("- " + habit);  //prints each habit using its toString() method
        }
    }

    static void removeHabit() { //method to remove a habit from the lsit    
        if (manager.isEmpty()) { //uses isEmpty() method from the HabitManager class to check if there are any habits in the list, if not it prints a message and returns to the main menu
            //same as when checking if the habit list is empty in viewHabits()
            System.out.println("You haven't added any habits yet.");
            return;
        }
        System.out.println("Which habit would you like to remove?");
        int index = chooseHabit(); //calls the chooseHabit() method to display the list of habits and prompt the user to select one, returns the index of the selected habit in the habits list, or -1 if the user selects an invalid option
        if (index == -1) {
            return; //the index would be -1 if the user selected an invalid option, in which case the method returns to the main menu without doing anything else
        }
        String name = manager.getHabit(index).getName(); //gets the name of the habit before removing it, since once its removed it cant be accessed anymore, so the name is saved to use in the message after
        manager.removeHabit(index); //removeHabit() method from the HabitManager class removes the habit at that index from the list and saves the change to the file
        System.out.println("Removed habit: " + name); //tells the user which habit was removed
    }

    static void removeAllHabits() { //method that deletes every habit at once
        while (true) { //keeps asking until the user gives a proper Y or N, since deleting everything cant be undone so it shouldnt just guess what they meant
            System.out.println("Are you sure you would like to delete all habits? Type 'Y' or 'N' ");
            String yn = scanner.nextLine();
            if (yn.equalsIgnoreCase("Y")) { //https://www.w3schools.com/java/ref_string_equalsignorecase.asp
                manager.removeAllHabits(); //removeAllHabits() from the HabitManager class clears the whole list and saves, so the files end up empty too
                System.out.println("All habits deleted.");
                return;
            } else if (yn.equalsIgnoreCase("N")) {
                System.out.println("Habits not deleted.");
                return;
            } else {
                System.out.println("Invalid response");

            }

            //doesnt need to check if the list is empty first like the other methods, since clearing an empty list just does nothing anyway 
        }

    }

    static void logCompletionDates() { //method that lets the user record the dates they completed a habit, and how long it took
        if (manager.isEmpty()) { //same check as before, cant log anything if there are no habits
            System.out.println("You haven't added any habits yet.");
            return;
        }

        System.out.println("Which habit would you like to log?");
        int index = chooseHabit(); //chooseHabit() shows the list of habits and returns the index of the one the user picked, or -1 if they picked an invalid number
        if (index == -1) {
            return; //goes back to main menu if the choice wasnt valid
        }

        System.out.println("How many completion dates would you like to log?");
        int numDates = readInt(); //reads how many dates the user wants to enter
        if (numDates < 1) {
            System.out.println("Nothing to log."); //if they enter 0 or a negative number theres nothing to do so it just returns to the menu
            return;
        }

        for (int i = 0; i < numDates; i++) { //loops once for every date the user wants to log
            System.out.println("Enter completion date (YYYY-MM-DD):");
            String input = scanner.nextLine().trim(); //reads the date as text first and trims whitespace off the ends
            LocalDate date; //declared outside the try block so it can still be used after the try/catch
            try {
                date = LocalDate.parse(input); //tries to turn the text into an actual LocalDate object, only works if its in YYYY-MM-DD format and is a real date (e.g. 2026-02-30 wouldnt work)
            } catch (DateTimeParseException e) { //if the text isnt a valid date, parse() throws this exception, so it gets caught here instead of crashing the program
                System.out.println("That isn't a valid date in YYYY-MM-DD format. Try again.");
                i--; //takes 1 off i so the loop repeats for the same date, this way an invalid date doesnt use up one of the dates the user asked to log
                continue;
            }
            if (date.isAfter(LocalDate.now())) { //checks the date isnt in the future, since you cant have completed a habit on a day that hasnt happened yet
                System.out.println("That date is in the future. Try again.");
                i--;
                continue;
            }
            if (manager.getHabit(index).hasCompletionOn(date)) { //gets the chosen habit from the manager and then uses hasCompletionOn() from the Habit class to check if this date has already been logged
                //stops the same day being counted twice, which would mess up the statistics like the streaks and completion rate
                System.out.println("You already logged this habit on " + date + ". Try a different date.");
                i--;
                continue;
            }

            System.out.println("How many minutes did it take? (enter 0 if you didn't time it)");
            int duration = readInt(); //reads the number of minutes
            while (duration < 0) { //keeps asking until they enter 0 or more, since negative minutes doesnt make sense
                System.out.println("Minutes can't be negative. Try again:");
                duration = readInt();
            }

            Completion completion = new Completion(date, duration); //once the date and duration are both valid, creates a new Completion object using them
            manager.logCompletion(index, completion); //logCompletion() from the HabitManager class adds the completion to the chosen habit and saves it to the file
        }

        System.out.println("Completion dates successfully recorded."); //only prints once the loop has finished and all the dates are logged
    }

    static void viewCompletionDates() { //method that shows every habit with all the dates it was completed on
        if (manager.isEmpty()) {
            System.out.println("No completion dates logged yet."); //if there are no habits there cant be any completion dates either
            return;
        }
        System.out.println("Your completion dates:");
        for (Habit habit : manager.getHabits()) { //for each loop going through every habit
            ArrayList<Completion> completions = habit.getCompletions(); //getCompletions() from the Habit class gets that habits list of completions, stored in a local variable so it doesnt have to keep calling the method
            System.out.println(habit.getName() + ":"); //prints the habit name as a sort of heading
            if (completions.isEmpty()) {
                System.out.println("  (none yet)"); //shows this instead of just leaving it blank if the habit hasnt been logged yet
            }

            ArrayList<Completion> sorted = habit.getSortedCompletions(); //getting the getsortedcompletions method from the habit class
            for (Completion sortedCompletion : sorted) { //for each loop going through sorted array, then printing out everything in the array. This prints out the completion dates in order
                System.out.println(" - " + sortedCompletion);
            }

        }
    }

    static void editHabit() {

        if (manager.isEmpty()) {
            System.out.println("No habits added yet to edit.");
            return;
        }
        ArrayList<Habit> habits = manager.getHabits();
        System.out.println("Which habit would you like to edit?");
        int index = chooseHabit(); //chooseHabit() shows the list of habits and returns the index of the one the user picked, or -1 if they picked an invalid number
       

        if (index == -1) {
            return; //goes back to main menu if the choice wasnt valid
        }
        String description = habits.get(index).getDescription();
        String name = habits.get(index).getName();
        while (true) { //loops until the user picks 1 or 2, then break leaves the loop so the edit can be saved
            System.out.println("Would you like to edit description (1) or habit name (2) ?");
            int option = readInt();

            if (option == 1) {
                System.out.println("What would you like the new description to be?");
                description = scanner.nextLine();

                break;
            } else if (option == 2) {
                System.out.println("What would you like the new habit name to be?");
                name = readValidName(); //same checks as when adding a habit (trim, valid name, not a duplicate)

                break;
            } else {
                System.out.println("Invalid option, type 1 or 2");

            }

          
        }
     manager.logNewEdits(index, name, description);
    }

    static void viewHabitStatistics() { //method that shows the statistics for each habit
        if (manager.isEmpty()) {
            System.out.println("You haven't added any habits yet.");
            return;
        }
        System.out.println("Your habit statistics:");
        for (Habit habit : manager.getHabits()) { //goes through every habit one at a time
            System.out.println(habit.getName() + ":");
            if (habit.getTotalCompletions() == 0) { //if the habit has no completions theres no stats to show, and some would come out as null (like first completed), so it skips it
                System.out.println("  (no completions logged yet)");
                continue; //skips to the next habit in the loop
            }
            //all the calculations are done by methods in the Habit class, main just calls them and prints the results
            System.out.println("  Total completions: " + habit.getTotalCompletions());
            System.out.println("  First completed: " + habit.getFirstCompletionDate());
            System.out.println("  Last completed: " + habit.getLastCompletionDate());
            System.out.println("  Completions in the last 7 days: " + habit.getCompletionsInLastDays(7)); //same method used twice, just with a different number of days passed in
            System.out.println("  Completions in the last 30 days: " + habit.getCompletionsInLastDays(30));
            System.out.println("  Current streak: " + habit.getCurrentStreak() + " day(s)");
            System.out.println("  Longest streak: " + habit.getLongestStreak() + " day(s)");
            System.out.println("  Completion rate: " + String.format("%.1f", habit.getCompletionRate()) + "% of days since first completion");
            //String.format("%.1f", ...) rounds the number to 1 decimal place so it doesnt print something like 33.333333333
            if (habit.getTotalMinutes() > 0) { //only shows the time stats if at least one completion was timed, otherwise it would just say 0 minutes which isnt very useful
                System.out.println("  Total time: " + habit.getTotalMinutes() + " minutes (average "
                        + String.format("%.1f", habit.getAverageMinutes()) + " minutes per timed session)");
            }
        }
    }

}
