import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * PROJECT: Simple Rock Paper Scissors Game
 * DESCRIPTION: A robust, modular, and object-oriented implementation covering all CO requirements.
 * FEATURES: OOP Design (CO5), Matrix Logic (CO2), Advanced AI Pattern Recognition (CO3),
 * Robust Exception Handling (CO6), and File Persistence (CO6).
 */

// ==========================================
// [CO5] ABSTRACTION & INTERFACES
// Defines the contract for any player (Human or AI).
// ==========================================
interface IGameEntity {
    String getName();
    int getMove(); 
}

// ==========================================
// [CO4] & [CO5] INHERITANCE & ENCAPSULATION
// Abstract class holding shared state (Score, Name, History).
// ==========================================
abstract class Player implements IGameEntity {
    protected String name;
    protected int score;
    
    // [CO6] COLLECTIONS & GENERICS: Explicitly using generics for move history
    protected List<Integer> moveHistory; 

    public Player(String name) {
        this.name = name;
        this.score = 0;
        this.moveHistory = new ArrayList<Integer>(); // Explicit use of Generics
    }

    // [CO4] Encapsulated Accessors/Mutators
    public int getScore() { return score; }
    public void incrementScore() { this.score++; }
    
    @Override
    public String getName() { return name; }

    // Abstract method: Child classes MUST define how they pick a move
    public abstract int getMove();
}

// ==========================================
// [CO1] & [CO4] CONCRETE CLASS: HUMAN PLAYER
// Handles user input and implements CO6 Exception Handling.
// ==========================================
class HumanPlayer extends Player {
    private Scanner scanner;

    public HumanPlayer(String name) {
        super(name);
        this.scanner = new Scanner(System.in); 
    }

    @Override
    public int getMove() {
        int choice = -1;
        boolean valid = false;

        // [CO6] EXCEPTION HANDLING (Robustness)
        while (!valid) {
            try {
                System.out.print(name + ", enter move (1.Rock, 2.Paper, 3.Scissors): ");
                choice = scanner.nextInt();
                
                if (choice >= 1 && choice <= 3) {
                    valid = true;
                } else {
                    System.out.println(">> 🛑 Invalid Input! Please enter 1, 2, or 3 only.");
                }
            } catch (InputMismatchException e) {
                System.out.println(">> ❌ Error: Input must be a valid number (1-3)! Try again.");
                scanner.next(); // Clear the invalid input from the buffer
            }
        }
        
        // Convert 1-3 to 0-2 index for Array processing (CO2)
        int adjustedMove = choice - 1;
        moveHistory.add(adjustedMove);
        return adjustedMove;
    }
}

// ==========================================
// [CO3] ADVANCED LOGIC: "BALANCED" AI
// Implements Pattern Recognition logic for a challenging opponent.
// ==========================================
class ComputerPlayer extends Player {
    private Random random;
    private Player opponent; 

    public ComputerPlayer(Player opponent) {
        super("Computer");
        this.random = new Random();
        this.opponent = opponent;
    }

    @Override
    public int getMove() {
        // [CO3] PATTERN RECOGNITION STRATEGY
        // Logic: If user played the SAME move 3 times in a row, counter it.
        
        int historySize = opponent.moveHistory.size();
        
        if (historySize >= 3) {
            int last = opponent.moveHistory.get(historySize - 1);
            int secondLast = opponent.moveHistory.get(historySize - 2);
            int thirdLast = opponent.moveHistory.get(historySize - 3);

            // Check for pattern: Repetition
            if (last == secondLast && secondLast == thirdLast) {
                System.out.println(">> 🧠 Computer detects pattern: Countering " + getMoveName(last) + ".");
                // Formula to counter: (Opponent's Move + 1) % 3
                return (last + 1) % 3;
            }
        }

        // Default: Pure Randomness (Fair Chance)
        return random.nextInt(3); 
    }

    // Helper method for the AI's feedback message
    private String getMoveName(int index) {
        String[] MOVES = {"Rock", "Paper", "Scissors"};
        return MOVES[index];
    }
}

// ==========================================
// MAIN CLASS containing Game Engine
// ==========================================
public class SimpleRockPaperScissorsGame {
    
    // [CO2] ARRAYS: Storing Move Names
    private static final String[] MOVES = {"Rock", "Paper", "Scissors"};
    
    // [CO2] 2D MATRIX FOR LOGIC OPTIMIZATION
    // Value: 0 = Tie, 1 = Player Wins, 2 = Computer Wins
    private static final int[][] RESULT_MATRIX = {
        /* P1 vs P2:   R  | P  | S  */
        /* Rock (0) */ {0, 2, 1}, 
        /* Paper (1)*/ {1, 0, 2}, 
        /* Scissors (2)*/ {2, 1, 0}
    };

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("==========================================");
        System.out.println("      SIMPLE ROCK PAPER SCISSORS GAME       ");
        System.out.println("==========================================");
        
        System.out.print("Enter Player Name: ");
        String name = scanner.nextLine();
        
        // [CO5] POLYMORPHISM
        Player p1 = new HumanPlayer(name);
        Player p2 = new ComputerPlayer(p1); 

        boolean playing = true;
        int round = 1; 

        // [CO1] ITERATIVE STATEMENT (Game Loop)
        while (playing) {
            System.out.println("\n--- 💡 ROUND " + round + " --------------------");
            
            int p1Move = p1.getMove(); 
            int p2Move = p2.getMove(); 
            
            System.out.println("\nRESULTS:");
            System.out.println("   " + p1.getName() + " played: " + MOVES[p1Move]);
            System.out.println("   " + p2.getName() + " played: " + MOVES[p2Move]);
            
            int result = RESULT_MATRIX[p1Move][p2Move];
            
            if (result == 0) {
                System.out.println(">> 🤝 It's a TIE!");
            } else if (result == 1) {
                System.out.println(">> 🎉 " + p1.getName() + " WINS this round!");
                p1.incrementScore();
            } else { 
                System.out.println(">> 💻 Computer WINS this round!");
                p2.incrementScore();
            }

            System.out.println("\n--- Current Score: " + p1.getName() + " " + p1.getScore() + " | " + p2.getName() + " " + p2.getScore() + " ---");
            
            // FIX: Robust Input Validation for 'Play Again'
            boolean validDecision = false;
            while (!validDecision) {
                System.out.print("\nPlay another round? (y/n): ");
                String ans = scanner.next();

                if (ans.equalsIgnoreCase("n")) {
                    playing = false;
                    validDecision = true;
                } else if (ans.equalsIgnoreCase("y")) {
                    validDecision = true; 
                } else {
                    System.out.println(">> 🚫 Invalid Choice! Please enter 'y' to continue or 'n' to quit.");
                }
            }
            round++;
        }

        // FIX: Pass the 'round' variable to the stats method to resolve the error
        displayFinalStats(p1, p2, round); 
        
        // [CO6] FILE I/O: Save Results
        saveGameLog(p1, p2);
        
        scanner.close();
        System.out.println("\nGame session ended. Thank you for playing!");
    }

    // [CO4] MODULAR METHOD for Final Statistics Display
    // The totalRounds parameter fixes the "cannot find symbol" error.
    private static void displayFinalStats(Player p1, Player p2, int totalRounds) {
        System.out.println("\n==========================================");
        System.out.println("          🏁 FINAL GAME SUMMARY 🏁        ");
        System.out.println("==========================================");
        
        // Calculate rounds played (since 'round' increments at the end)
        int roundsPlayed = totalRounds - 1; 
        
        System.out.println("Total Rounds Played: " + roundsPlayed);
        System.out.println("--- Final Scores ---");
        System.out.println("Player (" + p1.getName() + "): " + p1.getScore() + " Wins");
        System.out.println("Computer: " + p2.getScore() + " Wins");
        
        if (p1.getScore() > p2.getScore())  
            System.out.println("\n🥇 OVERALL WINNER: " + p1.getName() + "!");
        else if (p2.getScore() > p1.getScore())  
            System.out.println("\n🥇 OVERALL WINNER: Computer!");
        else  
            System.out.println("\nRESULT: It's an overall DRAW!");
        System.out.println("==========================================");
    }

    // [CO6] FILE HANDLING: Writing to text file
    private static void saveGameLog(Player p1, Player p2) {
        try {
            File file = new File("game_log.txt");
            FileWriter fw = new FileWriter(file, true); // true = append mode
            PrintWriter pw = new PrintWriter(fw);
            
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");  
            LocalDateTime now = LocalDateTime.now();  
            
            String winner = (p1.getScore() > p2.getScore()) ? p1.getName() : 
                            (p2.getScore() > p1.getScore()) ? "Computer" : "Draw";
            
            pw.println("------------------------------------------");
            pw.println("Date/Time: [" + dtf.format(now) + "]");
            pw.println("Summary: " + p1.getName() + " (" + p1.getScore() + ") vs Computer (" + p2.getScore() + ")");
            pw.println("Winner: " + winner);
            
            pw.close();
            System.out.println("✅ Game Log saved to 'game_log.txt'");
        } catch (IOException e) {
            System.out.println("❌ Error saving file: " + e.getMessage());
        }
    }
}