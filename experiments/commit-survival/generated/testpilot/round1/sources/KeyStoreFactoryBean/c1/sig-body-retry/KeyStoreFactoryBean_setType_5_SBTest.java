package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class KeyStoreFactoryBean_setType_5_SBTest {

    @Test
    public void testSetType() {
        // Arrange: create a new instance of the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a specific type
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // Assert: verify that the type was stored correctly.
        // First try to use a public getter (if it exists) via reflection.
        try {
            Method getTypeMethod = KeyStoreFactoryBean.class.getMethod("getType");
            Object actual = getTypeMethod.invoke(bean);
            assertEquals("The type set via setType should be returned by getType", expectedType, actual);
        } catch (NoSuchMethodException e) {
            // No public getter – fall back to accessing the private field directly.
            try {
                Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
                typeField.setAccessible(true);
                Object actual = typeField.get(bean);
                assertEquals("The type set via setType should be stored in the private field", expectedType, actual);
            } catch (Exception reflectionEx) {
                fail("Unable to verify the type field: " + reflectionEx);
            }
        } catch (Exception unexpected) {
            // Any other reflection‑related exception should cause the test to fail.
            fail("Unexpected exception while invoking getType(): " + unexpected);
        }
    }
}
