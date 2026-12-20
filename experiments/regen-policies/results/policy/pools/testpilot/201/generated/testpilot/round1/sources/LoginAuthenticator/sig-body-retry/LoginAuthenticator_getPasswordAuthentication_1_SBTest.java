package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticator_getPasswordAuthentication_1_SBTest {

    @Test
    public void testGetPasswordAuthentication() {
        // Arrange: create an authenticator with known credentials
        String expectedUser = "testUser";
        String expectedPass = "testPass";
        LoginAuthenticator authenticator = new LoginAuthenticator(expectedUser, expectedPass);

        // Act: invoke the method under test
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Assert: verify the returned PasswordAuthentication contains the expected data
        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the authenticator",
                     expectedUser, pa.getUserName());
        assertArrayEquals("Password char array should match the one supplied to the authenticator",
                          expectedPass.toCharArray(), pa.getPassword());
    }
}
