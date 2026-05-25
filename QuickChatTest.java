import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * QuickChatTest - Unit tests using exact test data from assignment
 *
 * Test Data Message 1: +27718693002 | "Hi Mike, can you join us for dinner tonight?" | Send
 * Test Data Message 2: 08575975889  | "Hi Keegan, did you receive the payment?"      | Discard
 */
public class QuickChatTest {

    @BeforeEach
    public void setUp() {
        Message.resetCounters();
    }

    // MESSAGE LENGTH TESTS
    @Test
    public void testMessageReadyToSend() {
        String msg = "Hi Mike, can you join us for dinner tonight?";
        assertTrue(msg.length() <= 250, "Message ready to send.");
    }

    @Test
    public void testMessageExceeds250Characters() {
        String longMsg = "A".repeat(260);
        int excess = longMsg.length() - 250;
        assertFalse(longMsg.length() <= 250,
                "Message exceeds 250 characters by " + excess + "; please reduce the size.");
    }

    // CELL NUMBER TESTS
    @Test
    public void testCellNumberCorrectlyFormatted() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        assertEquals("Cell phone number successfully captured.", msg.checkRecipientCell());
    }

    @Test
    public void testCellNumberIncorrectlyFormatted() {
        Message msg = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        assertEquals(
                "Cell phone number is incorrectly formatted or does not contain an international code. " +
                        "Please correct the number and try again.",
                msg.checkRecipientCell());
    }

    @Test
    public void testCellNumberIncorrectlyFormatted_NoPlus() {
        Message msg = new Message("27831234567", "Test message");
        assertFalse(msg.checkRecipientCell().contains("successfully"));
    }

    // MESSAGE HASH TESTS
    @Test
    public void testMessageHashMessage1() {
        // Expected: 00:0:HITONIGHT
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        assertEquals("00:0:HITONIGHT", msg.getMessageHash());
    }

    @Test
    public void testMessageHashMessage2() {
        // After message 1 sent: Expected 01:1:HIPAYMENT
        Message msg1 = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        msg1.SentMessage(1);
        Message msg2 = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        assertEquals("01:1:HIPAYMENT", msg2.getMessageHash());
    }

    @Test
    public void testMessageHashSingleWord() {
        Message msg = new Message("+27831234567", "Hello");
        assertEquals("00:0:HELLOHELLO", msg.getMessageHash());
    }

    // MESSAGE ID TESTS
    @Test
    public void testMessageIDGenerated() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        assertNotNull(msg.getMessageID(), "Message ID generated: " + msg.getMessageID());
    }

    @Test
    public void testMessageIDZeroPadded() {
        Message msg = new Message("+27718693002", "Test");
        assertEquals("00", msg.getMessageID());
    }

    @Test
    public void testCheckMessageIDValid() {
        Message msg = new Message("+27718693002", "Test message");
        assertTrue(msg.checkMessageID());
    }

    // SENT MESSAGE TESTS
    @Test
    public void testSentMessageSend() {
        Message msg = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        assertEquals("Message successfully sent", msg.SentMessage(1));
    }

    @Test
    public void testSentMessageDisregard() {
        Message msg = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        assertEquals("Press 0 to delete the message", msg.SentMessage(2));
    }

    @Test
    public void testSentMessageStore() {
        Message msg = new Message("+27718693002", "Test message");
        assertEquals("Message successfully stored", msg.SentMessage(3));
    }

    // TOTAL MESSAGES TEST
    @Test
    public void testReturnTotalMessages() {
        Message msg1 = new Message("+27718693002", "Hi Mike, can you join us for dinner tonight?");
        msg1.SentMessage(1); // send — counts
        Message msg2 = new Message("08575975889", "Hi Keegan, did you receive the payment?");
        msg2.SentMessage(2); // discard — should NOT count
        assertEquals(1, Message.returnTotalMessages());
    }

    // LOGIN TESTS
    @Test
    public void testLoginSuccess() {
        assertTrue(QuickChat.login("user1", "Password1!"));
    }

    @Test
    public void testLoginFailsEmptyUsername() {
        assertFalse(QuickChat.login("", "Password1!"));
    }

    @Test
    public void testLoginFailsEmptyPassword() {
        assertFalse(QuickChat.login("user1", ""));
    }
}