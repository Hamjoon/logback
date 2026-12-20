package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link LoginAuthenticator}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Basic functionality – the authenticator returns a {@link PasswordAuthentication}
 *       containing the username and password supplied to the constructor.</li>
 *   <li>Edge‑case handling such as {@code null}, empty strings and special characters.</li>
 * </ul>
 * </p>
 */
public class LoginAuthenticatorTest {

    /**
     * List of public methods in {@link LoginAuthenticator}:
     * <pre>
     * public PasswordAuthentication getPasswordAuthentication()
     * </pre>
     * The constructor is package‑private, but the test class is in the same package,
     * therefore it can be instantiated directly.
     */

    @Test
    public void testGetPasswordAuthentication_ReturnsSuppliedCredentials() {
        String user = "john.doe";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the constructor", user, pa.getUserName());
        assertEquals("Password should match the one supplied to the constructor", pass, pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_WithEmptyStrings() {
        String user = "";
        String pass = "";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("Empty username should be preserved", user, pa.getUserName());
        assertEquals("Empty password should be preserved", pass, pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_WithNullValues() {
        // The constructor does not forbid null; PasswordAuthentication accepts null arguments.
        String user = null;
        String pass = null;

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication instance should still be created", pa);
        assertNull("Username should be null when constructed with null", pa.getUserName());
        assertNull("Password should be null when constructed with null", pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_WithSpecialCharacters() {
        String user = "user!@#$$%^&*()_+|";
        String pass = "p@ßw0rd🚀🌟";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("Username containing special characters should be preserved", user, pa.getUserName());
        assertEquals("Password containing special characters should be preserved", pass, pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthentication_MultipleCallsReturnConsistentResults() {
        String user = "consistentUser";
        String pass = "consistentPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);

        PasswordAuthentication firstCall = authenticator.getPasswordAuthentication();
        PasswordAuthentication secondCall = authenticator.getPasswordAuthentication();

        assertEquals("First call username should match", user, firstCall.getUserName());
        assertEquals("Second call username should match", user, secondCall.getUserName());

        assertEquals("First call password should match", pass, firstCall.getPassword());
        assertEquals("Second call password should match", pass, secondCall.getPassword());

        // Ensure that two separate PasswordAuthentication objects are returned (no caching side‑effects)
        assertNotSame("Each call should produce a new PasswordAuthentication instance", firstCall, secondCall);
    }
}
