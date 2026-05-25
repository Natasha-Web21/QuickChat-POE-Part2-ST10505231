import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Message class - contains all message-related methods
 */
public class Message {

    // Fields
    private String messageID;
    private String messageHash;
    private String recipientCell;
    private String messageBody;
    private static int messageCount = 0;
    private static int idCounter = 0;
    private static ArrayList<String[]> allSentMessages = new ArrayList<>();

    // Constructor
    public Message(String recipientCell, String messageBody) {
        this.recipientCell = recipientCell;
        this.messageBody = messageBody;
        this.messageID = generateID();
        this.messageHash = createMessageHash();
    }

    // Auto-generate ID
    private static String generateID() {
        return String.format("%02d", idCounter);
    }

    // 1. Boolean: checkMessageID()
    // Ensures message ID is not more than 10 characters
    public boolean checkMessageID() {
        if (messageID != null && messageID.length() <= 10) {
            return true;
        }
        return false;
    }

    // 2. String: checkRecipientCell()
    // Ensures recipient cell number starts with + and is valid length
    public String checkRecipientCell() {
        if (recipientCell != null
                && recipientCell.startsWith("+")
                && recipientCell.length() <= 13) {
            return "Cell phone number successfully captured.";
        }
        return "Cell phone number is incorrectly formatted or does not contain an international code. " +
                "Please correct the number and try again.";
    }

    // 3. String: createMessageHash()
    // Format: 00:0:HITONIGHT
    public String createMessageHash() {
        String idPart = messageID.substring(0, Math.min(2, messageID.length()));

        String[] words = messageBody.trim().split("\\s+");
        String firstWord = words.length > 0 ? words[0].replaceAll("[^a-zA-Z0-9]", "") : "";
        String lastWord = words.length > 1
                ? words[words.length - 1].replaceAll("[^a-zA-Z0-9]", "")
                : firstWord;

        String hash = idPart + ":" + messageCount + ":" + firstWord + lastWord;
        return hash.toUpperCase();
    }

    // 4. String: SentMessage()
    // Allows user to choose: send, store, or disregard
    public String SentMessage(int choice) {
        switch (choice) {
            case 1:
                allSentMessages.add(new String[]{messageID, messageHash, recipientCell, messageBody});
                messageCount++;
                idCounter++;
                return "Message successfully sent";

            case 2:
                return "Press 0 to delete the message";

            case 3:
                idCounter++;
                return "Message successfully stored";

            default:
                return "Invalid option.";
        }
    }

    // 5. String: printMessages()
    // Returns all messages sent while the program is running
    public static String printMessages() {
        if (allSentMessages.isEmpty()) {
            return "No messages sent yet.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("\n=== All Sent Messages ===\n");
        for (String[] msg : allSentMessages) {
            sb.append("Message ID   : ").append(msg[0]).append("\n");
            sb.append("Message Hash : ").append(msg[1]).append("\n");
            sb.append("Recipient    : ").append(msg[2]).append("\n");
            sb.append("Message      : ").append(msg[3]).append("\n");
            sb.append("----------------------------\n");
        }
        return sb.toString();
    }

    // 6. Int: returnTotalMessages()
    // Returns total number of messages sent
    public static int returnTotalMessages() {
        return messageCount;
    }

    // 7. storeMessage()
    // Stores message to a JSON file
    public void storeMessage() {
        try {
            JSONObject obj = new JSONObject();
            obj.put("messageID", messageID);
            obj.put("messageHash", messageHash);
            obj.put("recipient", recipientCell);
            obj.put("message", messageBody);

            JSONArray jsonArray = new JSONArray();
            java.io.File file = new java.io.File("messages.json");
            if (file.exists()) {
                String content = new String(java.nio.file.Files.readAllBytes(file.toPath()));
                jsonArray = new JSONArray(content);
            }

            jsonArray.put(obj);
            try (java.io.FileWriter fw = new java.io.FileWriter(file)) {
                fw.write(jsonArray.toString(2));
            }

            System.out.println("Message successfully stored");

        } catch (Exception e) {
            System.out.println("Error storing message: " + e.getMessage());
        }
    }

    // Getters
    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getRecipientCell() { return recipientCell; }
    public String getMessageBody() { return messageBody; }

    // Reset counters (used in unit tests)
    public static void resetCounters() {
        messageCount = 0;
        idCounter = 0;
        allSentMessages.clear();
    }
}