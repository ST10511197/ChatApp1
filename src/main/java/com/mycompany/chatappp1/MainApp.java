package com.mycompany.chatappp1;

import java.util.Scanner;

/**
 * MainApp – entry point for ChatApp.
 *
 * Part 1 : Registers a new user and handles login (Login class).
 * Part 2 : After a successful login, shows the main menu and handles
 *          message sending (Message class).
 *
 * @author ST10511197
 */
public class MainApp {

    public static void main(String[] args) {

        // =====================================================================
        // PART 1 – Registration
        // =====================================================================
        try (Scanner input = new Scanner(System.in)) {
            // =====================================================================
            // PART 1 – Registration
            // =====================================================================
            System.out.println("=== Registration ===");
            
            System.out.print("Enter first name: ");
            String firstName = input.nextLine();
            
            System.out.print("Enter last name: ");
            String lastName = input.nextLine();
            
            // --- Username loop: keeps asking until the format is correct ---
            String username = "";
            while (true) {
                System.out.print("Enter username (must contain '_' and be max 5 chars): ");
                username = input.nextLine();
                
                Login tempLogin = new Login(username, "", "");
                if (tempLogin.checkUserName()) {
                    System.out.println("Username successfully captured.");
                    break;
                } else {
                    System.out.println("Username is not correctly formatted; please ensure "
                            + "that your username contains an underscore and is no more "
                            + "than five characters in length.");
                }
            }
            
            // --- Password loop: keeps asking until the format is correct ---
            String password = "";
            while (true) {
                System.out.print("Enter password (min 8 chars, 1 uppercase, 1 number, 1 special): ");
                password = input.nextLine();
                
                Login tempLogin = new Login(username, password, "");
                if (tempLogin.checkPasswordComplexity()) {
                    System.out.println("Password successfully captured.");
                    break;
                } else {
                    System.out.println("Password is not correctly formatted; please ensure that "
                            + "the password contains at least eight characters, a capital letter, "
                            + "a number, and a special character.");
                }
            }
            
            // --- Cell phone loop: keeps asking until the format is correct ---
            String cellPhone = "";
            while (true) {
                System.out.print("Enter cell phone number (with international code, e.g. +27...): ");
                cellPhone = input.nextLine();
                
                Login tempLogin = new Login(username, password, cellPhone);
                if (tempLogin.checkCellPhoneNumber()) {
                    System.out.println("Cell phone number successfully added.");
                    break;
                } else {
                    System.out.println("Cell phone number incorrectly formatted or does not "
                            + "contain international code.");
                }
            }
            
            // Create the registered user object with the validated details
            Login user = new Login(username, password, cellPhone);
            
            // =====================================================================
            // PART 1 – Login
            // =====================================================================
            System.out.println("\n=== Login ===");
            
            boolean loggedIn = false;
            
            while (!loggedIn) {
                System.out.print("Enter username: ");
                String enteredUsername = input.nextLine();
                
                System.out.print("Enter password: ");
                String enteredPassword = input.nextLine();
                
                boolean loginResult = user.loginUser(enteredUsername, enteredPassword);
                System.out.println(user.returnLoginStatus(loginResult));
                
                if (loginResult) {
                    loggedIn = true;
                }
            }
            
            // =====================================================================
            // PART 2 – Messaging (only reached after a successful login)
            // =====================================================================
            
            // Welcome message – exact wording required by the POE
            System.out.println("Welcome to ChatApp.");
            
            boolean running = true; // controls the main application loop
            
            while (running) {
                
                // Display the main menu
                System.out.println("\n----- Main Menu -----");
                System.out.println("1) Send Messages");
                System.out.println("2) Show recently sent messages");
                System.out.println("3) Quit");
                System.out.print("Enter choice: ");
                
                int choice = 0;
                try {
                    choice = Integer.parseInt(input.nextLine().trim());
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input. Please enter 1, 2, or 3.");
                    continue; // jump back to the top of the while loop
                }
                
                switch (choice) {
                    case 1 -> {
                        System.out.print("How many messages would you like to send? ");
                        int numMessages = 0;
                        try {
                            numMessages = Integer.parseInt(input.nextLine().trim());
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid number entered. Returning to menu.");
                            break;
                        }
                        
                        // For loop – runs exactly numMessages times
                        for (int i = 0; i < numMessages; i++) {
                            
                            // messageNumber is the human-readable loop counter (1, 2, 3 …)
                            int messageNumber = i + 1;
                            System.out.println("\n--- Message " + messageNumber + " ---");
                            
                            // --- Collect and validate the recipient number ---
                            String recipient = "";
                            while (true) {
                                System.out.print("Enter recipient cell number (e.g. +27...): ");
                                recipient = input.nextLine().trim();
                                
                                // Use a temporary Message to run the validation
                                Message tempMsg = new Message();
                                tempMsg.setRecipient(recipient);
                                String cellResult = tempMsg.checkRecipientCell();
                                System.out.println(cellResult);
                                
                                if (cellResult.equals("Cell phone number successfully captured.")) {
                                    break; // valid – exit the validation loop
                                }
                            }
                            
                            // --- Collect and validate the message text ---
                            String messageText = "";
                            while (true) {
                                System.out.print("Enter your message (max 250 characters): ");
                                messageText = input.nextLine();
                                
                                Message tempMsg = new Message();
                                String lengthResult = tempMsg.checkMessageLength(messageText);
                                System.out.println(lengthResult);
                                
                                if (lengthResult.equals("Message ready to send.")) {
                                    break; // valid – exit the validation loop
                                }
                            }
                            
                            // --- Create the full Message object ---
                            Message message = new Message(messageNumber, recipient, messageText);
                            
                            // --- Ask the user what to do with the message ---
                            String statusResult = message.sentMessage();
                            System.out.println(statusResult);
                            
                            // --- Display full message details in the required order ---
                            System.out.println("\n--- Message Details ---");
                            System.out.println("Message ID   : " + message.getMessageID());
                            System.out.println("Message Hash : " + message.createMessageHash());
                            System.out.println("Recipient    : " + message.getRecipient());
                            System.out.println("Message      : " + message.getMessageText());
                        }
                        
                        // After the for loop: show total messages sent or stored
                        Message counter = new Message();
                        System.out.println("\nTotal messages sent/stored this session: "
                                + counter.returnTotalMessages());
                    }
                    case 2 -> System.out.println("Coming Soon.");
                    case 3 -> {
                        running = false; // exits the while loop
                        System.out.println("Thank you for using ChatApp. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please enter 1, 2, or 3.");
                }
                // -----------------------------------------------------------------
                // Option 1: Send Messages
                // -----------------------------------------------------------------
                // -----------------------------------------------------------------
                // Option 2: Show recently sent messages (placeholder)
                // -----------------------------------------------------------------
                // -----------------------------------------------------------------
                // Option 3: Quit
                // -----------------------------------------------------------------
                // -----------------------------------------------------------------
                // Invalid input
                // -----------------------------------------------------------------
            }
        }
    }
}
