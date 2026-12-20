package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticator_getPasswordAuthentication_1_SBTest {

    @Test
    public void testGetPasswordAuthentication() {
        // Arrange – create an authenticator with known credentials
        String expectedUser = "testUser";
        String expectedPass = "s3cr3t";

        // The LoginAuthenticator in Logback has a constructor that accepts
        // the username and password as Strings.
        LoginAuthenticator authenticator = new LoginAuthenticator(expectedUser, expectedPass);

        // Act – invoke the method under test
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Assert – verify that the returned PasswordAuthentication contains the
        // same username and password that were supplied to the authenticator.
        assertNotNull("PasswordAuthentication should not be null", pa);
        assertEquals("Username should match the one supplied to the authenticator",
                     expectedUser, pa.getUserName());
        assertArrayEquals("Password should match the one supplied to the authenticator",
                          expectedPass.toCharArray(), pa.getPassword());
    }
}
