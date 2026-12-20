package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticator_getPasswordAuthentication_1_STest {

    @Test
    public void testGetPasswordAuthentication() {
        // Scenario 1: both username and password are supplied
        LoginAuthenticator authWithCreds = new LoginAuthenticator("testUser", "s3cr3t");
        PasswordAuthentication pa = authWithCreds.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null when username is set", pa);
        assertEquals("Username should match the one supplied to the authenticator",
                "testUser", pa.getUserName());
        assertArrayEquals("Password should match the one supplied to the authenticator",
                "s3cr3t".toCharArray(), pa.getPassword());

        // Scenario 2: username is null (password may be non‑null)
        LoginAuthenticator authNoUser = new LoginAuthenticator(null, "anyPassword");
        PasswordAuthentication paNull = authNoUser.getPasswordAuthentication();

        assertNull("PasswordAuthentication should be null when username is not set", paNull);
    }
}
