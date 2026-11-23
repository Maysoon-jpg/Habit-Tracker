package src;

//importing libraries
import java.time.LocalDate; // Used to check that a completion date is a real date
import java.time.format.DateTimeParseException; // Error thrown when a date is not in YYYY-MM-DD format
import java.util.ArrayList; // A list that can grow or shrink
import java.util.Scanner; // Receives user input from the console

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

// Main class - handles the menu and user input.
// All the habit data is stored and saved by the HabitManager.
public class Main {

    // One shared scanner for the whole program. Creating a new Scanner(System.in) in every method
    // is a bug: each scanner buffers input ahead, so typed/pasted input can get "lost" between them.
    static Scanner scanner = new Scanner(System.in);

    // One shared HabitManager that holds every habit while the program runs
    static HabitManager manager = new HabitManager();

    // Reads a whole number from the user. If they type something that isn't a number (e.g. "abc"),
    // it asks again instead of crashing with an InputMismatchException.
    static int readInt() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number:");
            }
        }
    }

// Java starts executing from here when the program is ran
    public static void main(String[] args) {
        manager.load(); // load saved habits and completion dates from the files

        while (true) {
            displayMenu();
        }
        //repeatedly display the menu until the user chooses to exit using while loop using displayMenu() method
        //without this while loop, the program would only display the menu once and then exit after the user makes a selection
    }

    static void displayMenu() {

        System.out.println("Pick an option (type the number): \n(1) Add habits \n(2) View habits \n(3) Remove a habit \n(4) Delete all habits \n(5) Log completion dates \n(6) View completion dates\n(7) View habit statistics\n(8) Exit");
        int option = readInt(); //reads the user's choice (safely - won't crash on letters)

        // Check the user's choice and call the corresponding method
        if (option == 1) {
            System.out.println("You selected option 1: Add habits");
            addHabits();
        } else if (option == 2) {
            System.out.println("You selected option 2: View habits");
            viewHabits();
        } else if (option == 3) {
            System.out.println("You selected option 3: Remove a habit");
            removeHabit();
        } else if (option == 4) {
            System.out.println("You selected option 4: Delete all habits");
            removeAllHabits();
        } else if (option == 5) {
            System.out.println("You selected option 5: Log completion dates");
            logCompletionDates();
        } else if (option == 6) {
            System.out.println("You selected option 6: View completion dates");
            viewCompletionDates();
        } else if (option == 7) {
            System.out.println("You selected option 7: View habit statistics");
            viewHabitStatistics();
        } else if (option == 8) {
            System.out.println("Exiting...");
            System.exit(0);
        } else {
            System.out.println("Invalid option. Please try again.");
        }
    }

    // Shows a numbered list of habits and asks the user to pick one.
    // Returns the zero-based index of the chosen habit, or -1 if the choice was invalid.
    static int chooseHabit() {
        ArrayList<Habit> habits = manager.getHabits();
        for (int i = 0; i < habits.size(); i++) { //for loop iterating through every habit in ArrayList.
            System.out.println("(" + (i + 1) + ") " + habits.get(i).getName());
        }
        int choice = readInt();
        //checks if the users number inputted is valid, as it has to be between 1 and the number of habits in the list.
        if (choice < 1 || choice > habits.size()) {
            System.out.println("Invalid habit selection.");
            return -1;
        }
        return choice - 1; // subtract 1 from their selection as ArrayList starts from 0 instead of 1.
    }

    // Add habits - asks the user for habits and gives them to the HabitManager, which saves them to "habits.txt"
    static void addHabits() {
        System.out.println("How many habits would you like to add?");
        int size = readInt();
        if (size < 1) {
            System.out.println("You need to add at least 1 habit.");
            return;
        }

        for (int i = 0; i < size; i++) { //repeats for the number of times the user inputted, allowing the user to add multiple habits in one go
            System.out.print("Enter a habit:");
            String name = scanner.nextLine().trim();
            // an empty name, or one containing " - " or ": " (the separators used in the files), would break loading later
            if (name.isEmpty() || name.contains(" - ") || name.contains(": ")) {
                System.out.println("Habit name can't be empty or contain \" - \" or \": \". Try again.");
                i--; // repeat this step
                continue;
            }
            System.out.println("What is a description of your habit?");
            String description = scanner.nextLine();

            Habit habit = new Habit(name, description); //creates a new Habit object for each habit added
            manager.addHabit(habit); //the manager stores the habit and saves it to the file
            System.out.println("Habit added: " + habit.getName() + " - " + habit.getDescription());
        }
    }

    // Viewing habits
    static void viewHabits() {
        if (manager.isEmpty()) {
            System.out.println("No habits found yet.");
            return;
        }
        System.out.println("Your habits:");
        for (Habit habit : manager.getHabits()) {
            System.out.println("- " + habit.getName() + " - " + habit.getDescription());
        }
    }

    // Remove a single habit (and its completion dates)
    static void removeHabit() {
        if (manager.isEmpty()) {
            System.out.println("You haven't added any habits yet.");
            return;
        }
        System.out.println("Which habit would you like to remove?");
        int index = chooseHabit();
        if (index == -1) {
            return;
        }
        String name = manager.getHabit(index).getName();
        manager.removeHabit(index);
        System.out.println("Removed habit: " + name);
    }

    static void removeAllHabits() {
        manager.removeAllHabits();
        System.out.println("All habits deleted.");
    }

//method to log completion dates for habits, allowing the user to select a habit and enter multiple completion dates for that habit, which are then saved to "completion_dates.txt" by the HabitManager
    static void logCompletionDates() {
        if (manager.isEmpty()) { //so that the user knows they need to add habits before logging completion dates
            System.out.println("You haven't added any habits yet.");
            return;
        }

        System.out.println("Which habit would you like to log?");
        //Initially had the user input the habit they wanted to log as a string, but this was changed to a selection from a list of habits to avoid errors and make it easier for the user.
        int index = chooseHabit();
        if (index == -1) {
            return;
        }

        System.out.println("How many completion dates would you like to log?");
        int numDates = readInt(); //number of completion dates inputted by user.
        if (numDates < 1) {
            System.out.println("Nothing to log.");
            return;
        }

        for (int i = 0; i < numDates; i++) { //repeats for the number of completion dates the user wants to log
            System.out.println("Enter completion date (YYYY-MM-DD):");
            String date = scanner.nextLine().trim();
            try {
                LocalDate.parse(date); // throws an error if the date isn't valid, e.g. "hello" or "2026-13-45"
            } catch (DateTimeParseException e) {
                System.out.println("That isn't a valid date in YYYY-MM-DD format. Try again.");
                i--; // repeat this loop step so the user still gets to enter the number of dates they asked for
                continue;
            }
            manager.logCompletion(index, date); //adds the date to the habit and saves it
        }

        System.out.println("Completion dates successfully recorded.");
    }

//method to view completion dates, grouped by habit
    static void viewCompletionDates() {
        if (manager.isEmpty()) {
            System.out.println("No completion dates logged yet.");
            return;
        }
        System.out.println("Your completion dates:");
        for (Habit habit : manager.getHabits()) {
            ArrayList<String> dates = habit.getCompletionDates();
            System.out.println(habit.getName() + ":");
            if (dates.isEmpty()) {
                System.out.println("  (none yet)");
            }
            for (String date : dates) {
                System.out.println("  - " + date);
            }
        }
    }

    static void viewHabitStatistics() {
        System.out.println("Viewing habit statistics is not yet implemented.");
    }

}
