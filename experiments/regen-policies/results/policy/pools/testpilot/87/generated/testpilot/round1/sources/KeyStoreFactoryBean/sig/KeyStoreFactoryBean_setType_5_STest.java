package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyStoreFactoryBean#setType(String)}.
 * The test verifies that the supplied type string is stored correctly
 * and that a {@code null} argument is rejected with an {@link IllegalArgumentException}.
 */
public class KeyStoreFactoryBean_setType_5_STest {

    @Test
    public void testSetType() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal usage – the type should be stored unchanged.
        // -----------------------------------------------------------------
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // The field that holds the type is private; use reflection to read it.
        Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
        typeField.setAccessible(true);
        String actualType = (String) typeField.get(bean);
        assertEquals("The type set via setType should be stored in the bean", expectedType, actualType);

        // -----------------------------------------------------------------
        // 2. Defensive usage – passing null must result in IllegalArgumentException.
        // -----------------------------------------------------------------
        try {
            bean.setType(null);
            fail("Calling setType(null) should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected – optionally verify the message
            assertTrue(e.getMessage().contains("type"));
        }
    }
}
