package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /**
     * Verify that the package‑private constructor correctly stores the
     * supplied username and password and that {@link LoginAuthenticator#getPasswordAuthentication()}
     * returns a {@link PasswordAuthentication} containing the same values.
     */
    @Test
    public void shouldReturnAuthenticationWithProvidedCredentials() {
        String user = "alice";
        String pass = "s3cr3t";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);

        // direct field access is allowed because the test is in the same package
        assertEquals("username field must be set by constructor", user, auth.username);
        assertEquals("password field must be set by constructor", pass, auth.password);

        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null", pa);
        assertEquals("PasswordAuthentication username must match", user, pa.getUserName());
        assertEquals("PasswordAuthentication password must match", pass, pa.getPassword());
    }

    /**
     * Ensure that passing {@code null} for username and/or password does not
     * cause a NullPointerException and that the values are preserved in the
     * returned {@link PasswordAuthentication}.
     */
    @Test
    public void shouldHandleNullCredentialsGracefully() {
        LoginAuthenticator authBothNull = new LoginAuthenticator(null, null);
        PasswordAuthentication paBothNull = authBothNull.getPasswordAuthentication();
        assertNull("username should be null", paBothNull.getUserName());
        assertNull("password should be null", paBothNull.getPassword());

        LoginAuthenticator authUserNull = new LoginAuthenticator(null, "pwd");
        PasswordAuthentication paUserNull = authUserNull.getPasswordAuthentication();
        assertNull("username should be null", paUserNull.getUserName());
        assertEquals("password should be preserved", "pwd", paUserNull.getPassword());

        LoginAuthenticator authPassNull = new LoginAuthenticator("user", null);
        PasswordAuthentication paPassNull = authPassNull.getPasswordAuthentication();
        assertEquals("username should be preserved", "user", paPassNull.getUserName());
        assertNull("password should be null", paPassNull.getPassword());
    }

    /**
     * Verify that the authenticator does not share mutable state between
     * different instances.
     */
    @Test
    public void eachInstanceIsIndependent() {
        LoginAuthenticator first = new LoginAuthenticator("firstUser", "firstPass");
        LoginAuthenticator second = new LoginAuthenticator("secondUser", "secondPass");

        PasswordAuthentication paFirst = first.getPasswordAuthentication();
        PasswordAuthentication paSecond = second.getPasswordAuthentication();

        assertEquals("first instance username", "firstUser", paFirst.getUserName());
        assertEquals("first instance password", "firstPass", paFirst.getPassword());

        assertEquals("second instance username", "secondUser", paSecond.getUserName());
        assertEquals("second instance password", "secondPass", paSecond.getPassword());

        // sanity check – modifying the strings returned by PasswordAuthentication
        // cannot affect the original authenticator because Strings are immutable.
        String alteredUser = paFirst.getUserName() + "_altered";
        String alteredPass = paFirst.getPassword() + "_altered";

        // No side‑effects on the authenticator fields
        assertEquals("original username unchanged", "firstUser", first.username);
        assertEquals("original password unchanged", "firstPass", first.password);
        // The altered values are just local variables; they do not impact the authenticator
        assertEquals("local altered username", "firstUser_altered", alteredUser);
        assertEquals("local altered password", "firstPass_altered", alteredPass);
    }

    /**
     * Test with unusual characters (Unicode, whitespace, symbols) to ensure they
     * survive the round‑trip unchanged.
     */
    @Test
    public void shouldPreserveSpecialCharactersInCredentials() {
        String user = "用户😊\t\n\r ";
        String pass = "p@$$w0rd!#%&*()_+-=[]{}|;':\",.<>/?`~";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertEquals("Unicode and whitespace username must be preserved", user, pa.getUserName());
        assertEquals("All special characters in password must be preserved", pass, pa.getPassword());
    }

    /**
     * Verify that calling {@code getPasswordAuthentication()} multiple times
     * returns distinct {@link PasswordAuthentication} objects (no caching).
     */
    @Test
    public void getPasswordAuthenticationShouldReturnNewInstanceEachCall() {
        LoginAuthenticator auth = new LoginAuthenticator("bob", "builder");

        PasswordAuthentication firstCall = auth.getPasswordAuthentication();
        PasswordAuthentication secondCall = auth.getPasswordAuthentication();

        assertNotSame("Each call should produce a new PasswordAuthentication instance",
                firstCall, secondCall);

        // Both instances must contain the same data
        assertEquals(firstCall.getUserName(), secondCall.getUserName());
        assertEquals(firstCall.getPassword(), secondCall.getPassword());
    }
}
