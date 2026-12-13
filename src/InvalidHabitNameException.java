// custom exception that gets thrown when someone tries to make a habit with an invalid name (empty, or containing " - " or ": ")
package src; //belongs to a package called src

public class InvalidHabitNameException extends IllegalArgumentException {
    //extends means this class inherits from IllegalArgumentException, so it IS a type of IllegalArgumentException (subclass), and gets all of its methods like getMessage() for free
    //used inheritance here because an invalid habit name really is a kind of illegal argument, so it makes sense for it to be a subclass rather than a completely separate class
    //the name of the exception also makes it clearer what actually went wrong compared to a general IllegalArgumentException
    //because it is still an IllegalArgumentException, the catch (IllegalArgumentException e) in filemanager still catches it without needing to be changed
    // https://www.geeksforgeeks.org/java/inheritance-in-java/

    public InvalidHabitNameException(String name) { //constructor, takes the invalid name so it can be included in the error message
        super("Invalid habit name: " + name);
        //super() calls the constructor of the parent class (IllegalArgumentException) and passes the message to it, so getMessage() will return e.g. "Invalid habit name: "
        //https://www.geeksforgeeks.org/java/super-keyword/
    }
}
