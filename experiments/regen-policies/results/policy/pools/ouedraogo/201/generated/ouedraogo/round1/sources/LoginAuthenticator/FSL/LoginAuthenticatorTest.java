package ch.qos.logback.core.net;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the constructor stores the supplied username and password
     * and that {@link LoginAuthenticator#getPasswordAuthentication()} returns
     * a {@link PasswordAuthentication} containing exactly those values.
     */
    @Test
    public void shouldReturnSuppliedCredentials() {
        String user = "alice";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Username should match the one supplied to the constructor",
                     user, pa.getUserName());

        assertArrayEquals("Password should match the one supplied to the constructor",
                          pass.toCharArray(), pa.getPassword());
    }

    /**
     * The authenticator must correctly handle empty strings for both fields.
     */
    @Test
    public void shouldHandleEmptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Empty username expected", "", pa.getUserName());
        assertArrayEquals("Empty password expected", new char[0], pa.getPassword());
    }

    /**
     * Null values are legal for the underlying {@link PasswordAuthentication}
     * constructor. This test ensures that they are propagated unchanged.
     */
    @Test
    public void shouldPropagateNullValues() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNull("Username should be null", pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    /**
     * Verify that each call to {@code getPasswordAuthentication()} creates a new
     * {@link PasswordAuthentication} instance. This prevents callers from mutating
     * the same object and affecting subsequent calls.
     */
    @Test
    public void shouldCreateNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("bob", "pwd");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        // The objects must be different (different identity)
        assertNotSame("Each call should return a distinct PasswordAuthentication instance",
                      first, second);

        // Their contents must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertArrayEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Changing the fields after construction should be reflected in subsequent
     * calls to {@code getPasswordAuthentication()} because the fields are
     * package‑private and mutable.
     */
    @Test
    public void shouldReflectFieldChangesInSubsequentCalls() {
        LoginAuthenticator authenticator = new LoginAuthenticator("initialUser", "initialPass");

        // First call returns the initial credentials
        PasswordAuthentication pa1 = authenticator.getPasswordAuthentication();
        assertEquals("initialUser", pa1.getUserName());
        assertArrayEquals("initialPass".toCharArray(), pa1.getPassword());

        // Mutate the fields directly (allowed because they are package‑private)
        authenticator.username = "newUser";
        authenticator.password = "newPass";

        // Second call must reflect the updated values
        PasswordAuthentication pa2 = authenticator.getPasswordAuthentication();
        assertEquals("newUser", pa2.getUserName());
        assertArrayEquals("newPass".toCharArray(), pa2.getPassword());
    }

    /**
     * Passwords containing Unicode characters and whitespace must be preserved
     * exactly.
     */
    @Test
    public void shouldPreserveUnicodeAndWhitespaceInPassword() {
        String user = "用户"; // Chinese characters
        String pass = "p @ s s w o r d \t\n";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals(user, pa.getUserName());
        assertArrayEquals(pass.toCharArray(), pa.getPassword());
    }
}
