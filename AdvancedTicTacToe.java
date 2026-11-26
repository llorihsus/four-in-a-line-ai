import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

class AdvancedTicTacToe {

    private static final char COMPUTER = 'X';
    private static final char HUMAN = 'O';
    private static final int WIN_SCORE = 1000000;
    private static final int[] WEIGHTS = {0, 1, 10, 100, 0}; // index = matching pieces in a window of 4 cells
    private static final Scanner SCANNER = new Scanner(System.in); // one shared scanner, never closed

    private char[][] board;
    private boolean gameDone;
    private int timeAllowed;
    private int firstMove;
    
    private long startTime;     // time when computer starts thinking
    private boolean timeOut;    // becomes true once time runs out
    private int lastBestScore;  // score of the move alphaBetaSearch picked
    private int completedDepth; // deepest search that finished

    public AdvancedTicTacToe(int firstMove, int timeAllowed) {
        board = new char[9][9];
        board[0][0] = ' ';
        for(int row = 1; row < board.length ; row++) {
            board[row][0] = (char) (65 + (row-1));
            for(int col = 1; col < board[0].length; col++) {
                board[0][col] = Character.forDigit(col, 10);
                board[row][col] = '-';
            }
        }

        gameDone = false;
        this.timeAllowed = timeAllowed;
        this.firstMove = firstMove;
    }
    public AdvancedTicTacToe(int firstMove) {
        this(firstMove, 5);
    }

    private void displayBoard(){
        for (char[] row : board) { // each row is a char[]
            for(char col : row) {       // each cell isa  char
                System.out.print(col + " ");
            }
            System.out.println();
        }
        System.out.println();
    }

    private boolean checkValidMove(char[] move) {

        if (move.length != 2) {
            System.err.println("Invalid input: the position must consist of only two characters.");
            System.out.println("1. The row position must be a letter A-H.");
            System.out.println("2. The column position must be a digit 1-8.");
            return false;
        }

        int row = move[0] - 'A' + 1;
        if (row < 1 || row > 8) {
            System.err.println("Invalid input: the row position must be a letter A-H.");
            return false;
        }

        int col = move[1] - '0';
        if (col < 1 || col > 8) {
            System.err.println("Invalid input: the coloumn position must be a digit 1-8.");
            return false;
        }

        if (board[row][col] != '-') {
            System.err.println("Invalid input: position on the board is occupied.");
            return false;
        }

        return true;
    }

    private boolean checkFourInALine(int row, int col){

        char symbol = board[row][col];
        int[][] directions = {{0, 1}, {1, 0}};  // horizontal, vertical

        for (int[] dir : directions) {
            int count = 1;  // the piece just placed

            // count matching pieces going forward
            int r = row + dir[0], c = col + dir[1];
            while (r >= 1 && r <= 8 && c >= 1 && c <= 8 && board[r][c] == symbol) {
                count++;
                r += dir[0];
                c += dir[1];
            }

            // count matching pieces going backward
            r = row - dir[0];
            c = col - dir[1];
            while (r >= 1 && r <= 8 && c >= 1 && c <= 8 && board[r][c] == symbol) {
                count++;
                r -= dir[0];
                c -= dir[1];
            }

            if (count >= 4) {
                return true;
            }
        }

        return false;
    }

    private void playersMove(){
        System.out.print("Choose your next move : ");
        String input = SCANNER.nextLine().trim().toUpperCase();
        System.out.println();
        char[] move = input.toCharArray();

        while (!checkValidMove(move)) {
            System.out.print("Please enter a valid move : ");
            input = SCANNER.nextLine().trim().toUpperCase();
            System.out.println();
            move = input.toCharArray();
        }
        
        int row = move[0] - 'A' + 1;
        int col = move[1] - '0';

        board[row][col] = HUMAN;

        displayBoard();

        if (checkFourInALine(row, col)) {
            System.out.println("You win!");
            gameDone = true;
        }
    }

    private void opponentsMove(){
        startTime = System.currentTimeMillis();
        timeOut = false;

        int[] move = iterativeDeepeningSearch();   // atleast 5 plies
        board[move[0]][move[1]] = COMPUTER;

        System.out.println(completedDepth);
        displayBoard();

        if (checkFourInALine(move[0], move[1])) {
            System.out.println("You lose!");
            gameDone = true;
        }
    }

    private int scoreWindow(char a, char b, char c, char d) {
        int computer = 0;
        int human = 0;

        for (char ch : new char[]{a, b, c, d}) {
            if (ch == COMPUTER) {
                computer++;
            } else if (ch == HUMAN) {
                human++;
            }
        }

        if (computer > 0 && human > 0) { // blocked window
            return 0;
        }
        if (computer > 0) {
            return WEIGHTS[computer];
        }
        if (human > 0) {
            return -WEIGHTS[human];
        }

        return 0;
    }

    private boolean outOfTime(){
        return System.currentTimeMillis() - startTime >= timeAllowed * 1000L - 100;
    }

    private List<int[]> generateMoves() {
        List<int[]> moves = new ArrayList<>();
        boolean boardEmpty = true;
        for (int row = 1; row <= 8; row++) {
            for (int col = 1; col <= 8; col++) {
                if (board[row][col] != '-'){
                    boardEmpty = false;
                    continue;
                }

                if (hasNeighbor(row, col, 2)) {
                    moves.add(new int[]{row, col});
                }
            }
        }

        if (boardEmpty) {
            moves.add(new int[]{4, 4});
        }
        moves.sort((a,b) -> distanceFromCenter(a) - distanceFromCenter(b));

        return moves;
    }

    private int distanceFromCenter(int[] move) {
        return Math.abs(2 * move[0] - 9 ) + Math.abs(2 * move[1] - 9);
    }

    private boolean hasNeighbor(int row, int col, int dist) {
        for (int check_row = Math.max(1, row - dist); check_row <= Math.min(8, row + dist); check_row++) {
            for (int check_col = Math.max(1, col - dist); check_col <= Math.min(8, col + dist); check_col++) {
                if (board[check_row][check_col] != '-') {
                    return true;
                }
            }
        }
        return false;
    }

    private int evaluate() {
        int score = 0;
        for (int row = 1; row <= 8; row++) {    // horizontal windows
            for (int col = 1; col <= 5; col++) {
                score += scoreWindow(board[row][col], board[row][col+1], board[row][col+2], board[row][col+3]);
            }
        }
        for (int col = 1; col <= 8; col++) {    // vertical windows
            for (int row = 1; row <= 5; row++) {
                score += scoreWindow(board[row][col], board[row+1][col], board[row+2][col], board[row+3][col]);
            }
        }
        return score;
    }

    // Computer's turn: wants the HIGHEST score
    private int maxValue(int alpha, int beta, int depth, int ply) {
        if (depth == 0 || outOfTime()) {
            if (outOfTime()) timeOut = true;
            return evaluate();
        }

        List<int[]> moves = generateMoves();
        if (moves.isEmpty()) return 0;

        int value = Integer.MIN_VALUE;
        for (int[] move: moves) {
            board[move[0]][move[1]] = COMPUTER;
            int score = checkFourInALine(move[0], move[1]) ? WIN_SCORE - ply : minValue(alpha, beta, depth - 1, ply + 1);
            board[move[0]][move[1]] = '-';

            value = Math.max(value, score);
            if (value >= beta) return value;
            alpha = Math.max(alpha, value);
            if (timeOut) break;
        }

        return value;
    }

    // Human's turn: wants the LOWEST score
    private int minValue(int alpha, int beta, int depth, int ply){
        if (depth == 0 || outOfTime()) {
            if (outOfTime()) timeOut = true;
            return evaluate();
        }

        List<int[]> moves = generateMoves();
        if (moves.isEmpty()) return 0;

        int value = Integer.MAX_VALUE;
        for (int[] move : moves) {
            board[move[0]][move[1]] = HUMAN;
            int score = checkFourInALine(move[0], move[1]) ? -(WIN_SCORE - ply) : maxValue(alpha, beta, depth - 1, ply + 1);
            board[move[0]][move[1]] = '-';

            value = Math.min(value, score);
            if ( value <= alpha ) return value;
            beta = Math.min(beta, value);
            if (timeOut) break;
        }

        return value;
    }

    private int[]  alphaBetaPruning(int maxDepth, int[] tryFirst) {
        List<int[]> moves = generateMoves();

        if (tryFirst != null) {     // last depth's
            moves.removeIf(move -> move[0] == tryFirst[0] && move[1] == tryFirst[1]);   // best move
            moves.add(0, tryFirst); // goes first
        }

        int[] bestMove = moves.get(0);  // fallback if time runs out at once
        int bestScore = Integer.MIN_VALUE;
        int alpha = Integer.MIN_VALUE, beta = Integer.MAX_VALUE;
        
        for (int[] move : moves) {

            board[move[0]][move[1]] = COMPUTER;
            int score = checkFourInALine(move[0], move[1]) ? WIN_SCORE : minValue(alpha, beta, maxDepth - 1 , 1);   // human replies next
            board[move[0]][move[1]] = '-';

            if (timeOut) break;     // half-searched move: ignore it
            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }

            alpha = Math.max(alpha, bestScore);
        }

        lastBestScore = bestScore;
        return bestMove;    // best solution found so dar
        
    }



    private int[] iterativeDeepeningSearch(){
        int[] bestMove = generateMoves().get(0);    // legal move, just in case
        completedDepth = 0;

        int emptySquares = 0;   // can't search deeper than this
        for (int row = 1; row <= 8; row++) {
            for (int col = 1; col <= 8; col++) {
                if (board[row][col] == '-') emptySquares++;
            }
        }

        for (int depth = 1; depth <= emptySquares; depth++) {
            int[] move = alphaBetaPruning(depth, bestMove);     // last best move goes first

            if (timeOut) break;     // didn't finish so throw it away
            bestMove = move;        // finished so keep its answer
            completedDepth = depth;

            long used = System.currentTimeMillis() - startTime;
            if (used > timeAllowed * 1000L / 4) break;  // next depth won't finish on time, stop right away

            if (lastBestScore >= WIN_SCORE - depth) break;  // forced win found: stop
        }

        return bestMove;
    }

    
    private void playGame() {
        displayBoard();
        outerLoop:
        if (firstMove == 1) {   // Human moves first
            while (!gameDone) {
                playersMove();
                if (gameDone) {
                    break outerLoop; // Exits entire loop immediately
                }
                opponentsMove();
            }
        } else {    // Computer moves first
            while (!gameDone) {
                opponentsMove();

                if (gameDone) {
                    break outerLoop; // Exits entire loop immediately
                }
                playersMove();
            }
        }
        System.out.println("Game Over!");
    }

    public static void main(String args[]) {
        System.out.print("Decide who will move first ([1] Player or [2] Opponent) : ");
        int firstMove = SCANNER.nextInt();
        System.out.println();

        System.out.print("How many seconds should the computer be allowed to think about its moves? : ");
        int timeAllowed = SCANNER.nextInt();
        SCANNER.nextLine();     // clear the leftover newline
        System.out.println();

        AdvancedTicTacToe board = new AdvancedTicTacToe(firstMove, timeAllowed);

        board.playGame();
    }
}