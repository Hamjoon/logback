package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;

import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that a normal username/password pair is stored and returned correctly.
     */
    @Test
    public void testGetPasswordAuthentication_normalValues() {
        String user = "testUser";
        String pass = "s3cr3t";

        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the constructor", user, pa.getUserName());
        assertEquals("Password should match the one supplied to the constructor", pass, pa.getPassword());
    }

    /**
     * Verify that empty strings are handled correctly.
     */
    @Test
    public void testGetPasswordAuthentication_emptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("", pa.getUserName());
        assertEquals("", pa.getPassword());
    }

    /**
     * Verify that null values are allowed and propagated.
     */
    @Test
    public void testGetPasswordAuthentication_nullValues() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertNull("Username should be null when constructed with null", pa.getUserName());
        assertNull("Password should be null when constructed with null", pa.getPassword());
    }

    /**
     * Verify that two distinct LoginAuthenticator instances do not share mutable state.
     */
    @Test
    public void testMultipleInstancesIndependence() {
        LoginAuthenticator auth1 = new LoginAuthenticator("user1", "pass1");
        LoginAuthenticator auth2 = new LoginAuthenticator("user2", "pass2");

        PasswordAuthentication pa1 = auth1.getPasswordAuthentication();
        PasswordAuthentication pa2 = auth2.getPasswordAuthentication();

        assertNotSame("PasswordAuthentication objects should be distinct", pa1, pa2);
        assertEquals("First instance username mismatch", "user1", pa1.getUserName());
        assertEquals("First instance password mismatch", "pass1", pa1.getPassword());

        assertEquals("Second instance username mismatch", "user2", pa2.getUserName());
        assertEquals("Second instance password mismatch", "pass2", pa2.getPassword());
    }

    /**
     * Verify that the authenticator can be used through the Authenticator API.
     * The Authenticator class calls the protected getPasswordAuthentication method,
     * which is overridden as public in LoginAuthenticator, so a direct call works.
     */
    @Test
    public void testAuthenticatorInheritance() {
        LoginAuthenticator authenticator = new LoginAuthenticator("inheritUser", "inheritPass");
        // Direct call to the public method (which also satisfies the Authenticator contract)
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull(pa);
        assertEquals("inheritUser", pa.getUserName());
        assertEquals("inheritPass", pa.getPassword());
    }

    /**
     * Verify that calling getPasswordAuthentication repeatedly returns new instances
     * (i.e., it does not cache the PasswordAuthentication object).
     */
    @Test
    public void testGetPasswordAuthentication_returnsNewInstanceEachCall() {
        LoginAuthenticator authenticator = new LoginAuthenticator("repeatUser", "repeatPass");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        assertNotSame("Each call should return a new PasswordAuthentication instance", first, second);
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }
}
