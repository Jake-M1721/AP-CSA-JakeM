package minesweeper;

import java.util.ArrayList;
import java.util.Scanner;

public class Minesweeper {

    public static void main(String[] args) {
        //creates game object and uses the method to start the game
        Game game = new Game();
        game.startGame();
    }
}

class Game {
    //private instance variables for board and user input
    private Board board;
    private Scanner input;

    public Game() {
        board = new Board();
        input = new Scanner(System.in);
    }

    public void startGame() {
        
        //gameOver starts at false
        boolean gameOver = false;
        
        //tells the user the name of the game, the goal, and directions
        System.out.println("MINESWEEPER");
        System.out.println("Rules: In the 64 squares, represented by #, there are 10 mines.");
        System.out.println("You can use a turn to reveal a square, and it will disappear if there is no mine in it, and neighboring squares with no mines in the vicinity will also disappear.");
        System.out.println("If a revealed square has neighboring mines, it will display a number equal to the number of mines that border it.");
        System.out.println("Your goal is to use those numbers to find out where the mines are and flag them");
        System.out.println("You lose if you reveal a mine, and you win if you flag all the mines");
        System.out.println();
        System.out.println("Enter R followed by a coordinate to reveal.");
        System.out.println("Enter F followed by a coordinate to flag/unflag.");
        System.out.println("Example: R B4 or F C6");
        
        System.out.println();
        
        //method to display board
        board.displayBoard();

        //loop to repeatedly process user command while gameOver is false
        while (gameOver == false) {

            //enters the input text into the variable for player's command
            String command = getPlayerInput();

            //if processCommand returns false(because player has revealed a mine) than gameOver becomes true
            if (processCommand(command) == false) {
                gameOver = true;
                System.out.println("GAME OVER!");
                board.revealAllMines();
                board.displayBoard();
            }
            //checks if board has all ten mines flagged correctly
            else if (board.checkWin()) {
                gameOver = true;
                System.out.println("Congratulations! You won!");
                board.displayBoard();
            }
        }

        input.close();
    }
    
    //this is the String method that accepts user's input and stores it in command variable
    public String getPlayerInput() {

        System.out.print("Enter command: ");

        String command = input.nextLine();

        return command;
    }

    // this method processes what the user inputs and makes sure that it is formatted correctly and makes sense
    public boolean processCommand(String command) {

        //command.trim removes any extra spaces that would interfere with processing
        command = command.trim();
        //makes sure the input is always all upper case
        command = command.toUpperCase();

        //tells the user their input is invalid if its the wrong length or missing a space
        if (command.length() != 4 || command.charAt(1) != ' ') {
            System.out.println("Invalid command. Try again.");
            return true;
        }

        //this part breaks down the command into the action (reveal or flag) and the cordinate column and row number
        char action = command.charAt(0);
        char columnLetter = command.charAt(2);
        char rowNumber = command.charAt(3);

        //makes sure the letter put in is A-H and nothing else, and the number is 1-8
        if (columnLetter < 'A' || columnLetter > 'H' ||
            rowNumber < '1' || rowNumber > '8') {

            System.out.println("Invalid coordinate. Try again.");
            return true;
        }

        int col = columnLetter - 'A';
        int row = rowNumber - '1';

        //if the user wants to reveal a square, this if statement checks if it is safe or has a mine
        if (action == 'R') {

            boolean safe = board.revealCell(row, col);

            if (safe == false) {
                System.out.println("You hit a mine!");
                return false;
            }
        }
        //flags the cell if the user requests it to be flagged
        else if (action == 'F') {

            board.flagCell(row, col);
        }
        //any other letter should not work
        else {
            System.out.println("Invalid action. Enter R or F.");
            return true;
        }

        board.displayBoard();

        return true;
    }
}

class Board {

    //ints for number of rows and columns, private because of encapsulation
    private final int ROWS = 8;
    private final int COLUMNS = 8;

    //array list for cells
    private ArrayList<Cell> cells;

    //constructor for board that creates an array list using for loops for all the rows and columns
    public Board() {

        cells = new ArrayList<Cell>();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {

                Cell newCell = new Cell(i, j);
                cells.add(newCell);
            }
        }
        //method to place mines and calculate how many neighboring mines for each square   
        placeMines();
        calculateAdjacentMines();
    }

    //method for displaying the board, void because it doesn't need to return anything
    public void displayBoard() {

        // Print column letters labeled correctly
        System.out.print("  ");

        for (int col = 0; col < COLUMNS; col++) {
            System.out.print((char)('A' + col) + " ");
        }

        System.out.println();

        // For loops for printing labeled rows
        for (int row = 0; row < ROWS; row++) {

            System.out.print((row + 1) + " ");

            for (int col = 0; col < COLUMNS; col++) {

                int index = row * COLUMNS + col;
                Cell currentCell = cells.get(index);

                if (currentCell.getIsFlagged()) {
                    System.out.print("F ");
                }
                else if (currentCell.getIsRevealed()) {

                    if (currentCell.getHasMine()) {
                        System.out.print("M ");
                    }
                    else if (currentCell.getAdjacentMines() == 0) {
                        System.out.print("  ");
                    }
                    else {
                        System.out.print(currentCell.getAdjacentMines() + " ");
                    }
                }
                else {
                    System.out.print("# ");
                }
            }

            System.out.println();
        }
    }
    //method for placing ten mines at random locations in the board
    public void placeMines() {

        int minesPlaced = 0;

        while (minesPlaced < 10) {

            int randomIndex = (int)(Math.random() * cells.size());

            Cell currentCell = cells.get(randomIndex);

            if (currentCell.getHasMine() == false) {
                currentCell.setMine();
                minesPlaced++;
            }
        }
    }

    //this method uses for loops to find how many mines border any given square
    public void calculateAdjacentMines() {

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLUMNS; col++) {

                int mineCount = 0;

                // Check all neighboring positions
                for (int r = row - 1; r <= row + 1; r++) {

                    for (int c = col - 1; c <= col + 1; c++) {

                        // Make sure the position is inside the board
                        if (r >= 0 && r < ROWS &&
                            c >= 0 && c < COLUMNS) {

                            int index = r * COLUMNS + c;
                            //uses array list, locations defined by above equation
                            if (cells.get(index).getHasMine()) {
                                mineCount++;
                            }
                        }
                    }
                }

                // Don't count the current cell itself
                int currentIndex = row * COLUMNS + col;

                if (cells.get(currentIndex).getHasMine()) {
                    mineCount--;
                }

                cells.get(currentIndex).setAdjacentMines(mineCount);
            }
        }
    }
    //method to check if the player has won(all 10 mines flagged), boolean because it returns a true or flase value
    public boolean checkWin() {

        int flaggedCount = 0;

        for (int i = 0; i < cells.size(); i++) {

            Cell currentCell = cells.get(i);

            if (currentCell.getIsFlagged()) {

                flaggedCount++;

                if (currentCell.getHasMine() == false) {
                    return false;
                }
            }
        }

        return flaggedCount == 10;
    }
    //method to reveal a hidden cell, the input is the user's requested coordinate
    public boolean revealCell(int row, int col) {

        int index = row * COLUMNS + col;
        Cell currentCell = cells.get(index);

        // Don't reveal a cell that is already revealed or flagged
        if (currentCell.getIsRevealed() || currentCell.getIsFlagged()) {
            return true;
        }

        currentCell.reveal();

        // Check whether the player hit a mine
        if (currentCell.getHasMine()) {
            return false;
        }

        // Automatically reveal neighboring cells if this cell is empty
        if (currentCell.getAdjacentMines() == 0) {
            expandEmptyArea(currentCell);
        }

        return true;
    }
    //this method makes sure that cells without adjacent mines are revealed as well if a square is revealed next to them
    public void expandEmptyArea(Cell startingCell) {

        ArrayList<Cell> pendingCells = new ArrayList<Cell>();

        pendingCells.add(startingCell);

        while (pendingCells.size() > 0) {

            Cell currentCell = pendingCells.get(0);
            pendingCells.remove(0);

            int row = currentCell.getRow();
            int col = currentCell.getCol();

            // Check all neighboring positions
            for (int r = row - 1; r <= row + 1; r++) {

                for (int c = col - 1; c <= col + 1; c++) {

                    // Make sure the position is inside the board
                    if (r >= 0 && r < ROWS &&
                        c >= 0 && c < COLUMNS) {

                        // Don't check the current cell itself
                        if (r != row || c != col) {

                            int index = r * COLUMNS + c;
                            Cell neighbor = cells.get(index);

                            // Don't reveal flagged or already revealed cells
                            if (neighbor.getIsRevealed() == false &&
                                neighbor.getIsFlagged() == false) {

                                // Never automatically reveal a mine
                                if (neighbor.getHasMine() == false) {

                                    neighbor.reveal();

                                    // Continue expanding if the neighbor is empty
                                    if (neighbor.getAdjacentMines() == 0) {
                                        pendingCells.add(neighbor);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    //method to flag cells, input is the user's chosen coordinate
    public void flagCell(int row, int col) {

        int index = row * COLUMNS + col;
        Cell currentCell = cells.get(index);

        // Don't flag a cell that has already been revealed
        if (currentCell.getIsRevealed()) {
            return;
        }

        // Toggle the flag
        if (currentCell.getIsFlagged()) {
            currentCell.setFlagged(false);
        }
        else {
            currentCell.setFlagged(true);
        }
    }
    //this method activates if the user looses, revealing the location of all mines on the board
    public void revealAllMines() {

        for (int i = 0; i < cells.size(); i++) {

            Cell currentCell = cells.get(i);

            if (currentCell.getHasMine()) {
                currentCell.reveal();
            }
        }
    }
}
//class for defining the 64 cell objects in the board
class Cell {
    //defines all the variables that apply to each cell
    private boolean hasMine;
    private boolean isRevealed;
    private boolean isFlagged;

    private int adjacentMines;

    private int row;
    private int col;

    //constructor for cells
    public Cell(int row, int col) {

        this.row = row;
        this.col = col;

        hasMine = false;
        isRevealed = false;
        isFlagged = false;

        adjacentMines = 0;
    }
//getters and setters for each of the cell's private variables
    public void setMine() {
        hasMine = true;
    }

    public boolean getHasMine() {
        return hasMine;
    }

    public void setAdjacentMines(int count) {
        adjacentMines = count;
    }

    public int getAdjacentMines() {
        return adjacentMines;
    }

    public void reveal() {
        isRevealed = true;
    }

    public boolean getIsRevealed() {
        return isRevealed;
    }

    public void setFlagged(boolean flagged) {
        isFlagged = flagged;
    }

    public boolean getIsFlagged() {
        return isFlagged;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }
}


