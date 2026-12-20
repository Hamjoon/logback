package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LoginAuthenticatorTest {

    /* ----------------------------------------------------------------------
     * List of public methods in LoginAuthenticator
     * ----------------------------------------------------------------------
     * 1. public PasswordAuthentication getPasswordAuthentication()
     */

    /**
     * Basic functionality test – normal non‑null, non‑empty credentials.
     */
    @Test
    public void testGetPasswordAuthentication_NormalCredentials() {
        String user = "john.doe";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null", pa);
        assertEquals("Username should be preserved", user, pa.getUserName());

        // PasswordAuthentication stores the password as a char[]
        assertArrayEquals("Password should be preserved",
                pass.toCharArray(),
                pa.getPassword());
    }

    /**
     * Edge case – username is null, password is a regular string.
     * The Authenticator does not validate inputs, so null should be
     * propagated to PasswordAuthentication.
     */
    @Test
    public void testGetPasswordAuthentication_NullUsername() {
        String user = null;
        String pass = "validPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null even with null username", pa);
        assertNull("Username should be null", pa.getUserName());
        assertArrayEquals("Password should be preserved",
                pass.toCharArray(),
                pa.getPassword());
    }

    /**
     * Edge case – password is null, username is a regular string.
     */
    @Test
    public void testGetPasswordAuthentication_NullPassword() {
        String user = "validUser";
        String pass = null;

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null even with null password", pa);
        assertEquals("Username should be preserved", user, pa.getUserName());
        assertNull("Password char[] should be null when password is null", pa.getPassword());
    }

    /**
     * Edge case – both username and password are null.
     */
    @Test
    public void testGetPasswordAuthentication_BothNull() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null when both params are null", pa);
        assertNull("Username should be null", pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    /**
     * Edge case – empty strings for username and password.
     */
    @Test
    public void testGetPasswordAuthentication_EmptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null for empty strings", pa);
        assertEquals("Username should be empty string", "", pa.getUserName());
        assertArrayEquals("Password should be empty char array",
                new char[0],
                pa.getPassword());
    }

    /**
     * Verify that each call to getPasswordAuthentication returns a new instance.
     * This ensures callers cannot accidentally share mutable state.
     */
    @Test
    public void testGetPasswordAuthentication_ReturnsNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("user", "pass");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Each call should produce a new PasswordAuthentication instance",
                first, second);
        // The content must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertArrayEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Confirm that modifying the returned password char[] does not affect
     * subsequent calls (i.e., the authenticator stores its own copy).
     */
    @Test
    public void testPasswordArrayImmutability() {
        String originalPass = "immutable";
        LoginAuthenticator authenticator = new LoginAuthenticator("user", originalPass);

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();
        char[] pwd = pa.getPassword();

        // Mutate the returned array
        pwd[0] = 'X';

        // Retrieve a new authentication object; it should contain the original password
        PasswordAuthentication pa2 = authenticator.getPasswordAuthentication();
        assertArrayEquals("Authenticator must not be affected by external mutation",
                originalPass.toCharArray(),
                pa2.getPassword());
    }
}
