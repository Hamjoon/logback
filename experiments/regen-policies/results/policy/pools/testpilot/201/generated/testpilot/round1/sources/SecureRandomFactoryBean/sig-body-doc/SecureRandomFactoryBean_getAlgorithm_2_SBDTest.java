package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

public class SecureRandomFactoryBean_getAlgorithm_2_SBDTest {

    @Test
    public void testGetAlgorithm() {
        // Create the bean with no algorithm configured
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();

        // 1. When no algorithm is set, the default defined in SSL should be returned
        assertEquals("When algorithm is null the default should be returned",
                SSL.DEFAULT_SECURE_RANDOM_ALGORITHM,
                bean.getAlgorithm());

        // 2. Set a custom algorithm via reflection (the field is private in the bean)
        final String customAlgorithm = "MyCustomAlgo";
        try {
            java.lang.reflect.Field algorithmField = SecureRandomFactoryBean.class
                    .getDeclaredField("algorithm");
            algorithmField.setAccessible(true);
            algorithmField.set(bean, customAlgorithm);
        } catch (Exception e) {
            fail("Unable to set custom algorithm on SecureRandomFactoryBean: " + e);
        }

        // Verify that the bean now returns the custom algorithm
        assertEquals("After setting a custom algorithm it should be returned",
                customAlgorithm,
                bean.getAlgorithm());
    }
}
