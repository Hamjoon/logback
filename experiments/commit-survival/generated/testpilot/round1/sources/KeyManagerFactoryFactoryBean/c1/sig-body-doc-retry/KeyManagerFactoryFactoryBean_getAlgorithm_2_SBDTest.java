package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ssl.KeyManagerFactory;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link KeyManagerFactoryFactoryBean#getAlgorithm()}.
 */
public class KeyManagerFactoryFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() throws Exception {
        // Create the bean under test
        KeyManagerFactoryFactoryBean bean = new KeyManagerFactoryFactoryBean();

        // 1. When no algorithm is configured the default algorithm should be returned
        String expectedDefault = KeyManagerFactory.getDefaultAlgorithm();
        assertEquals("Default algorithm should be returned when none is set",
                     expectedDefault, bean.getAlgorithm());

        // 2. When an algorithm is explicitly configured it should be returned
        String customAlg = "CustomAlg";

        // Try to use a public setter if it exists; otherwise fall back to reflection on the field
        try {
            Method setter = KeyManagerFactoryFactoryBean.class.getMethod("setAlgorithm", String.class);
            setter.invoke(bean, customAlg);
        } catch (NoSuchMethodException nsme) {
            // No public setter – set the private field directly
            Field algField = KeyManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
            algField.setAccessible(true);
            algField.set(bean, customAlg);
        }

        assertEquals("Explicitly set algorithm should be returned",
                     customAlg, bean.getAlgorithm());
    }
}
