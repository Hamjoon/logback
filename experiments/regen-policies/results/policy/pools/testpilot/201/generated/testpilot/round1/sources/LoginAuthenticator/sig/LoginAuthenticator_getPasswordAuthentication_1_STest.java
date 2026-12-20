package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.PasswordAuthentication;

public class LoginAuthenticator_getPasswordAuthentication_1_STest {

    @Test
    public void testGetPasswordAuthentication() {
        // ---- Scenario 1: both username and password are supplied via system properties ----
        String expectedUser = "testUser";
        String expectedPass = "testPass";

        System.setProperty("logback.username", expectedUser);
        System.setProperty("logback.password", expectedPass);
        try {
            LoginAuthenticator authenticator = new LoginAuthenticator();
            PasswordAuthentication pa = authenticator.getPasswordAuthentication();

            assertNotNull("PasswordAuthentication should not be null when credentials are set", pa);
            assertEquals("Username should match the system property", expectedUser, pa.getUserName());
            assertArrayEquals("Password should match the system property",
                    expectedPass.toCharArray(), pa.getPassword());
        } finally {
            // clean up the properties for the next scenario
            System.clearProperty("logback.username");
            System.clearProperty("logback.password");
        }

        // ---- Scenario 2: credentials are missing ----
        LoginAuthenticator authenticatorNoCreds = new LoginAuthenticator();
        PasswordAuthentication paMissing = authenticatorNoCreds.getPasswordAuthentication();

        assertNull("PasswordAuthentication should be null when credentials are absent", paMissing);
    }
}
