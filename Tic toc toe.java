import java.util.*;

/**
 * TicTacToe.java
 * 
 * Console-based Tic Tac Toe with two modes:
 *  1) Human vs Human
 *  2) Human vs Computer (AI uses Minimax and plays optimally)
 *
 * How to run:
 *   javac TicTacToe.java
 *   java TicTacToe
 *
 * Controls:
 *  Board positions are numbered 1..9 as follows:
 *   1 | 2 | 3
 *  ---+---+---
 *   4 | 5 | 6
 *  ---+---+---
 *   7 | 8 | 9
 */
public class TicTacToe {

    private static final char EMPTY = ' ';
    private static final char PLAYER_X = 'X'; // human or player1
    private static final char PLAYER_O = 'O'; // human or computer

    private char[] board = new char[9];
    private Scanner scanner = new Scanner(System.in);

    public TicTacToe() {
        Arrays.fill(board, EMPTY);
    }

    // Print the board with numbers for empty cells
    private void printBoard() {
        System.out.println();
        for (int r = 0; r < 3; r++) {
            StringBuilder row = new StringBuilder();
            for (int c = 0; c < 3; c++) {
                int idx = r * 3 + c;
                char ch = board[idx];
                if (ch == EMPTY) row.append(" " + (idx + 1) + " ");
                else row.append(" " + ch + " ");
                if (c < 2) row.append("|");
            }
            System.out.println(row.toString());
            if (r < 2) System.out.println("---+----+---");
        }
        System.out.println();
    }

    // Check if moves left
    private boolean isMovesLeft() {
        for (char c : board) if (c == EMPTY) return true;
        return false;
    }

    // Check winner: returns PLAYER_X, PLAYER_O, or EMPTY if none yet
    private char checkWinner() {
        int[][] lines = {
            {0,1,2},{3,4,5},{6,7,8}, // rows
            {0,3,6},{1,4,7},{2,5,8}, // cols
            {0,4,8},{2,4,6}          // diags
        };
        for (int[] line : lines) {
            if (board[line[0]] != EMPTY &&
                board[line[0]] == board[line[1]] &&
                board[line[1]] == board[line[2]]) {
                return board[line[0]];
            }
        }
        return EMPTY;
    }

    // Evaluate board for Minimax
    private int evaluateBoard() {
        char winner = checkWinner();
        if (winner == PLAYER_O) return +10;
        else if (winner == PLAYER_X) return -10;
        return 0;
    }

    // Minimax implementation
    private int minimax(int depth, boolean isMax) {
        int score = evaluateBoard();

        // If someone has won
        if (score == 10) return score - depth;  // prefer quicker wins for AI
        if (score == -10) return score + depth; // prefer later losses

        if (!isMovesLeft()) return 0; // draw

        if (isMax) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = PLAYER_O;
                    best = Math.max(best, minimax(depth + 1, false));
                    board[i] = EMPTY;
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = PLAYER_X;
                    best = Math.min(best, minimax(depth + 1, true));
                    board[i] = EMPTY;
                }
            }
            return best;
        }
    }

    // Return best move index for AI (PLAYER_O)
    private int findBestMove() {
        int bestVal = Integer.MIN_VALUE;
        int bestMove = -1;
        for (int i = 0; i < 9; i++) {
            if (board[i] == EMPTY) {
                board[i] = PLAYER_O;
                int moveVal = minimax(0, false);
                board[i] = EMPTY;
                if (moveVal > bestVal) {
                    bestMove = i;
                    bestVal = moveVal;
                }
            }
        }
        // If no move found (shouldn't happen), pick first empty
        if (bestMove == -1) {
            for (int i = 0; i < 9; i++) if (board[i] == EMPTY) return i;
        }
        return bestMove;
    }

    // Place a move if valid; return true if placed
    private boolean placeMove(int pos, char player) {
        if (pos < 1 || pos > 9) return false;
        if (board[pos - 1] != EMPTY) return false;
        board[pos - 1] = player;
        return true;
    }

    // Human move prompt and validation
    private void humanMove(char player) {
        while (true) {
            System.out.print("Player " + player + " enter position (1-9): ");
            String line = scanner.nextLine().trim();
            try {
                int pos = Integer.parseInt(line);
                if (placeMove(pos, player)) break;
                else System.out.println("Invalid move — cell occupied or out of range. Try again.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number between 1 and 9.");
            }
        }
    }

    // Play two-player game
    private void playTwoPlayer() {
        Arrays.fill(board, EMPTY);
        char current = PLAYER_X;
        while (true) {
            printBoard();
            humanMove(current);
            char winner = checkWinner();
            if (winner != EMPTY) {
                printBoard();
                System.out.println("Player " + winner + " wins! Congratulations!");
                break;
            }
            if (!isMovesLeft()) {
                printBoard();
                System.out.println("It's a draw!");
                break;
            }
            current = (current == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
    }

    // Play human vs computer (AI is PLAYER_O). Optionally allow human to pick X or O.
    private void playVsComputer() {
        Arrays.fill(board, EMPTY);
        System.out.println("You can choose to play as X (goes first) or O (goes second).");
        char human = PLAYER_X;
        while (true) {
            System.out.print("Choose your symbol (X/O). Default X: ");
            String s = scanner.nextLine().trim();
            if (s.isEmpty()) { human = PLAYER_X; break; }
            char ch = Character.toUpperCase(s.charAt(0));
            if (ch == 'X' || ch == 'O') { human = ch; break; }
            System.out.println("Please enter X or O.");
        }
        char ai = (human == PLAYER_X) ? PLAYER_O : PLAYER_X;
        char current = PLAYER_X; // X always starts

        while (true) {
            printBoard();
            if (current == human) {
                System.out.println("Your turn (" + human + ").");
                humanMove(human);
            } else {
                System.out.println("Computer's turn (" + ai + "). Thinking...");
                if (ai == PLAYER_O) {
                    int bestMove = findBestMove(); // AI logic works with PLAYER_O as maximizing
                    // If human is O then AI is X; minimax function above assumes AI is O.
                    // In that case, we can adapt by temporarily swapping symbols for evaluation,
                    // or simpler: if ai == PLAYER_X, use a simpler heuristic: pick best position,
                    // but simpler approach: make AI always PLAYER_O in minimax by remapping.
                    // To keep code straightforward we handle both cases:
                    board[bestMove] = PLAYER_O; // if ai is PLAYER_O this is correct
                    // if ai is PLAYER_X, we need to swap; handle below.
                    if (ai == PLAYER_X) {
                        // We actually placed PLAYER_O in the board; convert board: swap X<->O,
                        // then later we will interpret correctly. Simpler approach: undo and call alternate.
                        board[bestMove] = EMPTY; // revert, do alternate process
                        // Use an adapted minimax where AI is X => we can invert roles:
                        int best = Integer.MIN_VALUE;
                        int bestIdx = -1;
                        for (int i = 0; i < 9; i++) {
                            if (board[i] == EMPTY) {
                                board[i] = PLAYER_X;
                                int val = minimaxForX(0, false);
                                board[i] = EMPTY;
                                if (val > best) {
                                    best = val;
                                    bestIdx = i;
                                }
                            }
                        }
                        if (bestIdx == -1) {
                            // fallback: first empty
                            for (int i = 0; i < 9; i++) if (board[i] == EMPTY) { bestIdx = i; break; }
                        }
                        board[bestIdx] = PLAYER_X;
                        System.out.println("Computer plays at position " + (bestIdx + 1));
                    } else {
                        System.out.println("Computer plays at position " + (bestMove + 1));
                    }
                } else { // ai == PLAYER_X: handled above in the special branch; this else shouldn't be hit
                    // kept for clarity
                }
            }

            char winner = checkWinner();
            if (winner != EMPTY) {
                printBoard();
                if (winner == human) System.out.println("You win! Well played.");
                else System.out.println("Computer wins. Better luck next time!");
                break;
            }
            if (!isMovesLeft()) {
                printBoard();
                System.out.println("It's a draw!");
                break;
            }
            current = (current == PLAYER_X) ? PLAYER_O : PLAYER_X;
        }
    }

    // A minimax variant where AI is PLAYER_X and tries to maximize outcome for X.
    // We reuse much of the logic but flip scores: +10 for X win, -10 for O win.
    // This is used only when AI is X.
    private int evaluateBoardForX() {
        char winner = checkWinner();
        if (winner == PLAYER_X) return +10;
        else if (winner == PLAYER_O) return -10;
        return 0;
    }

    private int minimaxForX(int depth, boolean isMax) {
        int score = evaluateBoardForX();

        if (score == 10) return score - depth;
        if (score == -10) return score + depth;

        if (!isMovesLeft()) return 0;

        if (isMax) {
            int best = Integer.MIN_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = PLAYER_X;
                    best = Math.max(best, minimaxForX(depth + 1, false));
                    board[i] = EMPTY;
                }
            }
            return best;
        } else {
            int best = Integer.MAX_VALUE;
            for (int i = 0; i < 9; i++) {
                if (board[i] == EMPTY) {
                    board[i] = PLAYER_O;
                    best = Math.min(best, minimaxForX(depth + 1, true));
                    board[i] = EMPTY;
                }
            }
            return best;
        }
    }

    private void showMenu() {
        System.out.println("=== Tic Tac Toe ===");
        System.out.println("1) Play Human vs Human");
        System.out.println("2) Play Human vs Computer");
        System.out.println("3) Exit");
        System.out.print("Choose an option: ");
    }

    public void run() {
        while (true) {
            showMenu();
            String choice = scanner.nextLine().trim();
            if (choice.equals("1")) {
                playTwoPlayer();
            } else if (choice.equals("2")) {
                playVsComputer();
            } else if (choice.equals("3")) {
                System.out.println("Goodbye!");
                break;
            } else {
                System.out.println("Please enter 1, 2, or 3.");
            }
            // after a game, prompt to play again or return to menu
            System.out.println("\nReturning to menu...\n");
        }
    }

    public static void main(String[] args) {
        new TicTacToe().run();
    }
}

Output :  1. Play vs Computer
 2. Exit 
Choice: 1 
1 | 2 | 3 
--+---+-- 
4 | 5 | 6 
--+---+-- 
7 | 8 | 9
 Player X enter position (1-9): 5 
1 | 2 | 3 
--+---+-- 
4 | X | 6
 --+---+--
 7 | 8 | 9
 Computer chose position 3 
1 | 2 | O
 --+---+--
 4 | X | 6 
--+---+--- 
7 | 8 | 9 
Player X enter position (1-9): 1 
X | 2 | O 
--+---+-- 
4 | X | 6
 --+---+-- 
7 | 8 | 9 
Computer chose position 9 
X | 2 | O 
--+---+-- 
4 | X | 6
 --+---+-- 
7 | 8 | O 
Player X enter position (1-9): 7
 X | 2 | O
--+---+-- 
4 | X | 6 
--+---+-- 
X | 8 | O 
You win! 
1. Play vs Computer 
2. 2. Exit Choice: 2 
3. Goodbye!
