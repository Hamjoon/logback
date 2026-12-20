package ch.qos.logback.core.net;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.LoginAuthenticator;
import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    @Test
    public void testGetPasswordAuthenticationReturnsExactCredentials() {
        String user = "alice";
        String pass = "s3cr3t";
        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Username should match the one supplied to the authenticator", user, pa.getUserName());
        assertArrayEquals("Password char array should match the one supplied to the authenticator",
                pass.toCharArray(), pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthenticationWithNullValues() {
        LoginAuthenticator authenticator = new LoginAuthenticator(null, null);

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertNull("Username should be null when authenticator is constructed with null username", pa.getUserName());
        assertNull("Password char array should be null when authenticator is constructed with null password", pa.getPassword());
    }

    @Test
    public void testGetPasswordAuthenticationWithEmptyStrings() {
        LoginAuthenticator authenticator = new LoginAuthenticator("", "");

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Empty username should be preserved", "", pa.getUserName());
        assertArrayEquals("Empty password should be preserved as empty char array",
                new char[0], pa.getPassword());
    }

    @Test
    public void testMultipleCallsReturnDistinctPasswordAuthenticationObjects() {
        LoginAuthenticator authenticator = new LoginAuthenticator("bob", "pwd");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        // Ensure they are different instances
        assertNotSame("Each call should return a new PasswordAuthentication instance", first, second);

        // But the content must be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertArrayEquals(first.getPassword(), second.getPassword());
    }

    @Test
    public void testPasswordArrayIsIndependentBetweenCalls() {
        LoginAuthenticator authenticator = new LoginAuthenticator("charlie", "initial");

        PasswordAuthentication first = authenticator.getPasswordAuthentication();
        char[] mutable = first.getPassword();
        mutable[0] = 'X'; // mutate the returned array

        // Obtain a fresh authentication object
        PasswordAuthentication second = authenticator.getPasswordAuthentication();

        // The second object's password should not reflect the mutation performed on the first
        assertArrayEquals("Password from a new call must not be affected by previous mutations",
                "initial".toCharArray(), second.getPassword());
    }

    @Test
    public void testCredentialsContainingSpecialCharacters() {
        String user = "user!@# $%^&*()_+|";
        String pass = "p@ssw0rd!~`[]{};':\",.<>/?\\|";
        LoginAuthenticator authenticator = new LoginAuthenticator(user, pass);

        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        assertEquals("Username with special characters should be preserved", user, pa.getUserName());
        assertArrayEquals("Password with special characters should be preserved",
                pass.toCharArray(), pa.getPassword());
    }
}
