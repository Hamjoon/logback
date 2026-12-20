package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the authenticator correctly stores and returns the
     * username and password supplied to the constructor.
     */
    @Test
    public void testGetPasswordAuthentication_normalCredentials() {
        String user = "alice";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null", pa);
        assertEquals("Username should be returned unchanged", user, pa.getUserName());
        assertArrayEquals("Password should be returned unchanged",
                pass.toCharArray(), pa.getPassword());
    }

    /**
     * Verify that empty strings are handled the same way as normal strings.
     */
    @Test
    public void testGetPasswordAuthentication_emptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("", pa.getUserName());
        assertArrayEquals(new char[0], pa.getPassword());
    }

    /**
     * Verify that null values are passed through without causing NPEs.
     * The jakarta.mail.PasswordAuthentication constructor accepts nulls,
     * and its getters return null accordingly.
     */
    @Test
    public void testGetPasswordAuthentication_nullValues() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertNull("Username should be null", pa.getUserName());
        assertNull("Password should be null", pa.getPassword());
    }

    /**
     * Ensure that each call to {@code getPasswordAuthentication()} returns a
     * new {@link PasswordAuthentication} instance (i.e., not the same object).
     */
    @Test
    public void testGetPasswordAuthentication_multipleCallsReturnDistinctObjects() {
        LoginAuthenticator authenticator = new LoginAuthenticator("bob", "pwd");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Each call should return a new instance", first, second);
        // The content of both objects must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertArrayEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Verify that the class really extends {@link jakarta.mail.Authenticator}.
     */
    @Test
    public void testIsSubclassOfAuthenticator() {
        LoginAuthenticator authenticator = new LoginAuthenticator("u", "p");
        assertTrue("LoginAuthenticator should be an Authenticator",
                authenticator instanceof jakarta.mail.Authenticator);
    }
}
