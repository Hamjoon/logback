package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit 4 test suite for {@link LoginAuthenticator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal behaviour with valid, non‑null credentials.</li>
 *   <li>Edge cases such as {@code null} and empty strings.</li>
 *   <li>Object identity guarantees (a fresh {@link PasswordAuthentication} is created on each call).</li>
 * </ul>
 */
public class LoginAuthenticatorTest {

    /**
     * Verify that {@link LoginAuthenticator#getPasswordAuthentication()} returns a
     * {@link PasswordAuthentication} containing the same username and password that were supplied
     * to the constructor.
     */
    @Test
    public void testGetPasswordAuthenticationReturnsCorrectCredentials() {
        String user = "testUser";
        String pass = "testPass";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one provided to the constructor", user, pa.getUserName());
        assertEquals("Password should match the one provided to the constructor", pass, pa.getPassword());
    }

    /**
     * Ensure that each invocation of {@code getPasswordAuthentication()} returns a **new**
     * {@link PasswordAuthentication} instance (i.e., the method does not cache the object).
     */
    @Test
    public void testGetPasswordAuthenticationMultipleCallsReturnDistinctObjects() {
        LoginAuthenticator auth = new LoginAuthenticator("u", "p");

        PasswordAuthentication firstCall = auth.getPasswordAuthentication();
        PasswordAuthentication secondCall = auth.getPasswordAuthentication();

        assertNotSame("Each call should return a distinct PasswordAuthentication object", firstCall, secondCall);
        // The contents must still be equal
        assertEquals(firstCall.getUserName(), secondCall.getUserName());
        assertEquals(firstCall.getPassword(), secondCall.getPassword());
    }

    /**
     * Check behaviour when {@code null} values are supplied for username and/or password.
     * The class does not perform validation, so the resulting {@link PasswordAuthentication}
     * should contain {@code null} for the respective fields.
     */
    @Test
    public void testConstructorWithNullValues() {
        LoginAuthenticator auth = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNull("Username should be null when constructed with null", pa.getUserName());
        assertNull("Password should be null when constructed with null", pa.getPassword());
    }

    /**
     * Verify that empty strings are handled correctly – they are valid values and should be
     * returned unchanged.
     */
    @Test
    public void testConstructorWithEmptyStrings() {
        LoginAuthenticator auth = new LoginAuthenticator("", "");
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertEquals("Username should be empty string", "", pa.getUserName());
        assertEquals("Password should be empty string", "", pa.getPassword());
    }

    /**
     * Confirm that modifications to the original username/password strings after construction
     * do **not** affect the already created {@link PasswordAuthentication} object.
     * (String objects are immutable, but this test documents the expected behaviour.)
     */
    @Test
    public void testImmutabilityOfReturnedPasswordAuthentication() {
        String user = new String("immutableUser");
        String pass = new String("immutablePass");

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        // Reassign local variables – should not impact the PasswordAuthentication instance.
        user = "changedUser";
        pass = "changedPass";

        assertEquals("Username inside PasswordAuthentication must remain unchanged", "immutableUser", pa.getUserName());
        assertEquals("Password inside PasswordAuthentication must remain unchanged", "immutablePass", pa.getPassword());
    }
}
