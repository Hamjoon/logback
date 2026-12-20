package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.security.NoSuchAlgorithmException;
import java.security.NoSuchProviderException;
import java.security.Provider;
import java.security.Security;
import javax.net.ssl.TrustManagerFactory;

public class TrustManagerFactoryFactoryBean_createTrustManagerFactory_1_SBDTest {

    @Test
    public void testCreateTrustManagerFactory() throws NoSuchAlgorithmException, NoSuchProviderException {
        // Arrange – bean with only algorithm set (no provider)
        TrustManagerFactoryFactoryBean bean = new TrustManagerFactoryFactoryBean();
        bean.setAlgorithm("PKIX");

        // Act – create factory without a provider
        TrustManagerFactory tmfDefault = bean.createTrustManagerFactory();

        // Assert – default provider is used and algorithm matches
        assertNotNull("TrustManagerFactory should not be null", tmfDefault);
        assertEquals("Algorithm should be PKIX", "PKIX", tmfDefault.getAlgorithm());

        // Arrange – set a concrete provider (use the first available provider)
        Provider firstProvider = Security.getProviders()[0];
        assertNotNull("There must be at least one security provider on the JVM", firstProvider);
        bean.setProvider(firstProvider.getName());

        // Act – create factory with the explicit provider
        TrustManagerFactory tmfWithProvider = bean.createTrustManagerFactory();

        // Assert – provider and algorithm are as expected
        assertNotNull("TrustManagerFactory with provider should not be null", tmfWithProvider);
        assertEquals("Algorithm should still be PKIX", "PKIX", tmfWithProvider.getAlgorithm());
        assertEquals("Provider name should match the one set on the bean",
                firstProvider.getName(),
                tmfWithProvider.getProvider().getName());
    }
}
