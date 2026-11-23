package src;

import java.io.BufferedReader; // Reads text from a file, one line at a time
import java.io.File; // Used to make sure the data folder exists
import java.io.FileReader; // Opens an existing file for reading
import java.io.FileWriter; // Creates or writes to a file
import java.io.IOException; // Handles errors that could occur during file operations
import java.util.ArrayList; // needed so Java knows what ArrayList is

// HabitManager is in charge of the list of habits.
// Main asks the manager to add/remove/log habits instead of touching the files itself,
// so all the habit data (and saving/loading it) lives in one place.
public class HabitManager {

    private static final String HABITS_FILE = "data/habits.txt";
    private static final String COMPLETIONS_FILE = "data/completion_dates.txt";

    private ArrayList<Habit> habits;

    public HabitManager() {
        habits = new ArrayList<>();
    }

    // working with the list

    public void addHabit(Habit habit) {
        habits.add(habit);
        save();
    }

    // index is zero-based (0 = first habit)
    public void removeHabit(int index) {
        habits.remove(index);
        save();
    }

    public void removeAllHabits() {
        habits.clear();
        save();
    }

    public Habit getHabit(int index) {
        return habits.get(index);
    }

    public ArrayList<Habit> getHabits() {
        return new ArrayList<>(habits); // copy, so other classes can't change the list directly (encapsulation)
    }

    public int getHabitCount() {
        return habits.size();
    }

    public boolean isEmpty() {
        return habits.isEmpty();
    }

    // adds a completion date to the habit at the given index and saves it
    public void logCompletion(int index, String date) {
        habits.get(index).addCompletionDate(date);
        save();
    }

    // saving and loading 

    // Reads habits.txt and completion_dates.txt and rebuilds the list of Habit objects,
    // including each habit's completion dates.
    public void load() {
        habits.clear();

        // load habits ("name - description" on each line)
        try {
            BufferedReader reader = new BufferedReader(new FileReader(HABITS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) { // skip blank lines instead of crashing on them
                    continue;
                }
                String[] parts = line.split(" - ", 2);
                // a line with no " - " has no description; parts[1] would crash with ArrayIndexOutOfBoundsException
                String description = parts.length > 1 ? parts[1] : "";
                habits.add(new Habit(parts[0], description));
            }
            reader.close();
        } catch (IOException e) {
            // file doesn't exist yet - start with an empty list
        }

        // load completion dates ("name: date" on each line) and attach them to the matching habit
        try {
            BufferedReader reader = new BufferedReader(new FileReader(COMPLETIONS_FILE));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(": ", 2);
                if (parts.length < 2) {
                    continue;
                }
                Habit habit = findHabit(parts[0]);
                if (habit != null) {
                    habit.addCompletionDate(parts[1].trim());
                }
            }
            reader.close();
        } catch (IOException e) {
            // no completion dates logged yet
        }
    }

    // Writes the whole list back to both files (overwrites them),
    // so the files always match what is in memory.
    public void save() {
        new File("data").mkdirs(); // create the data folder if it doesn't exist yet

        try {
            FileWriter habitWriter = new FileWriter(HABITS_FILE, false);
            FileWriter completionWriter = new FileWriter(COMPLETIONS_FILE, false);
            for (Habit habit : habits) {
                habitWriter.write(habit.getName() + " - " + habit.getDescription() + "\n");
                for (String date : habit.getCompletionDates()) {
                    completionWriter.write(habit.getName() + ": " + date + "\n");
                }
            }
            habitWriter.close();
            completionWriter.close();
        } catch (IOException e) {
            System.out.println("An error occurred while saving your habits.");
        }
    }

    // finds a habit by its name, or returns null if there isn't one
    private Habit findHabit(String name) {
        for (Habit habit : habits) {
            if (habit.getName().equals(name)) {
                return habit;
            }
        }
        return null;
    }

}
