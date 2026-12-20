package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import org.junit.Test;
import static org.junit.Assert.*;
import jakarta.mail.PasswordAuthentication;   // <-- use the correct PasswordAuthentication class

public class LoginAuthenticator_getPasswordAuthentication_1_SBTest {

    @Test
    public void testGetPasswordAuthentication() {
        // Arrange: create an authenticator with known credentials
        String expectedUser = "testUser";
        String expectedPass = "s3cr3tP@ss";
        LoginAuthenticator authenticator = new LoginAuthenticator(expectedUser, expectedPass);

        // Act: obtain the PasswordAuthentication object
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Assert: the object is not null and contains the expected data
        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the authenticator",
                     expectedUser, pa.getUserName());
        assertArrayEquals("Password char array should match the one supplied to the authenticator",
                          expectedPass.toCharArray(), pa.getPassword());
    }
}
