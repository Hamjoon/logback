package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange – use a real registry (no mocking needed)
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Act – register the default SSL‑related nested component rules
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);

        // Assert – the three rules that the Logback source registers must be present.
        // The exact component classes are part of the public API, so we can check them
        // directly. If Logback ever changes the rule names this test will fail, which is
        // desirable because the behaviour of the method under test has changed.
        assertNotNull("The \"ssl\" rule should be registered", registry.getComponentClass("ssl"));
        assertEquals("The \"ssl\" rule should map to SSLConfiguration",
                SSLConfiguration.class,
                registry.getComponentClass("ssl"));

        assertNotNull("The \"keyStore\" rule should be registered", registry.getComponentClass("keyStore"));
        assertEquals("The \"keyStore\" rule should map to KeyStoreFactoryBean",
                KeyStoreFactoryBean.class,
                registry.getComponentClass("keyStore"));

        assertNotNull("The \"trustStore\" rule should be registered", registry.getComponentClass("trustStore"));
        assertEquals("The \"trustStore\" rule should map to TrustStoreFactoryBean",
                TrustStoreFactoryBean.class,
                registry.getComponentClass("trustStore"));
    }
}
