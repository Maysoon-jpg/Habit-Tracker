package src.storage; //belongs to the storage package inside src, which holds the code for saving and loading to files, keeps the file handling separate from the rest of the program

import src.model.Completion; //needs to import completion and habit now since they are in a different package (model)
import src.model.Habit;

import java.io.BufferedReader; //imports BufferedReader class for reading text from a character-input stream, allows program to read text from a file efficiently, one line at a time
import java.io.File; //Imports file class , used to represent files and directories, it is used to create directories if they don't exist when saving habits and completions
import java.io.FileReader; //imports FileReader, allows java to read the contents of a text file
import java.io.FileWriter; //allows java to write information to a file, used to save habits and completions to their respective files
import java.io.IOException; //this is an exception that can occur when something goes wrong whie reading or writing to a file, it is used to handle errors that may occur during file operations
import java.time.LocalDate; //Allows program to work with dates, used to store the date a habit was completed
import java.time.format.DateTimeParseException; //exception that occurs when java cannot convert piece of text into a valid date
import java.util.ArrayList; //resizable list that stores multiple objects, used to store habits and completions in memory

public class FileManager { //creating Filemanager class, which can be accessed from other classes in the same package, it is responsible for loading and saving habits and completions to and from files

    private final String habitsFile; //creates a variable called habitsFile, storing location of the textfile containing the habits
    private final String completionsFile; //creates a variable called completionsFile, storing location of the textfile containing the completions
    //final means its value cannot be changed after it has been assigned, ensuring that the file paths remain constant throughout the program's execution
    //can only be accessed directly within this class since it is private.

    public FileManager(String habitsFile, String completionsFile) { //this constructor initializes the FileManager with the paths to the habits and completions files
        //constructor runs when you create a fileManager object
        this.habitsFile = habitsFile; //path to habits file is assigned to the habitsFile variable of the FileManager instance
        this.completionsFile = completionsFile; //path to completions file is assigned to the completionsFile variable of the FileManager instance
    }

    public ArrayList<Habit> loadHabits() { //this method loads habits and their completions from the specified files and returns them as an ArrayList of Habit objects
        ArrayList<Habit> habits = new ArrayList<>(); //creates a new ArrayList to store the loaded habits

        if (!new File(habitsFile).exists()) { //checks if the habits file exists yet, it wont the first time the program is ever run since nothing has been saved
            return habits; //just returns the empty list so the program starts with no habits, instead of trying to read a file that isnt there and printing an error message for no reason
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(habitsFile))) { //this opens the habits file for reading using a BufferedReader, which allows efficient reading of text from the file
            //try with resources is used to automatically close the BufferedReader after the try block is executed, ensuring that the file is properly closed even if an exception occurs
            String line; //creates string variable called line, which will be used to store each line read from the habits file
            while ((line = reader.readLine()) != null) {
                //reader.readline() reads one line from the file at a time, and the while loop continues until there are no more lines to read
                //the result from reader.readline() is assigned to line variable
                //the loop continues as long as the result is not null, where null means there are no more lines to read
                if (line.trim().isEmpty()) {
                    continue;
                    //this checks if the line is empty or only contains whitespace, if so it skips to the next iteration of the loop and moves to the next line.
                }
                String[] parts = line.split(" - ", 2); //https://www.w3schools.com/java/ref_string_split.asp
                //split() divides a String into separate pieces, it will split it into a maximum of two parts and - tells them where to split the text, the first part will be the habit name and the second part will be the habit description
                //results are stored in a String array called parts, where parts[0] will contain the habit name and parts[1] will contain the habit description
                //when the program starts again, it reads the line back as one string e.g. reading - read every day, but habit constructor needs the name and desc as 2 values (new Habit(name, description))
                String description = ""; //description starts off empty
                if (parts.length > 1) {
                    description = parts[1]; //only uses parts[1] if the line actually had a description after the " - ", otherwise it stays empty
                }

                try {
                    habits.add(new Habit(parts[0], description)); //creates a new Habit object using the name and description extracted from the line, and passes it to the Habit constructor, which is then added to the habits ArrayList
                } catch (IllegalArgumentException e) { //if the habit name is invalid, the Habit constructor will throw an IllegalArgumentException, which is caught here and ignored, allowing the program to continue loading other habits without crashing
                    //the constructor actually throws an InvalidHabitNameException, but since that class extends IllegalArgumentException (inheritance) it still gets caught here
                }
            }
        } catch (IOException e) { //this exception occurs if there is an issue reading the habits file, such as the file not being found or being inaccessible
            System.out.println("An error occurred while loading your habits."); //prints an error message to the console if there is an issue reading the habits file, such as the file not being found or being inaccessible
        }

        if (!new File(completionsFile).exists()) { //same check for the completions file, if its not there yet then there are no completions to load
            return habits; //returns the habits that were loaded so far, so they dont get lost just because the completions file is missing
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(completionsFile))) { // this opens the completions file for reading using a BufferedReader, which allows efficient reading of text from the file
            String line; //creates a string variable to hold each line from the completions file
            while ((line = reader.readLine()) != null) { //reads the file one line at a time, and continues until there are no more lines to read
                String[] parts = line.split(": ", 2); //splits each line using : as the separator, where the first part will be the habit name and the second part will be the completion date and duration
                //e.g. if the line is "Exercise: 2023-09-15, 30", parts[0] will be "Exercise" and parts[1] will be "2023-09-15, 30"
                if (parts.length < 2) {
                    continue;
                    //checks if it was split into at least two parts, if not it skips to the next iteration of the loop and moves to the next line
                }
                Habit habit = findHabit(habits, parts[0]); //calls the findHabit() method
                //this searches the habits arraylist for a habit in the name stored in parts[0]
                //if a habit with that name is found, it is returned and stored in the habit variable, otherwise habit will be null
                Completion completion = parseCompletion(parts[1].trim()); //calls the parseCompletion() method further down and passes completion information to it.
                if (habit != null && completion != null) { //if habit is not null and completion is not null, it means a valid habit and completion were found, so it adds the completion to the habit's list of completions
                    habit.addCompletion(completion); //adds the completion to the habit's list of completions, allowing the program to keep track of when the habit was completed and for how long
                }
            }
        } catch (IOException e) {
            System.out.println("An error occurred while loading your completions.");
            //prints an error message to the console if there is an issue reading the completions file, such as the file not being found or being inaccessible
        }

        return habits; //returns the ArrayList of habits that were loaded from the files, allowing other parts of the program to access and work with the loaded habits and their completions
    }

    public void saveHabits(ArrayList<Habit> habits) { //public method called saveHabits, which accepts an arraylisto f habit objects, void means the method doesnt return anything

        new File(habitsFile).getParentFile().mkdirs();
        //this makes sure the directiory containing the habits file exists.
        //getParentFile() gets the directory containing the habits file
        //mkdirs() creates the directory and any missing parent directories https://www.geeksforgeeks.org/java/file-mkdirs-method-in-java-with-examples/

        //learned try with resources https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html
        try (FileWriter habitWriter = new FileWriter(habitsFile, false); //this opens the habits file for writing using a FileWriter, which allows writing text to the file
                 FileWriter completionWriter = new FileWriter(completionsFile, false)) { //this opens the completions file for writing using a FileWriter, which allows writing text to the file
            //the second argument false means that the file will be overwritten if it already exists, rather than appending to it, ensuring that the file contains only the latest habits and completions
            for (Habit habit : habits) { //for loop which goes through each habit object in the habits arraylist. habit represents the current habit object.
                habitWriter.write(habit.getName() + " - " + habit.getDescription() + "\n"); //writes the habit as one line in the format "name - description", \n moves onto a new line so each habit is on its own line
                for (Completion completion : habit.getCompletions()) { //goes through every completion for the current habit
                    completionWriter.write(habit.getName() + ": " + completion.getDate() + ", " + completion.getDuration() + "\n");
                    //writes each completion as "name: date, minutes" e.g. "Exercise: 2023-09-15, 30"
                    //the habit name is written at the start of every line so when loading, the program knows which habit each completion belongs to
                }
            }
        } catch (IOException e) {
            System.out.println("An error occurred while saving your habits."); //prints an error message if something goes wrong while writing to the files, instead of the program crashing
        }
    }

    private Completion parseCompletion(String text) { //private method that turns a piece of text like "2023-09-15, 30" back into a Completion object, only used inside this class so its private
        String datePart = text; //if theres no duration in the text, the whole text is just the date
        int duration = 0; //duration is 0 by default in case it wasnt saved
        try {
            if (text.contains(", ")) { //if theres a ", " then the text has a duration after the date
                String[] parts = text.split(", ", 2); //splits it into the date and the duration, e.g. "2023-09-15" and "30"
                datePart = parts[0];
                duration = Integer.parseInt(parts[1].trim()); //turns the duration text into an int
            }
            return new Completion(LocalDate.parse(datePart.trim()), duration); //turns the date text into a LocalDate, then creates and returns a new Completion object
        } catch (DateTimeParseException | IllegalArgumentException e) {
            //if the date isnt valid, or the duration isnt a number (or is negative), an exception gets thrown and caught here
            return null; //returns null so loadHabits() knows this line was invalid and just skips it, instead of the whole program crashing
        }
    }

    private Habit findHabit(ArrayList<Habit> habits, String name) { //private method that searches the list of habits for one with a matching name
        for (Habit habit : habits) { //goes through each habit in the list
            if (habit.getName().equals(name)) {
                return habit; //as soon as it finds a habit with the same name it returns it, which also ends the loop early
            }
        }
        return null; //if it gets through the whole list without finding a match, returns null to show no habit has that name
    }
}
