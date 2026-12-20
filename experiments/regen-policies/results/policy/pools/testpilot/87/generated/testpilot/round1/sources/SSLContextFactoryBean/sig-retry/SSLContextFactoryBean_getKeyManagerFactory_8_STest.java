package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.Context;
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
    public void testGetKeyManagerFactory() throws Exception {
        // Arrange: create the bean and configure a custom algorithm
        SSLContextFactoryBean bean = new SSLContextFactoryBean();

        // SSLContextFactoryBean expects a Context for logging; a mock is sufficient.
        Context mockContext = Mockito.mock(Context.class);
        bean.setContext(mockContext);

        // Set a non‑default algorithm to be able to verify that the value is propagated.
        String customAlgorithm = "MyCustomAlgorithm";
        bean.setKeyManagerFactoryAlgorithm(customAlgorithm);

        // Act: obtain the nested KeyManagerFactoryFactoryBean
        Object kmfFactoryBean = bean.getKeyManagerFactory();

        // Assert: the returned object must be non‑null.
        assertNotNull("The KeyManagerFactoryFactoryBean should not be null", kmfFactoryBean);

        // Verify that the returned object is an instance of the (non‑public) inner factory bean.
        Class<?> innerClass = Class.forName(
                "ch.qos.logback.core.net.ssl.SSLContextFactoryBean$KeyManagerFactoryFactoryBean");
        assertThat("Returned object should be an instance of the nested factory bean",
                kmfFactoryBean, Matchers.instanceOf(innerClass));

        // Verify that the algorithm configured on the outer bean is correctly set on the inner bean.
        Field algorithmField = innerClass.getDeclaredField("algorithm");
        algorithmField.setAccessible(true);
        Object algorithmValue = algorithmField.get(kmfFactoryBean);
        assertEquals("The algorithm should be propagated to the inner factory bean",
                customAlgorithm, algorithmValue);
    }
}
