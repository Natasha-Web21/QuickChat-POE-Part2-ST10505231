import java.util.ArrayList;
import java.util.Scanner;

/* QuickChat - P2: Sending message with; loops, string, numeric menus, message hashing*/

public class QuickChat {
    static ArrayList<String[]> sentMessages  = new ArrayList<>();
    static ArrayList<String[]> storedMessages = new ArrayList<>();
    static int messageCounter = 0;  //tracks how many messages sent in this session
    static int messageIDCounter = 0;  //auto incrementing message ID

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Step 1 Login

        System.out.println("=== Welcome to QuickChat ===");
        System.out.print("Enter username:  ");
        String username = scanner.nextLine();
        System.out.print("Enter password:  ");
        String password = scanner.nextLine();

        //Login validation
        boolean loggedIn = login(username, password);
        if (!loggedIn) {
            System.out.print("Login failed. Exiting.");
            return;

        }

        //Step 2 Welcome message
        System.out.println("\nWelcome to QuickChat. ");

        //Step 3 How many messages?
        int maxMessages = 0;
        while (true) {
            System.out.print("How many messages do you wish to send this session? ");
            String input = scanner.nextLine().trim();
            if (input.matches("\\d+") && Integer.parseInt(input) > 0) {
                maxMessages = Integer.parseInt(input);
                break;
            }
            System.out.println("Please enter a valid positive number . ");
        }

        //Step 4 Main menu loop
        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1) Send Message");
            System.out.println("2) Show recently send messages");
            System.out.println("3) Quit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    //Check if the user has used uo their allowed messages
                    if (messageCounter >= maxMessages) {
                        System.out.println("You have reached your message limit (" + maxMessages + ").");
                    } else {
                        sendMessage(scanner, maxMessages);
                    }
                    break;

                case "2":
                    System.out.println("Coming Soon.");
                    break;

                case "3":
                    running = false;
                    break;

                default:
                    System.out.println("Invalid options. Please choose 1, 2, or 3.");
            }
        }

        //Step 5 Session summary
        System.out.println("\n=== Session Summary ===");
        System.out.println("Total messages sent: " + messageCounter);
        scanner.close();
    }

    //LOGIN
    static boolean login(String username, String password) {
        //Todo : use the login validation

        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            return false;
        }
        return true;
    }

    //SEND MESSAGE

    static void sendMessage(Scanner scanner, int maxMessage) {
        while (messageCounter < maxMessage) {
            System.out.println("\n--- Compose Message (" + (messageCounter + 1) + " of " + maxMessage + ") ---");

            //Recipient cell number
            String recipient = "";
            while (true) {
                System.out.print("Enter recipient cell number (e.g. +27831234567): ");
                recipient = scanner.nextLine().trim();
                if (isValidCellNumber(recipient)) break;
                System.out.println("Cell number incorrectly formatted.Must start with '+' and contain 10 digits.");
            }

            //Message body( with max 250 characters)
            String messageBody = "";
            while (true) {
                System.out.print("Enter your message (max 250 characters): ");
                messageBody = scanner.nextLine();
                if (messageBody.length() < 250) break;
                System.out.println("Message too long (" + messageBody.length() + " chars). Please keep it under 250 characters.");
            }

            //Auto-generate Message ID & Hash
            String messageID = generateMessageID();
            String messageHash = generateMessageHash(messageID, messageCounter, messageBody);

            //Display composed message
            System.out.println("\n--- Message Preview ---");
            System.out.println("Message ID   :  " + messageID);
            System.out.println("Message Hash :  " + messageHash);
            System.out.println("Recipient    :  " + recipient);
            System.out.println("Message      :  " + messageBody);

            //Submenu
            System.out.println("\nWhat would you like to do?");
            System.out.println("1) Send Message");
            System.out.println("2) Disregard Message");
            System.out.println("3) Store Message to send later");
            System.out.print("Choose: ");
            String action = scanner.nextLine().trim();

            switch (action) {
                case "1":
                    //SEND
                    sentMessages.add(new String[]{messageID, messageHash, recipient, messageBody});
                    messageCounter++;
                    messageIDCounter++;
                    System.out.println("Message successfully sent");
                    printMessageDetails(messageID, messageHash, recipient, messageBody);
                    break;

                case "2":
                    //DISREGARD
                    System.out.println("Press 0 to delete the message");
                    String confirm = scanner.nextLine().trim();
                    if (confirm.equals("0")) {
                        System.out.println("Message discarded.");
                    }
                    break;

                case "3":
                    //STORE
                    storedMessages.add(new String[]{messageID, messageHash, recipient, messageBody});
                    messageIDCounter++;
                    System.out.println("Message successfully stored");
                    break;

                default:
                    System.out.print("Invalid option. Returning to main menu.");
                    return;
            }
            //if limit reached,break out
            if (messageCounter >= maxMessage) {
                System.out.println("\nYou have used all " + maxMessage + " message(s) for this session.");
                break;
            }

//Ask if they want to send another
            System.out.print("\nSend another message? (y/n): ");
            String again = scanner.nextLine().trim();
            if (!again.equalsIgnoreCase("y")) break;

        }
    }

    //Print full message details (requirement 7)
static void printMessageDetails(String id,String hash, String recipient, String body) {
    System.out.println("\n=== Sent Message Details ===");
    System.out.println("Message ID     : " + id);
    System.out.println("Message Hash   : " + hash);
    System.out.println("Recipient      : " + recipient);
    System.out.println("Message        : " + body);
}

static String generateMessageID() {
    return String.format("%02d", messageIDCounter);
}

static String generateMessageHash(String messageID, int msgNumber, String body) {

    String idPart = messageID.substring(0, Math.min(2, messageID.length()));

    String[] words = body.trim().split("\\s+");
    String firstWord = words.length > 0 ? words[0].replaceAll("[^a-zA-Z0-9]", "") : "";
    String lastWord  = words.length > 1 ? words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "") : firstWord;

    String hash = idPart + ":" + msgNumber + ":" + firstWord + lastWord;
    return hash.toUpperCase();
}

//Cell phone number validate South Africa format '+' with 10 digits after
    static boolean isValidCellNumber(String number) {
        return number != null && number.matches("^\\+\\d{9,12}$");
    }

    //TODO: Store message to JSON
    //wire part 2 validation



}






