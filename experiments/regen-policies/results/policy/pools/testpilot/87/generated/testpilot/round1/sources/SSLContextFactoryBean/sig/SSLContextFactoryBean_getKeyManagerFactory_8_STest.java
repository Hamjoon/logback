package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLContextFactoryBean;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLContextFactoryBean#getKeyManagerFactory()}.
 */
public class SSLContextFactoryBean_getKeyManagerFactory_8_STest {

    @Test
    public void testGetKeyManagerFactory() {
        // Arrange: create the bean and configure a custom algorithm
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // SSLContextFactoryBean expects a ContextAware for logging; a mock is sufficient.
        ContextAware mockContext = Mockito.mock(ContextAware.class);
        bean.setContext(mockContext);

        // Set a non‑default algorithm to be able to verify that the value is propagated.
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setKeyManagerFactoryAlgorithm(customAlgorithm);

        // Act: obtain the nested KeyManagerFactoryFactoryBean
        Object kmfFactoryBean = bean.getKeyManagerFactory();

        // Assert: the returned object must be non‑null and of the expected type.
        assertNotNull("The KeyManagerFactoryFactoryBean should not be null", kmfFactoryBean);
        assertThat("Returned object should be an instance of the nested factory bean",
                kmfFactoryBean, Matchers.instanceOf(SSLContextFactoryBean.KeyManagerFactoryFactoryBean.class));

        // Verify that the algorithm configured on the outer bean is correctly set on the inner bean.
        try {
            Field algorithmField = kmfFactoryBean.getClass().getDeclaredField("algorithm");
            algorithmField.setAccessible(true);
            Object algorithmValue = algorithmField.get(kmfFactoryBean);
            assertEquals("The algorithm should be propagated to the inner factory bean",
                    customAlgorithm, algorithmValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'algorithm' field of the inner factory bean: " + e);
        }
    }
}
