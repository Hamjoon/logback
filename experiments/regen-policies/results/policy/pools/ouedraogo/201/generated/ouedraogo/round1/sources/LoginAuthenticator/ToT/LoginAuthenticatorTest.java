package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LoginAuthenticatorTest {

    /**
     * Typical case – verify that the authenticator returns a PasswordAuthentication
     * containing exactly the username and password supplied to the constructor.
     */
    @Test
    public void typicalCredentialsAreReturned() {
        String user = "john.doe";
        String pass = "s3cr3t";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertNotNull("PasswordAuthentication must not be null", pa);
        assertEquals("Username should be preserved", user, pa.getUserName());
        assertEquals("Password should be preserved", pass, pa.getPassword());
    }

    /**
     * Edge case – both username and password are null.
     * The JavaMail PasswordAuthentication class accepts null values, so the
     * authenticator should simply forward them.
     */
    @Test
    public void nullCredentialsAreHandled() {
        LoginAuthenticator auth = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertThat(pa.getUserName(), is(nullValue()));
        assertThat(pa.getPassword(), is(nullValue()));
    }

    /**
     * Edge case – empty strings for username and password.
     */
    @Test
    public void emptyStringCredentialsAreHandled() {
        LoginAuthenticator auth = new LoginAuthenticator("", "");
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertEquals("Empty username should be preserved", "", pa.getUserName());
        assertEquals("Empty password should be preserved", "", pa.getPassword());
    }

    /**
     * Edge case – username and password contain whitespace and special characters.
     */
    @Test
    public void specialCharactersInCredentialsArePreserved() {
        String user = " user \t\n\r";
        String pass = "p@$$w0rd!#%&*()_+-=[]{}|;':\",.<>/?`~";

        LoginAuthenticator auth = new LoginAuthenticator(user, pass);
        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertEquals("Username with whitespace should be preserved", user, pa.getUserName());
        assertEquals("Password with special chars should be preserved", pass, pa.getPassword());
    }

    /**
     * Verify that each call to getPasswordAuthentication returns a new instance.
     * This ensures callers cannot accidentally share mutable state.
     */
    @Test
    public void getPasswordAuthenticationReturnsNewInstanceEachCall() {
        LoginAuthenticator auth = new LoginAuthenticator("alice", "wonderland");

        PasswordAuthentication first = auth.getPasswordAuthentication();
        PasswordAuthentication second = auth.getPasswordAuthentication();

        assertNotSame("Each call should return a distinct PasswordAuthentication object", first, second);
        // The content must still be equal
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }

    /**
     * Since the fields are package‑private, a test in the same package can mutate them.
     * This test confirms that the authenticator reflects such mutations,
     * which is the current contract (no defensive copying of fields).
     */
    @Test
    public void mutableFieldsAffectReturnedAuthentication() {
        LoginAuthenticator auth = new LoginAuthenticator("originalUser", "originalPass");

        // Change the fields directly
        auth.username = "newUser";
        auth.password = "newPass";

        PasswordAuthentication pa = auth.getPasswordAuthentication();

        assertEquals("Modified username should be reflected", "newUser", pa.getUserName());
        assertEquals("Modified password should be reflected", "newPass", pa.getPassword());
    }
}
