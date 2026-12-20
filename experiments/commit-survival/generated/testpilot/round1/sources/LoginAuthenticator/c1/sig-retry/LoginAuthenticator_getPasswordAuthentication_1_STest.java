package ch.qos.logback.core.net;

import ch.qos.logback.core.net.LoginAuthenticator;
import org.junit.Test;
import static org.junit.Assert.*;
import jakarta.mail.PasswordAuthentication;

/**
 * Test for {@link LoginAuthenticator#getPasswordAuthentication()}.
 * The {@code LoginAuthenticator} is expected to return a {@link PasswordAuthentication}
 * containing the username and password supplied at construction time.
 */
public class LoginAuthenticator_getPasswordAuthentication_1_STest {

    @Test
    public void testGetPasswordAuthentication() {
        // Arrange: create an authenticator with known credentials
        String expectedUser = "testUser";
        String expectedPass = "s3cr3tP@ss";
        LoginAuthenticator authenticator = new LoginAuthenticator(expectedUser, expectedPass);

        // Act: invoke the method under test
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Assert: the returned PasswordAuthentication must contain the same credentials
        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the authenticator",
                     expectedUser, pa.getUserName());
        assertArrayEquals("Password should match the one supplied to the authenticator",
                          expectedPass.toCharArray(), pa.getPassword());
    }
}
