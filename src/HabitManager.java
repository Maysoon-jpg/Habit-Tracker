// habit manager is responsible for managing all habits, so allows the program to add / remove habits, check whether habits already exist, record completions etc.
package src; //belongs to a package called src

import java.util.ArrayList; //importing the ArrayList class
import src.model.Completion;
import src.model.Habit; //imports from the model package, needed since these classes are in a different package now
import src.storage.FileManager;

public class HabitManager {

    private ArrayList<Habit> habits = new ArrayList<>(); //list that stores all the habits
    //ArrayList instead of a normal array because the number of habits keeps changing as the user adds and removes them, and an array has a fixed size
    private FileManager fileManager = new FileManager("data/habits.txt", "data/completion_dates.txt"); //reads and writes habits to the files

    //used composition here (habitmanager HAS a list of habits and HAS a filemanager) instead of inheritance
    //thought about making it extend ArrayList<Habit> since its basically just a list, but then main could call things like add() or clear() straight on it and skip save(), so the file wouldnt update
    //keeping the list private means the only way to change it is through the methods below, which all save
    //also habitmanager isnt a filemanager, it just uses one, so extending FileManager wouldnt make sense either
    //adds a new habit to the list and saves it
    public void addHabit(Habit habit) {
        habits.add(habit);
        save();
    }

    //removes the habit at the given position and saves
    public void removeHabit(int index) {
        habits.remove(index);
        save();
    }

    //removes every habit and saves
    public void removeAllHabits() {

        habits.clear();
        save();
    }

    //returns the habit at the given position
    public Habit getHabit(int index) {
        return habits.get(index);
    }

    //returns the full list of habits
    public ArrayList<Habit> getHabits() {
        return habits;
    }

    //returns true if there are no habits
    public boolean isEmpty() {
        return habits.isEmpty();
    }

    //returns true if a habit with this name already exists (ignores upper/lower case)
    public boolean hasHabit(String name) {
        for (Habit habit : habits) {
            if (habit.getName().equalsIgnoreCase(name.trim())) {
                return true;
            }
        }
        return false;
    }

    //adds a completion to the habit at the given position and saves
    public void logCompletion(int index, Completion completion) {
        habits.get(index).addCompletion(completion);
        save();
    }

    public void logNewEdits(int index, String name, String description){
        //habits.get(index).getName();
        habits.get(index).setName(name);
        habits.get(index).setDescription(description);
        save();


    }

   
    //loads the habits from the file
    public void load() {
        habits = fileManager.loadHabits();
    }

    //saves the habits to the file
    private void save() {
        fileManager.saveHabits(habits);
    }
}
