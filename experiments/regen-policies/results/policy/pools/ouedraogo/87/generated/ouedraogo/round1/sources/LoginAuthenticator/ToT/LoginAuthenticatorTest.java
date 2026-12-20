package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the constructor correctly stores the supplied username and password.
     * The fields are package‑private, so the test class (in the same package) can read them directly.
     */
    @Test
    public void constructorShouldStoreCredentials() {
        String user = "alice";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);

        assertEquals("Username should be stored exactly as supplied", user, authenticator.username);
        assertEquals("Password should be stored exactly as supplied", pass, authenticator.password);
    }

    /**
     * The {@link LoginAuthenticator#getPasswordAuthentication()} method must return a
     * {@link PasswordAuthentication} containing the same username and password that were
     * supplied to the constructor.
     */
    @Test
    public void getPasswordAuthenticationShouldReturnCorrectValues() {
        String user = "bob@example.com";
        String pass = "p@$$w0rd!";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null", pa);
        assertEquals("Returned username must match the one given to the authenticator", user, pa.getUserName());
        assertEquals("Returned password must match the one given to the authenticator", pass, pa.getPassword());
    }

    /**
     * Each call to {@code getPasswordAuthentication()} must produce a **new** instance.
     * This ensures callers cannot accidentally share mutable state.
     */
    @Test
    public void getPasswordAuthenticationShouldCreateNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("carl", "12345");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Two calls must not return the same PasswordAuthentication instance", first, second);
        // The content should still be identical
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Edge case: both username and password are {@code null}.
     * The JDK's {@link PasswordAuthentication} permits null values, so the authenticator should
     * simply forward them.
     */
    @Test
    public void handlesNullUsernameAndPassword() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNull("Username should be null when constructed with null", pa.getUserName());
        assertNull("Password should be null when constructed with null", pa.getPassword());
    }

    /**
     * Edge case: empty strings for username and password.
     */
    @Test
    public void handlesEmptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Empty username should be preserved", "", pa.getUserName());
        assertEquals("Empty password should be preserved", "", pa.getPassword());
    }

    /**
     * Verify that special Unicode characters are preserved unchanged.
     */
    @Test
    public void preservesUnicodeCharacters() {
        String user = "用户🚀";
        String pass = "päßwörd🔐";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Unicode username must be preserved", user, pa.getUserName());
        assertEquals("Unicode password must be preserved", pass, pa.getPassword());
    }
}
