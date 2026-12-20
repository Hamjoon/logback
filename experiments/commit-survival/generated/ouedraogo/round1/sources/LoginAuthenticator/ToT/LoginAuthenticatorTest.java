package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the constructor correctly stores the supplied username and password.
     */
    @Test
    public void testConstructorAssignsFields() {
        String user = "testUser";
        String pass = "testPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);

        // The fields are package‑private, so the test class can access them directly.
        assertEquals("Username should be stored unchanged", user, authenticator.username);
        assertEquals("Password should be stored unchanged", pass, authenticator.password);
    }

    /**
     * The {@link LoginAuthenticator#getPasswordAuthentication()} method must return a
     * {@link PasswordAuthentication} containing the same credentials that were supplied
     * to the constructor.
     */
    @Test
    public void testGetPasswordAuthenticationReturnsCorrectCredentials() {
        String user = "alice";
        String pass = "wonderland";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should never be null", pa);
        assertEquals("Username inside PasswordAuthentication must match", user, pa.getUserName());
        assertEquals("Password inside PasswordAuthentication must match", pass, pa.getPassword());
    }

    /**
     * Ensure that each call to {@code getPasswordAuthentication()} returns a **new**
     * {@link PasswordAuthentication} instance (i.e., not the same object reference).
     */
    @Test
    public void testGetPasswordAuthenticationCreatesNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("bob", "builder");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Each call should produce a new PasswordAuthentication instance",
                first, second);
        // The contents must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Verify behaviour when {@code null} values are supplied.
     * The class does not perform validation, so the nulls should be propagated
     * to {@link PasswordAuthentication}.
     */
    @Test
    public void testNullCredentials() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNull("Username should be null", pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    /**
     * Verify behaviour with empty strings – they should be preserved unchanged.
     */
    @Test
    public void testEmptyCredentials() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Empty username should be preserved", "", pa.getUserName());
        assertEquals("Empty password should be preserved", "", pa.getPassword());
    }

    /**
     * Two distinct authenticator instances must not interfere with each other's state.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        LoginAuthenticator a1 = new LoginAuthenticator("user1", "pass1");
        LoginAuthenticator a2 = new LoginAuthenticator("user2", "pass2");

        PasswordAuthentication pa1 = a1.getPasswordAuthentication();
        PasswordAuthentication pa2 = a2.getPasswordAuthentication();

        assertEquals("First instance username", "user1", pa1.getUserName());
        assertEquals("First instance password", "pass1", pa1.getPassword());

        assertEquals("Second instance username", "user2", pa2.getUserName());
        assertEquals("Second instance password", "pass2", pa2.getPassword());
    }
}
