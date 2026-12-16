// habit class represents one habit, it stores the habits name, description and every time it was completed, and also works out all the statistics for it (streaks, completion rate etc)
package src.model; //belongs to the model package inside src, which holds the classes that represent the data (habit, completion and the exception for bad habit names)

//importing libraries
import java.time.LocalDate; //built in java class for dates (without a time), used for the completion dates and for getting todays date https://www.geeksforgeeks.org/java/java-time-localdate-class-in-java/
import java.time.temporal.ChronoUnit; //used to work out how many days there are between two dates, needed for the completion rate https://www.geeksforgeeks.org/java/chronounit-values-method-in-java-with-examples/
import java.util.ArrayList; //resizable list, used to store the completions and the sorted dates
import java.util.Collections; //has useful methods for lists, used here for Collections.sort() to put the dates in order https://www.geeksforgeeks.org/java/collections-sort-java-examples/

public class Habit { //habit class, public so other classes like main, habitmanager and filemanager can use it

    private String name; //the name of the habit e.g. "Reading"
    private String description; //a short description of the habit e.g. "Read every day"
    private ArrayList<Completion> completions = new ArrayList<>(); //every time this habit was completed
    //ArrayList again rather than an array, since theres no way of knowing how many times a habit will be completed
    //all three are private so other classes cant change them directly, they have to use the getters/methods below instead (encapsulation)

    //a habit HAS completions, it isnt a type of completion (and a completion isnt a type of habit), so no point using inheritance between them
    //if completion extended habit, every completion would end up with its own name, description, streaks etc which doesnt make sense
    //inheritance would only really be useful if i added different kinds of habits later, like a WeeklyHabit that extends Habit and counts streaks in weeks instead of days
    public Habit(String name, String description) { //constructor, runs whenever a new Habit object is created e.g. new Habit("Reading", "Read every day")
        if (!isValidName(name)) { //uses the isValidName() method below to check the name first
            throw new InvalidHabitNameException(name);
            //if the name isnt valid it throws an error and the habit doesnt get made, so there can never be a habit with a bad name
            //uses my own InvalidHabitNameException class, which extends (inherits from) IllegalArgumentException, so the error says exactly what went wrong
            //main already checks the name before getting here, but this is a backup in case a bad name comes from somewhere else (like the save file)
        }
        if (description == null) {
            description = ""; //if no description was given, sets it to an empty string instead so it doesnt print "null" later
        }
        this.name = name; //assigns the name passed in to the name attribute of this habit object
        this.description = description; //same for the description
    }

    //a name is valid if it isn't empty and doesn't contain " - " or ": " (these are used as separators in the save files)
    public static boolean isValidName(String name) {
        //static means it belongs to the class itself rather than one habit object, so it can be called as Habit.isValidName() before a habit even exists
        if (name == null || name.trim().isEmpty()) {
            return false; //name is invalid if theres nothing there or its just spaces
        }
        return !name.contains(" - ") && !name.contains(": ") && !name.endsWith(" -");
        //if the name had " - " or ": " in it, filemanager would split the line in the wrong place when loading, so those arent allowed
    }

    public String getName() { //getter, lets other classes read the name without being able to change it
        return name;
    }

    public String getDescription() { //getter for the description
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setName(String name) {
        if (!isValidName(name)) {
            throw new InvalidHabitNameException(name); //same as the constructor, so a habit can never be given a bad name
        }
        this.name = name;
    }

    public ArrayList<Completion> getCompletions() { //getter for the list of completions, used by main to print the dates and by filemanager to save them
        return completions;
    }

    //adds a completion, returns false if this date was already logged
    public boolean addCompletion(Completion completion) {
        if (hasCompletionOn(completion.getDate())) { //checks if theres already a completion on that date using hasCompletionOn() below
            return false; //doesnt add it, since the same day being counted twice would mess up the stats
        }
        if (completion.getDate().isAfter(LocalDate.now())) { //cant complete a habit on a day that hasnt happened yet
            return false;
        }
        completions.add(completion); //adds the completion to the list
        return true; //returns true to show it was added successfully (this is what the tests check)
    }

    //returns true if the habit was completed on the given date
    public boolean hasCompletionOn(LocalDate date) {
        for (Completion completion : completions) { //goes through every completion in the list
            if (completion.getDate().equals(date)) { //uses .equals() instead of == because dates are objects, and == would only check if they are the exact same object not the same date
                return true; //found a match so it can stop looking
            }
        }
        return false; //went through the whole list and didnt find the date
    }
//habit statistics methods
    //returns all completion dates sorted from oldest to newest

    private ArrayList<LocalDate> getSortedDates() {

        ArrayList<LocalDate> dates = new ArrayList<>(); //new empty list just for the dates
        for (Completion completion : completions) {
            dates.add(completion.getDate()); //takes the date out of each completion and adds it to the list
        }
        Collections.sort(dates); //sorts the dates into order, needed because the user can log dates in any order (e.g. log last week after today) https://www.geeksforgeeks.org/java/collections-sort-java-examples/
        return dates;
    }

    public ArrayList<Completion> getSortedCompletions() {

        ArrayList<Completion> sorted = new ArrayList<>();

        ArrayList<LocalDate> dates = getSortedDates();

        for (int i = 0; i < dates.size(); i++) {
            for (Completion completion : completions) {
                if (completion.getDate().equals(dates.get(i))) {
                    sorted.add(completion);
                }
            }
        }
        return sorted; //returns the array with sorted completions (including the date and completion time)
    }

    public int getTotalCompletions() { //returns how many times the habit has been completed
        return completions.size(); //this is just the size of the list, since each completion is a different day
    }

    //returns the oldest completion date, or null if there are none
    public LocalDate getFirstCompletionDate() {
        ArrayList<LocalDate> dates = getSortedDates(); //gets the dates in order
        if (dates.isEmpty()) {
            return null; //no completions means there is no first date
        }
        return dates.get(0); //since the list is sorted, the first item is the oldest date
    }

    //returns the newest completion date, or null if there are none
    public LocalDate getLastCompletionDate() {
        ArrayList<LocalDate> dates = getSortedDates();
        if (dates.isEmpty()) {
            return null;
        }
        return dates.get(dates.size() - 1); //last item in the sorted list is the newest date, size() - 1 because lists start at index 0
    }

    //counts completions in the last given number of days (including today)
    public int getCompletionsInLastDays(int days) {
        //days is passed in so the same method works for both 7 days and 30 days in main
        LocalDate start = LocalDate.now().minusDays(days - 1); //works out the first day of the period, days - 1 because today counts as one of the days
        int count = 0; //counter starts at 0
        for (Completion completion : completions) {
            if (!completion.getDate().isBefore(start)) { //if the date isnt before the start then its inside the period
                count++; //so it gets counted
            }
        }
        return count;
    }

    //counts how many days in a row the habit has been done, ending today (or yesterday if not done yet today)
    public int getCurrentStreak() {
        LocalDate day = LocalDate.now(); //starts checking from today
        if (!hasCompletionOn(day)) {
            day = day.minusDays(1);
            //if it hasnt been done today yet, starts from yesterday instead, so the streak isnt lost just because the user hasnt logged today yet
        }
        int streak = 0;
        while (hasCompletionOn(day)) { //keeps going as long as the habit was done on that day
            streak++; //adds one to the streak
            day = day.minusDays(1); //moves back one day and checks again https://www.w3schools.com/java/ref_date_localdate_minusdays.asp
        }
        return streak; //loop stops at the first day that was missed, so streak is the number of days in a row
    }

    //finds the longest run of days in a row
    public int getLongestStreak() {
        ArrayList<LocalDate> dates = getSortedDates(); //needs the dates in order so it can compare each one to the one before
        int longest = 0; //the longest streak found so far
        int current = 0; //the streak currently being counted
        for (int i = 0; i < dates.size(); i++) { //normal for loop instead of for each, because i is needed to get the previous date
            if (i > 0 && dates.get(i).equals(dates.get(i - 1).plusDays(1))) { //i > 0 because the first date has no date before it https://www.w3schools.com/java/ref_date_localdate_plusdays.asp
                current++; //this date follows straight on from the previous one
            } else {
                current = 1; //streak is broken, start counting again
            }
            if (current > longest) {
                longest = current; //if the current streak beats the longest one so far, it becomes the new longest
            }
        }
        return longest;
    }

    //percentage of days the habit was done since the first completion
    public double getCompletionRate() {
        LocalDate first = getFirstCompletionDate();
        if (first == null) {
            return 0; //no completions means 0%, also stops it trying to use a null date below
        }
        long days = ChronoUnit.DAYS.between(first, LocalDate.now()) + 1;
        //counts the days from the first completion up to today, + 1 so today is included (otherwise if the first completion was today it would be 0 days)
        //long is like int but can hold bigger numbers, its what ChronoUnit returns
        if (days < 1) {
            days = 1; //makes sure it never divides by 0
        }
        double rate = getTotalCompletions() * 100.0 / days; //completions divided by days, times 100 to make it a percentage. 100.0 instead of 100 so it does decimal division rather than whole number division
        if (rate > 100) {
            rate = 100; //caps it at 100% just in case
        }
        return rate;
    }

    //adds up the minutes from every completion
    public int getTotalMinutes() {
        int total = 0;
        for (Completion completion : completions) {
            total += completion.getDuration(); //+= adds the duration onto the running total
        }
        return total;
    }

    //average minutes, only counting sessions that were timed (duration more than 0)
    public double getAverageMinutes() {
        int timedSessions = 0; //counts how many completions actually had a time entered
        for (Completion completion : completions) {
            if (completion.getDuration() > 0) {
                timedSessions++;
            }
        }
        //only counts timed sessions, because if the untimed ones (0 minutes) were included it would drag the average down and not be accurate
        if (timedSessions == 0) {
            return 0; //stops it dividing by 0 if nothing was timed
        }
        return (double) getTotalMinutes() / timedSessions; //(double) turns the total into a decimal first so the answer keeps its decimal places instead of being rounded down
    }
    //https://www.geeksforgeeks.org/java/overriding-in-java/

    @Override //overrides the toString() method from the Object class (the superclass of every class in java), so a habit prints as something useful instead of something like "Habit@1b6d3586"
    public String toString() {
        return name + " - " + description; //e.g. "Reading - Read every day", used in main when printing the habits
    }
}
