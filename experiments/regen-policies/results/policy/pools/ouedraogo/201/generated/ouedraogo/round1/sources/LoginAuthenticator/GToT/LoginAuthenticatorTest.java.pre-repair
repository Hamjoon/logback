package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LoginAuthenticatorTest {

    /**
     * List of public methods in {@link LoginAuthenticator}:
     * <ul>
     *   <li>public PasswordAuthentication getPasswordAuthentication()</li>
     * </ul>
     */

    /**
     * Basic functionality test – typical non‑null username and password.
     */
    @Test
    public void testGetPasswordAuthentication_TypicalValues() {
        String user = "testUser";
        String pass = "testPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the authenticator", user, pa.getUserName());
        assertArrayEquals("Password char array should match the supplied password",
                pass.toCharArray(), pa.getPassword());
    }

    /**
     * Edge case – both username and password are null.
     * The Jakarta Mail {@code PasswordAuthentication} constructor accepts null values,
     * so we verify that the authenticator forwards them unchanged.
     */
    @Test
    public void testGetPasswordAuthentication_NullValues() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null even when inputs are null", pa);
        assertNull("Username should be null", pa.getUserName());
        assertNull("Password char array should be null", pa.getPassword());
    }

    /**
     * Edge case – empty strings for username and password.
     */
    @Test
    public void testGetPasswordAuthentication_EmptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null for empty strings", pa);
        assertEquals("Username should be empty string", "", pa.getUserName());
        assertArrayEquals("Password char array should be empty",
                new char[0], pa.getPassword());
    }

    /**
     * Verify that each call to {@code getPasswordAuthentication()} returns a new instance.
     * This guards against accidental state sharing between calls.
     */
    @Test
    public void testGetPasswordAuthentication_ReturnsNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("user", "pass");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Two calls should not return the same PasswordAuthentication instance",
                first, second);
        // The content must still be equal
        assertThat(first.getUserName(), is(second.getUserName()));
        assertArrayEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Verify that the password char array returned by {@code getPasswordAuthentication()}
     * is a copy, not a reference to an internal mutable array.
     * Modifying the returned array must not affect subsequent calls.
     */
    @Test
    public void testPasswordArrayImmutability() {
        String originalPass = "mutablePass";
        LoginAuthenticator authenticator = new LoginAuthenticator("user", originalPass);

        PasswordAuthentication pa1 = authenticator.getPasswordAuthentication();
        char[] mutable = pa1.getPassword();
        mutable[0] = 'X'; // attempt to mutate

        // Get a fresh authentication object – it should still contain the original password
        PasswordAuthentication pa2 = authenticator.getPasswordAuthentication();
        assertArrayEquals("Password should remain unchanged despite external mutation",
                originalPass.toCharArray(), pa2.getPassword());
    }
}
