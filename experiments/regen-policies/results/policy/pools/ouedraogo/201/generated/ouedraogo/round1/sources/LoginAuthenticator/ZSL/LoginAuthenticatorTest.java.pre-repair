package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the package‑private constructor correctly stores the supplied
     * username and password in the fields.
     */
    @Test
    public void constructor_initialisesFields() {
        String user = "alice";
        String pass = "s3cr3t";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);

        // fields are package‑private, so we can access them directly from the test class
        assertEquals("username field should be set by constructor", user, auth.username);
        assertEquals("password field should be set by constructor", pass, auth.password);
    }

    /**
     * The {@link LoginAuthenticator#getPasswordAuthentication()} method must return a
     * {@link PasswordAuthentication} containing the same credentials that were passed
     * to the constructor.
     */
    @Test
    public void getPasswordAuthentication_returnsCorrectCredentials() {
        String user = "bob@example.com";
        String pass = "p@ssw0rd";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should never be null", pa);
        assertEquals("Username inside PasswordAuthentication must match", user, pa.getUserName());
        assertEquals("Password inside PasswordAuthentication must match", pass, pa.getPassword());
    }

    /**
     * Each call to {@code getPasswordAuthentication()} should create a new instance.
     * This guards against accidental state sharing between callers.
     */
    @Test
    public void getPasswordAuthentication_returnsNewInstanceEveryCall() {
        LoginAuthenticator auth = new LoginAuthenticator("charlie", "pwd");

        PasswordAuthentication first = auth.getPasswordAuthentication();
        PasswordAuthentication second = auth.getPasswordAuthentication();

        assertNotSame("Two calls must return different PasswordAuthentication objects", first, second);
        // but the content must be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Verify behaviour when both username and password are {@code null}.
     * The authenticator should forward those {@code null} values without throwing.
     */
    @Test
    public void getPasswordAuthentication_allowsNullCredentials() {
        LoginAuthenticator auth = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication instance must still be created", pa);
        assertNull("Username should be null", pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    /**
     * Verify behaviour with empty strings – they are valid values and must be
     * preserved exactly.
     */
    @Test
    public void getPasswordAuthentication_allowsEmptyStrings() {
        LoginAuthenticator auth = new LoginAuthenticator("", "");
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("Empty username must be preserved", "", pa.getUserName());
        assertEquals("Empty password must be preserved", "", pa.getPassword());
    }

    /**
     * Ensure that modifying the returned {@link PasswordAuthentication} does not
     * affect the internal state of the {@link LoginAuthenticator}.
     * (Even though {@code PasswordAuthentication} is immutable in the Jakarta Mail API,
     * this test documents the expectation.)
     */
    @Test
    public void getPasswordAuthentication_isImmutableFromCallerPerspective() {
        String user = "dave";
        String pass = "initial";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        // Attempt to "change" the returned object – we can't really change it because
        // PasswordAuthentication is immutable, but we can create a new one and ensure the
        // authenticator still returns the original values.
        PasswordAuthentication altered = new PasswordAuthentication("hacker", "evil");
        // No setter exists, so just verify that a new call still yields the original credentials.
        PasswordAuthentication nextCall = auth.getPasswordAuthentication();

        assertEquals("Authenticator must continue to return original username",
                user, nextCall.getUserName());
        assertEquals("Authenticator must continue to return original password",
                pass, nextCall.getPassword());
    }
}
