package ch.qos.logback.core.net;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

// ---------------------------------------------------------------------------
// Test class for {@link LoginAuthenticator}
// ---------------------------------------------------------------------------
public class LoginAuthenticatorTest {

    // -----------------------------------------------------------------------
    // 1.  Public method extraction (for reference)
    // -----------------------------------------------------------------------
    // public PasswordAuthentication getPasswordAuthentication()
    // -----------------------------------------------------------------------

    // -----------------------------------------------------------------------
    // 2.  Basic functionality test
    // -----------------------------------------------------------------------
    @Test
    public void testGetPasswordAuthentication_basic() {
        // Typical (happy‑path) usage
        String user = "testUser";
        String pass = "testPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should be preserved", user, pa.getUserName());
        assertEquals("Password should be preserved", pass, pa.getPassword());
    }

    // -----------------------------------------------------------------------
    // 3.  Edge‑case tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetPasswordAuthentication_nullUsername() {
        // Username is null – jakarta.mail.PasswordAuthentication allows null values
        String user = null;
        String pass = "somePass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertNull("Username should be null", pa.getUserName());
        assertEquals("Password should be preserved", pass, pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_nullPassword() {
        // Password is null
        String user = "someUser";
        String pass = null;

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("Username should be preserved", user, pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_bothNull() {
        // Both credentials are null
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertNull(pa.getUserName());
        assertNull(pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_emptyStrings() {
        // Empty strings are valid inputs
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("", pa.getUserName());
        assertEquals("", pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_specialCharacters() {
        // Usernames / passwords with special Unicode characters
        String user = "用户✓🚀";
        String pass = "päßwörd!@#";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals(user, pa.getUserName());
        assertEquals(pass, pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_multipleCallsReturnNewInstances() {
        // Ensure each call creates a new PasswordAuthentication object
        LoginAuthenticator authenticator = new LoginAuthenticator("u", "p");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Each call should return a distinct PasswordAuthentication instance",
                     first, second);
        // Content must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }

    // -----------------------------------------------------------------------
    // 4.  Summary test – combines typical and edge data in one run
    // -----------------------------------------------------------------------
    @Test
    public void testGetPasswordAuthentication_variousInputs() {
        String[][] data = {
            {"alice", "wonderland"},
            {null, "nopass"},
            {"nouser", null},
            {"", ""},
            {"   ", "   "},
            {"user\nline", "pass\r\nbreak"},
        };

        for (String[] pair : data) {
            String user = pair[0];
            String pass = pair[1];
            LoginAuthenticator auth = new LoginAuthenticator(user, pass);
            PasswordAuthentication pa = auth.getPasswordAuthentication();

            assertNotNull(pa);
            assertEquals(user, pa.getUserName());
            assertEquals(pass, pa.getPassword());
        }
    }
}
