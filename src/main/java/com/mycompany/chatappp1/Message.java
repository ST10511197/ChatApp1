package com.mycompany.chatappp1;

/*
 * Attribution: org.json library used for JSON file storage.
 * Source: https://mvnrepository.com/artifact/org.json/json
 * How to write JSON to file in Java: https://stleary.github.io/JSON-java/
 */
import org.json.JSONObject;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Message class for ChatApp Part 2.
 * Handles all message-related logic: creation, validation,
 * hashing, sending options, and JSON file storage.
 *
 * @author ST10511197
 */
public class Message {

    // -------------------------------------------------------------------------
    // Fields
    // -------------------------------------------------------------------------

    /** 10-digit randomly generated unique ID for this message. */
    private String messageID;

    /** Position of this message in the send loop (1-based counter). */
    private int messageNumber;

    /** Recipient's cell number – must include an international code. */
    private String recipient;

    /** Body of the message – must not exceed 250 characters. */
    private String messageText;

    /** Auto-generated hash built from ID, message number, and first/last words. */
    private String messageHash;

    /** Outcome: "Sent", "Stored", or "Disregarded". */
    private String sendStatus;

    /** Keeps all sent/stored messages for the current session. */
    private static ArrayList<Message> sentMessages = new ArrayList<>();

    /** Counts messages that were sent or stored (not disregarded). */
    private static int totalMessageCount = 0;

    /** Shared Scanner so we do not open multiple streams to System.in. */
    private static Scanner scanner = new Scanner(System.in);

    // -------------------------------------------------------------------------
    // Constructors
    // -------------------------------------------------------------------------

    /**
     * Full constructor – used by MainApp when creating a real message.
     *
     * @param messageNumber the loop counter value (1, 2, 3 …)
     * @param recipient     the recipient's cell phone number
     * @param messageText   the body of the message
     */
    public Message(int messageNumber, String recipient, String messageText) {
        this.messageID     = generateMessageID();
        this.messageNumber = messageNumber;
        this.recipient     = recipient;
        this.messageText   = messageText;
        this.messageHash   = createMessageHash();
        this.sendStatus    = "";
    }

    /**
     * No-argument constructor – used by unit tests so fields can be
     * set individually with setter methods before calling methods.
     */
    public Message() {
        this.messageID     = generateMessageID();
        this.messageNumber = 0;
        this.recipient     = "";
        this.messageText   = "";
        this.messageHash   = "";
        this.sendStatus    = "";
    }

    // -------------------------------------------------------------------------
    // Setters (needed by MessageTest to supply known test values)
    // -------------------------------------------------------------------------

    /** Sets the message ID (allows tests to supply a known value like "0034567890").
     * @param messageID */
    public void setMessageID(String messageID) {
        this.messageID = messageID;
    }

    /** Sets the message number.
     * @param messageNumber */
    public void setMessageNumber(int messageNumber) {
        this.messageNumber = messageNumber;
    }

    /** Sets the recipient cell number.
     * @param recipient */
    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    /** Sets the message text.
     * @param messageText */
    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /** Returns the message ID.
     * @return  */
    public String getMessageID()   { return messageID; }

    /** Returns the message hash.
     * @return  */
    public String getMessageHash() { return messageHash; }

    /** Returns the recipient number.
     * @return  */
    public String getRecipient()   { return recipient; }

    /** Returns the message text.
     * @return  */
    public String getMessageText() { return messageText; }

    /** Returns the send status.
     * @return  */
    public String getSendStatus()  { return sendStatus; }

    // -------------------------------------------------------------------------
    // Private helper
    // -------------------------------------------------------------------------

    /**
     * Generates a random 10-digit numeric ID using the Random class
     * and string manipulation (StringBuilder).
     *
     * @return a 10-character numeric String, e.g. "3847261905"
     */
    private String generateMessageID() {
        Random rand = new Random();
        StringBuilder id = new StringBuilder();

        // First digit is 1-9 so the result is always exactly 10 digits
        id.append(rand.nextInt(9) + 1);

        // Remaining 9 digits are 0-9
        for (int i = 1; i < 10; i++) {
            id.append(rand.nextInt(10));
        }

        return id.toString();
    }

    // -------------------------------------------------------------------------
    // Required methods (as specified in the POE)
    // -------------------------------------------------------------------------

    /**
     * Checks that the message ID does not exceed 10 characters.
     *
     * @return true if the ID is 10 characters or fewer, false otherwise
     */
    public boolean checkMessageID() {
        return messageID.length() <= 10;
    }

    /**
     * Validates the recipient cell number.
     * Reuses the same rule as Login.checkCellPhoneNumber():
     * must start with "+" (international code) and be at most 12 chars total.
     *
     * @return success message if valid, failure message if not
     */
    public String checkRecipientCell() {
        if (recipient.startsWith("+") && recipient.length() <= 12) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain "
                 + "an international code. Please correct the number and try again.";
        }
    }

    /**
     * Checks that the message text does not exceed 250 characters.
     *
     * @param message the text entered by the user
     * @return "Message ready to send." on success, or a failure String
     *         that states exactly how many characters over the limit it is
     */
    public String checkMessageLength(String message) {
        if (message.length() <= 250) {
            return "Message ready to send.";
        } else {
            int over = message.length() - 250;
            return "Message exceeds 250 characters by " + over + "; please reduce the size.";
        }
    }

    /**
     * Builds the message hash using string manipulation.
     *
     * Format  : firstTwoCharsOfID:messageNumber:firstWordLastWord
     * Example : "00:0:HITONIGHT"
     *
     * Steps:
     *   1. substring(0, 2) on the message ID
     *   2. split the message text on spaces to get the word array
     *   3. take word[0] and word[last]
     *   4. strip punctuation from the last word
     *   5. concatenate with colons, convert to uppercase
     *
     * @return the hash String in uppercase
     */
    public final String createMessageHash() {
        // Step 1: first two characters of the message ID
        String idPart = messageID.substring(0, 2);

        // Step 2: split message into words (one or more spaces between words)
        String[] words = messageText.trim().split("\\s+");

        // Step 3: first word and last word
        String firstWord = words[0];
        String lastWord  = words[words.length - 1];

        // Step 4: remove any trailing punctuation from the last word
        lastWord = lastWord.replaceAll("[^a-zA-Z0-9]", "");

        // Step 5: assemble and convert to uppercase
        String hash = idPart + ":" + messageNumber + ":" + firstWord + lastWord;
        return hash.toUpperCase();
    }

    /**
     * Displays a sub-menu asking what to do with the message,
     * reads the user's choice, and returns the matching status String.
     * If the user chooses Store, also calls storeMessage() to save to JSON.
     *
     * @return "Message successfully sent."      (option 1)
     *         "Press 0 to delete the message."  (option 2)
     *         "Message successfully stored."    (option 3)
     */
    public String sentMessage() {
        System.out.println("\nWhat would you like to do with this message?");
        System.out.println("1) Send Message");
        System.out.println("2) Disregard Message");
        System.out.println("3) Store Message to send later");
        System.out.print("Enter choice: ");

        int option = 0;
        try {
            option = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            // invalid input falls through to default case
        }

        switch (option) {
            case 1 -> {
                sendStatus = "Sent";
                sentMessages.add(this);
                totalMessageCount++;
                return "Message successfully sent.";
            }

            case 2 -> {
                sendStatus = "Disregarded";
                return "Press 0 to delete the message.";
            }

            case 3 -> {
                sendStatus = "Stored";
                sentMessages.add(this);
                totalMessageCount++;
                storeMessage();
                return "Message successfully stored.";
            }

            default -> {
                sendStatus = "Disregarded";
                return "Press 0 to delete the message.";
            }
        }
    }

    /**
     * Returns a formatted String listing all messages sent or stored
     * during the current session.
     *
     * @return multi-line String with each message's details, or a
     *         "no messages" note if none have been sent yet
     */
    public String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent yet.";
        }

        StringBuilder sb = new StringBuilder();

        for (Message msg : sentMessages) {
            sb.append("-----------------------------\n");
            sb.append("Message ID   : ").append(msg.getMessageID()).append("\n");
            sb.append("Message Hash : ").append(msg.getMessageHash()).append("\n");
            sb.append("Recipient    : ").append(msg.getRecipient()).append("\n");
            sb.append("Message      : ").append(msg.getMessageText()).append("\n");
            sb.append("Status       : ").append(msg.getSendStatus()).append("\n");
        }

        sb.append("-----------------------------");
        return sb.toString();
    }

    /**
     * Returns the total number of messages sent or stored this session.
     * Disregarded messages are NOT counted.
     *
     * @return integer count
     */
    public int returnTotalMessages() {
        return totalMessageCount;
    }

    /**
     * Saves this message to a file called messages.json by appending a
     * JSON object on a new line.
     *
     * Attribution: org.json library
     * https://mvnrepository.com/artifact/org.json/json
     * Reference  : https://stleary.github.io/JSON-java/
     */
    public void storeMessage() {
        // Build a JSON object with all the relevant fields
        JSONObject obj = new JSONObject();
        obj.put("messageID",     this.messageID);
        obj.put("messageNumber", this.messageNumber);
        obj.put("recipient",     this.recipient);
        obj.put("message",       this.messageText);
        obj.put("messageHash",   this.messageHash);
        obj.put("status",        this.sendStatus);

        // Write (append) the JSON object to messages.json
        try (FileWriter fw = new FileWriter("messages.json", true)) {
            fw.write(obj.toString() + System.lineSeparator());
            System.out.println("Message saved to messages.json.");
        } catch (IOException e) {
            System.out.println("Error saving message to file: " + e.getMessage());
        }
    }

    /**
     * Resets the static session list and counter.
     * Called by MessageTest before each test so tests don't affect each other.
     */
    public static void resetSession() {
        sentMessages.clear();
        totalMessageCount = 0;
    }
}
