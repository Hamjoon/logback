package ch.qos.logback.core.net;

import jakarta.mail.PasswordAuthentication;
import org.junit.Test;
import static org.junit.Assert.*;

public class LoginAuthenticatorTest {

    /* -------------------------------------------------------------
     *  Basic functional test
     * ------------------------------------------------------------- */
    @Test
    public void basicGetPasswordAuthentication() {
        LoginAuthenticator auth = new LoginAuthenticator("user", "secret");
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertEquals("user", pa.getUserName());
        assertEquals("secret", pa.getPassword());
    }

    /* -------------------------------------------------------------
     *  Edge‑case / null handling tests
     * ------------------------------------------------------------- */
    @Test
    public void getPasswordAuthenticationWithNullUsername() {
        LoginAuthenticator auth = new LoginAuthenticator(null, "pwd");
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertNull(pa.getUserName());
        assertEquals("pwd", pa.getPassword());
    }

    @Test
    public void getPasswordAuthenticationWithNullPassword() {
        LoginAuthenticator auth = new LoginAuthenticator("user", null);
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertEquals("user", pa.getUserName());
        assertNull(pa.getPassword());
    }

    @Test
    public void getPasswordAuthenticationWithBothNull() {
        LoginAuthenticator auth = new LoginAuthenticator(null, null);
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertNull(pa.getUserName());
        assertNull(pa.getPassword());
    }

    @Test
    public void getPasswordAuthenticationWithEmptyStrings() {
        LoginAuthenticator auth = new LoginAuthenticator("", "");
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertEquals("", pa.getUserName());
        assertEquals("", pa.getPassword());
    }

    @Test
    public void getPasswordAuthenticationWithSpecialCharacters() {
        String user = "usérñämé";
        String pwd  = "p@ßw0rd!€";
        LoginAuthenticator auth = new LoginAuthenticator(user, pwd);
        PasswordAuthentication pa = auth.getPasswordAuthentication();
        assertEquals(user, pa.getUserName());
        assertEquals(pwd, pa.getPassword());
    }

    /* -------------------------------------------------------------
     *  Re‑entrancy / instance‑freshness test
     * ------------------------------------------------------------- */
    @Test
    public void getPasswordAuthenticationReturnsNewInstanceEachCall() {
        LoginAuthenticator auth = new LoginAuthenticator("u", "p");
        PasswordAuthentication first = auth.getPasswordAuthentication();
        PasswordAuthentication second = auth.getPasswordAuthentication();

        // The two objects must be distinct
        assertNotSame(first, second);

        // Their content must be identical
        assertEquals(first.getUserName(), second.getUserName());
        assertEquals(first.getPassword(), second.getPassword());
    }
}
