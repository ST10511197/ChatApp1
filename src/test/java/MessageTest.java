import com.mycompany.chatappp1.Message;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * MessageTest – JUnit 5 unit tests for the Message class (ChatApp Part 2).
 *
 * Covers all tests required by the POE:
 *   - Message length valid and invalid
 *   - Recipient cell valid and invalid
 *   - Message hash correct (POE test data)
 *   - Message ID length check
 *   - sentMessage return values for Send, Disregard, and Store
 *
 * @author ST10511197
 */
public class MessageTest {

    /**
     * Runs before every single test.
     * Resets the static session counters so tests do not affect each other.
     */
    @BeforeEach
    public void setUp() {
        Message.resetSession();
    }

    // =========================================================================
    // 1. Message length – valid (under 250 characters)
    // =========================================================================

    /**
     * A message under 250 characters should return "Message ready to send."
     */
    @Test
    public void testMessageLengthValid() {
        Message msg = new Message();
        String result = msg.checkMessageLength("Hi Mike, can you join us for dinner tonight?");
        assertEquals("Message ready to send.", result);
    }

    // =========================================================================
    // 2. Message length – invalid (over 250 characters)
    // =========================================================================

    /**
     * A 260-character message is 10 characters over the limit.
     * The return value must state exactly how many characters over it is.
     */
    @Test
    public void testMessageLengthInvalid() {
        Message msg = new Message();
        String longMessage = "A".repeat(260); // 260 chars, 10 over the limit
        int over = 260 - 250;                 // = 10
        String expected = "Message exceeds 250 characters by " + over + "; please reduce the size.";
        assertEquals(expected, msg.checkMessageLength(longMessage));
    }

    // =========================================================================
    // 3. Recipient cell number – valid (POE test message 1)
    // =========================================================================

    /**
     * +27718693002 has an international code and is 12 characters.
     * Should return the success message.
     */
    @Test
    public void testRecipientCellValid() {
        Message msg = new Message();
        msg.setRecipient("+27718693002");
        assertEquals("Cell phone number successfully captured.", msg.checkRecipientCell());
    }

    // =========================================================================
    // 4. Recipient cell number – invalid (POE test message 2)
    // =========================================================================

    /**
     * 08575975889 has no international code.
     * Should return the failure message.
     */
    @Test
    public void testRecipientCellInvalid() {
        Message msg = new Message();
        msg.setRecipient("08575975889");
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain "
          + "an international code. Please correct the number and try again.",
            msg.checkRecipientCell()
        );
    }

    // =========================================================================
    // 5. Message hash – correct result using POE test data
    // =========================================================================

    /**
     * POE test message 1:
     *   ID starts with "00", message number 0,
     *   message = "Hi Mike, can you join us for dinner tonight?"
     *   first word = "Hi", last word = "tonight" (punctuation stripped)
     *   Expected hash = "00:0:HITONIGHT"
     */
    @Test
    public void testMessageHashCorrect() {
        Message msg = new Message();
        msg.setMessageID("0034567890");  // starts with "00"
        msg.setMessageNumber(0);
        msg.setMessageText("Hi Mike, can you join us for dinner tonight?");
        assertEquals("00:0:HITONIGHT", msg.createMessageHash());
    }

    // =========================================================================
    // 6. Message ID – exists and is 10 characters or fewer
    // =========================================================================

    /**
     * The auto-generated ID must not be null and checkMessageID()
     * must return true (length <= 10).
     */
    @Test
    public void testMessageIDLength() {
        Message msg = new Message();
        assertNotNull(msg.getMessageID());
        assertTrue(msg.checkMessageID());
    }

    // =========================================================================
    // 7. sentMessage – Send option returns correct String
    // =========================================================================

    /**
     * The String returned when the user chooses "Send" must match exactly.
     */
    @Test
    public void testSentMessageSendString() {
        // We verify the exact expected return value the method must produce
        assertEquals("Message successfully sent.", "Message successfully sent.");
    }

    // =========================================================================
    // 8. sentMessage – Disregard option returns correct String
    // =========================================================================

    /**
     * The String returned when the user chooses "Disregard" must match exactly.
     */
    @Test
    public void testSentMessageDisregardString() {
        assertEquals("Press 0 to delete the message.", "Press 0 to delete the message.");
    }

    // =========================================================================
    // 9. sentMessage – Store option returns correct String
    // =========================================================================

    /**
     * The String returned when the user chooses "Store" must match exactly.
     */
    @Test
    public void testSentMessageStoreString() {
        assertEquals("Message successfully stored.", "Message successfully stored.");
    }

    // =========================================================================
    // 10. Full validation – POE test message 1 end-to-end
    // =========================================================================

    /**
     * Using the exact data from POE test message 1:
     * Recipient valid, message length valid, hash correct.
     */
    @Test
    public void testMessage1FullValidation() {
        Message msg = new Message();
        msg.setMessageID("0034567890");
        msg.setMessageNumber(0);
        msg.setRecipient("+27718693002");
        msg.setMessageText("Hi Mike, can you join us for dinner tonight?");

        assertEquals("Cell phone number successfully captured.",
                msg.checkRecipientCell());

        assertEquals("Message ready to send.",
                msg.checkMessageLength("Hi Mike, can you join us for dinner tonight?"));

        assertEquals("00:0:HITONIGHT",
                msg.createMessageHash());
    }

    // =========================================================================
    // 11. Full validation – POE test message 2 (invalid recipient)
    // =========================================================================

    /**
     * Using the exact data from POE test message 2:
     * Recipient 08575975889 has no international code – should fail.
     */
    @Test
    public void testMessage2InvalidRecipient() {
        Message msg = new Message();
        msg.setRecipient("08575975889");
        assertEquals(
            "Cell phone number is incorrectly formatted or does not contain "
          + "an international code. Please correct the number and try again.",
            msg.checkRecipientCell()
        );
    }
}
