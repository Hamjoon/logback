package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#getPassword()}.
 *
 * The test verifies that the method returns the value that is stored in the
 * private {@code password} field, regardless of how the field is populated.
 * It also checks the behaviour when the field is {@code null}. In this
 * implementation {@link KeyStoreFactoryBean} falls back to the default
 * password {@code "changeit"} when the internal field is {@code null}.
 */
public class KeyStoreFactoryBean_getPassword_8_STest {

    @Test
    public void testGetPassword() throws Exception {
        // Create the bean instance
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // --------------------------------------------------------------------
        // 1) When the password field is set to a non‑null value, getPassword()
        //    must return exactly that value.
        // --------------------------------------------------------------------
        Field passwordField = KeyStoreFactoryBean.class.getDeclaredField("password");
        passwordField.setAccessible(true);
        String expected = "s3cr3tP@ssw0rd";
        passwordField.set(bean, expected);

        String actual = bean.getPassword();
        assertEquals(
                "The password returned by getPassword() should match the value set via reflection.",
                expected,
                actual);

        // --------------------------------------------------------------------
        // 2) When the password field is null, getPassword() should return the
        //    default password defined by the bean (\"changeit\").
        // --------------------------------------------------------------------
        passwordField.set(bean, null);
        String defaultPassword = "changeit";
        assertEquals(
                "When the internal password field is null, getPassword() must return the default password.",
                defaultPassword,
                bean.getPassword());
    }
}
