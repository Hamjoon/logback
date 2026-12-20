package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SecureRandomFactoryBean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.security.SecureRandom;
import java.security.Provider;

/**
 * Tests for {@link SecureRandomFactoryBean#setProvider(String)}.
 */
public class SecureRandomFactoryBean_setProvider_5_SBDTest {

    @Test
    public void testSetProvider() throws Exception {
        // Arrange: create the bean and define a known JCA provider name.
        SecureRandomFactoryBean bean = new SecureRandomFactoryBean();
        String expectedProvider = "SUN"; // "SUN" is guaranteed to exist on the JDK used for the tests.

        // Act: set the provider.
        bean.setProvider(expectedProvider);

        // Assert 1: the private field 'provider' must contain the value we set.
        Field providerField = SecureRandomFactoryBean.class.getDeclaredField("provider");
        providerField.setAccessible(true);
        String actualProvider = (String) providerField.get(bean);
        assertEquals("The provider field should be set to the supplied value.", expectedProvider, actualProvider);

        // Assert 2: the bean should now create a SecureRandom instance that uses the requested provider.
        // The SecureRandomFactoryBean exposes the created instance via getSecureRandom().
        SecureRandom secureRandom = bean.getSecureRandom(); // Adjusted to the actual API.
        assertNotNull("SecureRandom instance should not be null after setting a valid provider.", secureRandom);

        Provider actualJcaProvider = secureRandom.getProvider();
        assertNotNull("The SecureRandom instance must have a non‑null provider.", actualJcaProvider);
        assertThat("SecureRandom should be created with the requested JCA provider.",
                actualJcaProvider.getName(), Matchers.is(expectedProvider));
    }
}
