package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.TrustManagerFactoryFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link TrustManagerFactoryFactoryBean#getProvider()}.
 */
public class TrustManagerFactoryFactoryBean_getProvider_4_SBDTest {

    @Test
    public void testGetProvider() throws Exception {
        // Arrange: create the bean instance
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();

        // Use reflection to set the private 'provider' field to a known value
        Field providerField = TrustManagerFactoryFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String expectedProvider = "MyTestProvider";
        providerField.set(bean, expectedProvider);

        // Act: retrieve the provider via the public getter
        String actualProvider = bean.getProvider();

        // Assert: the getter should return the value we set
        assertEquals("The provider returned by getProvider() should match the value set via reflection",
                     expectedProvider, actualProvider);
    }
}
