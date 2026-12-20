package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyStoreFactoryBean_setType_5_SBTest {

    @Test
    public void testSetType() {
        // Arrange: create a new instance of the bean
        KeyStoreFactoryBean bean = new KeyStoreFactoryBean();

        // Act: set a specific type
        String expectedType = "PKCS12";
        bean.setType(expectedType);

        // Assert: the type should be stored correctly
        // The bean provides a public getter for the type; if not, we fall back to reflection.
        try {
            // Prefer the public getter if it exists
            String actual = bean.getType();
            assertEquals("The type set via setType should be returned by getType", expectedType, actual);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Fallback to reflection when a getter is not available
            try {
                java.lang.reflect.Field typeField = KeyStoreFactoryBean.class.getDeclaredField("type");
                typeField.setAccessible(true);
                Object actual = typeField.get(bean);
                assertEquals("The type set via setType should be stored in the private field", expectedType, actual);
            } catch (Exception reflectionEx) {
                fail("Unable to verify the type field: " + reflectionEx);
            }
        }
    }
}
