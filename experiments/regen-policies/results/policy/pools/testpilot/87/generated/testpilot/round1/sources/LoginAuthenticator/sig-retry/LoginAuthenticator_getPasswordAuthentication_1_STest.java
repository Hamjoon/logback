package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import jakarta.mail.PasswordAuthentication;
import java.lang.reflect.Field;

/**
 * Tests for {@link LoginAuthenticator#getPasswordAuthentication()}.
 * The test covers both the happy‑path (username/password set) and the
 * fallback case where no credentials are supplied.
 */
public class LoginAuthenticator_getPasswordAuthentication_1_STest {

    @Test
    public void testGetPasswordAuthentication() throws Exception {
        // --------------------------------------------------------------------
        // 1. When username and password are supplied the method must return a
        //    non‑null PasswordAuthentication containing the same values.
        // --------------------------------------------------------------------
        // The class only provides a constructor that takes username and password,
        // so we start with dummy values and then replace them via reflection.
        LoginAuthenticator authenticator = new LoginAuthenticator("dummyUser", "dummyPass");

        // Use reflection to inject the private fields (the class does not expose
        // a public setter for the credentials).
        Field userField = LoginAuthenticator.class.getDeclaredField("username");
        userField.setAccessible(true);
        userField.set(authenticator, "testUser");

        Field passField = LoginAuthenticator.class.getDeclaredField("password");
        passField.setAccessible(true);
        passField.set(authenticator, "secretPass");

        // Invoke the method under test
        PasswordAuthentication pa = authenticator.getPasswordAuthentication();

        // Verify the result
        assertNotNull("PasswordAuthentication should not be null when credentials are set", pa);
        assertEquals("Username should match the injected value", "testUser", pa.getUserName());
        assertArrayEquals("Password should match the injected value",
                "secretPass".toCharArray(), pa.getPassword());

        // --------------------------------------------------------------------
        // 2. When no credentials are supplied the method should return null.
        // --------------------------------------------------------------------
        userField.set(authenticator, null);
        passField.set(authenticator, null);

        PasswordAuthentication paNull = authenticator.getPasswordAuthentication();
        assertNull("PasswordAuthentication should be null when no credentials are set", paNull);
    }
}
