package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticator_getPasswordAuthentication_1_SBTest {

    @Test
    public void testGetPasswordAuthentication() {
        // Arrange: create an authenticator with known credentials
        String username = "testUser";
        String password = "secretPass";
        LoginAuthenticator authenticator = new LoginAuthenticator(username, password);

        // Act: invoke the method under test
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Assert: verify that the returned object contains the expected data
        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match", username, pa.getUserName());
        assertArrayEquals("Password should match", password.toCharArray(), pa.getPassword());
    }
}
