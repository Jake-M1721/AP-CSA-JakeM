
import java.util.ArrayList;
import java.util.Scanner;

public class Minesweeper {

    public static void main(String[] args) {
        Game game = new Game();
        game.startGame();
    }
}

class Game {
    private Board board;
    private Scanner input;

    public Game() {
        board = new Board();
        input = new Scanner(System.in);
    }

    public void startGame() {

        boolean gameOver = false;

        System.out.println("MINESWEEPER");
        System.out.println("Rules: In the 64 squares, represented by #, there are 10 mines.");
        System.out.println("You can use a turn to reveal and square, and it will disappear if there is no mine in it, and neighboring squares with no mines in the vicinity will also disappear.");
        System.out.println("If a revealed square has neighboring mines, it will display a number equal to the number of mines that border it.");
        System.out.println("Your goal is to use those numbers to find out where the mines are and flag them");
        System.out.println("You lose if you reveal a mine, and you win if you flag all the mines");
        System.out.println();
        System.out.println("Enter R followed by a coordinate to reveal.");
        System.out.println("Enter F followed by a coordinate to flag/unflag.");
        System.out.println("Example: R B4 or F C6");
        
        System.out.println();
        board.displayBoard();

        while (gameOver == false) {

            String command = getPlayerInput();

            if (processCommand(command) == false) {
                gameOver = true;
                System.out.println("GAME OVER!");
                board.revealAllMines();
                board.displayBoard();
            }
            else if (board.checkWin()) {
                gameOver = true;
                System.out.println("Congratulations! You won!");
                board.displayBoard();
            }
        }

        input.close();
    }

    public String getPlayerInput() {

        System.out.print("Enter command: ");

        String command = input.nextLine();

        return command;
    }

    public boolean processCommand(String command) {

        command = command.trim();
        command = command.toUpperCase();

        if (command.length() != 4 || command.charAt(1) != ' ') {
            System.out.println("Invalid command. Try again.");
            return true;
        }

        char action = command.charAt(0);
        char columnLetter = command.charAt(2);
        char rowNumber = command.charAt(3);

        if (columnLetter < 'A' || columnLetter > 'H' ||
            rowNumber < '1' || rowNumber > '8') {

            System.out.println("Invalid coordinate. Try again.");
            return true;
        }

        int col = columnLetter - 'A';
        int row = rowNumber - '1';

        if (action == 'R') {

            boolean safe = board.revealCell(row, col);

            if (safe == false) {
                System.out.println("You hit a mine!");
                return false;
            }
        }
        else if (action == 'F') {

            board.flagCell(row, col);
        }
        else {
            System.out.println("Invalid action. Enter R or F.");
            return true;
        }

        board.displayBoard();

        return true;
    }
}

class Board {

    private final int ROWS = 8;
    private final int COLUMNS = 8;

    private ArrayList<Cell> cells;

    public Board() {

        cells = new ArrayList<Cell>();

        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLUMNS; j++) {

                Cell newCell = new Cell(i, j);
                cells.add(newCell);
            }
        }

        placeMines();
        calculateAdjacentMines();
    }

    public void displayBoard() {

        // Print column letters
        System.out.print("  ");

        for (int col = 0; col < COLUMNS; col++) {
            System.out.print((char)('A' + col) + " ");
        }

        System.out.println();

        // Print rows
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

    public void revealAllMines() {

        for (int i = 0; i < cells.size(); i++) {

            Cell currentCell = cells.get(i);

            if (currentCell.getHasMine()) {
                currentCell.reveal();
            }
        }
    }
}

class Cell {

    private boolean hasMine;
    private boolean isRevealed;
    private boolean isFlagged;

    private int adjacentMines;

    private int row;
    private int col;

    public Cell(int row, int col) {

        this.row = row;
        this.col = col;

        hasMine = false;
        isRevealed = false;
        isFlagged = false;

        adjacentMines = 0;
    }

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
