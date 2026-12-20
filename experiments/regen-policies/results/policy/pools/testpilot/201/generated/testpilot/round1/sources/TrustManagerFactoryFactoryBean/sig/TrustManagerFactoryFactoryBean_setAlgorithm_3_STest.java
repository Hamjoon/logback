package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBean_setAlgorithm_3_STest {

    @Test
    public void testSetAlgorithm() throws Exception {
        // Arrange: create the bean and choose a guaranteed‑available algorithm
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        String expectedAlgorithm = TrustManagerFactory.getDefaultAlgorithm();

        // Act: set the algorithm
        bean.setAlgorithm(expectedAlgorithm);

        // Assert: the private field "algorithm" now holds the value we set
        Field algorithmField = TrustManagerFactoryFactoryBean.class.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        assertEquals("Algorithm field should be set to the supplied value",
                     expectedAlgorithm, algorithmField.get(bean));

        // Act & Assert: the bean should now be able to produce a TrustManagerFactory instance
        Object tmf = bean.getObject(); // triggers afterPropertiesSet() internally
        assertNotNull("Factory should produce a non‑null TrustManagerFactory", tmf);
        assertTrue("Produced object must be a TrustManagerFactory",
                   tmf instanceof TrustManagerFactory);
    }
}
