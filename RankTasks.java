package ranktasks;

import java.util.*;


// Driver class to create, sort, and display tasks
public class RankTasks {
    public static void main(String[] args) {
        // Creates and populate the to-do list
        ArrayList<Task> toDoList = new ArrayList<>();
            toDoList.add(new Task("Buy groceries", 2, 1));
            toDoList.add(new Task("Finish Java assignment", 1, 5));
            toDoList.add(new Task("Reply to emails", 1, 2));
            toDoList.add(new Task("Clean room", 3, 2));
            toDoList.add(new Task("Study for midterm", 1, 4));
            toDoList.add(new Task("Pay utility bill", 2, 1));

        // Display tasks before sorting
        System.out.println("Unsorted To-Do List");
        for (int i = 0; i < toDoList.size(); i++ ) {
            System.out.println(toDoList.get(i));
        }

        // Rank tasks using Task.compareTo()
        Collections.sort(toDoList);

        // Display ranked tasks
        System.out.println("Ranked To-Do List (by Priority, then Complexity)");
        for (int i = 0; i < toDoList.size(); i++) {
            System.out.println((i + 1) + ". " + toDoList.get(i));
        }
    }
}
// Represents a to-do item with priority, complexity, and natural ordering
class Task implements Priority, Complexity, Comparable<Task> {
    private String name;
    private int priority;
    private int complexity;

    // Initializes a task with a name, priority, and complexity
    public Task(String name, int priority, int complexity) {
        this.name = name;
        this.priority = priority;
        this.complexity = complexity;
    }

    public String getName() {
        return name;
    }

    @Override
    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    @Override
    public void setComplexity(int level) {
        this.complexity = level;
    }

    @Override
    public int getComplexity() {
        return complexity;
    }

    // Sorts by priority first, then by complexity (ascending)
    @Override
    public int compareTo(Task other) {
        if (this.priority != other.priority) {
            return Integer.compare(this.priority, other.priority);
        }
        return Integer.compare(this.complexity, other.complexity);
    }

    // Formats task details into aligned columns
    @Override
    public String toString() {
        return String.format("%-25s | Priority: %d | Complexity: %d", name, priority, complexity);
    }
}


// Defines numeric priority behavior
interface Priority {
    void setPriority(int priority);
    int getPriority();
}

// Defines numeric complexity behavior
interface Complexity {
    void setComplexity(int level);
    int getComplexity();
}