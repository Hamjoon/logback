package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticator_getPasswordAuthentication_1_STest {

    @Test
    public void testGetPasswordAuthentication() {
        // ---- Scenario 1: both username and password are supplied via constructor ----
        String expectedUser = "testUser";
        String expectedPass = "testPass";

        LoginAuthenticator authenticator = new LoginAuthenticator(expectedUser, expectedPass);
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication should not be null when credentials are set", pa);
        assertEquals("Username should match the supplied value", expectedUser, pa.getUserName());
        assertArrayEquals("Password should match the supplied value",
                expectedPass.toCharArray(), pa.getPassword());

        // ---- Scenario 2: credentials are missing (null values) ----
        LoginAuthenticator authenticatorNoCreds = new LoginAuthenticator(null, null);
        PasswordAuthentication paMissing = authenticatorNoCreds.getPasswordAuthentication();

        assertNull("PasswordAuthentication should be null when credentials are absent", paMissing);
    }
}
