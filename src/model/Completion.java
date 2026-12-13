package src.model; //belongs to the model package, since a completion is part of the data along with habit

//importing libraries
import java.time.LocalDate; //build in java package that allows to work with dates

public class Completion { //completion class , other classes can acces this class because it is public
    // every completion object has these variables, which are final, meaning they cannot be changed after they are initialized in the constructor
    private final LocalDate date; //represents the date when the habit was completed, using the LocalDate class from the java.time package
    private final int duration; //represents the duration of time spent on the habit, in minutes, using an integer data type

    public Completion(LocalDate date, int duration) { //constructor for the Completion class, which is called when a new Completion object is created, it takes two parameters: date and duration
        if (date == null) {
            throw new IllegalArgumentException("A completion must have a date.");
            //checks if the date parameter is null, if it is, it throws an IllegalArgumentException with a message indicating that a completion must have a date
        }
        if (duration < 0) {
            throw new IllegalArgumentException("Duration can't be negative.");
            //checks if the duration parameter is negative, if it is, it throws an IllegalArgumentException with a message indicating that the duration can't be negative
        }
        //throwing errors means that if the conditions are not met, the program will display an error message, preventing the creation of a Completion object with invalid data
        this.date = date; //assigns the value of the date parameter to the date instance variable of the Completion object being created
        this.duration = duration; //assigns the value of the duration parameter to the duration instance variable of the Completion object being created
    }

    public LocalDate getDate() {
        return date; //returns the date instance variable of the Completion object, allowing other classes to access the date when the habit was completed
    }

    public int getDuration() {
        return duration; //returns the duration instance variable of the Completion object, allowing other classes to access the duration of time spent on the habit
    }

    @Override //indicates that the following method overrides a method from a superclass (in this case, the toString() method from the Object class)
    //object class is superclass of all classes in Java, and it provides a default implementation of the toString() method, which returns a string representation of the object
    //using override to replace default version of tostring() with own version, so it can display something meaningful
    public String toString() {
        if (duration > 0) { //checks if the duration is longer than 0
            return date + " (" + duration + " min)";

            //if it is longer than 0, returns a string that combines the date and duration in a specific format, e.g. "2023-09-15 (30 min)"
        }
        return date.toString(); //this executes if the duration is 0 or less, it returns a string representation of the date only, e.g. "2023-09-15"
    } 
}
