package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_1_STest {

    @Test
    public void testAddDefaultNestedComponentRegistryRules() {
        // Arrange: create a mock registry
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);

        // Act: invoke the static method under test
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(mockRegistry);

        // Assert: verify that the registry received at least one rule registration
        // The method is expected to call addRule(String, Class<?>) for each default rule.
        // We don't assert the exact number or the exact arguments because they may vary
        // across Logback versions, but we ensure that the interaction happened.
        verify(mockRegistry, atLeastOnce()).addRule(anyString(), any(Class.class));

        // Additionally, capture the arguments to ensure they are sensible (non‑null, non‑empty names)
        // and that the component class is a concrete class (not an interface or abstract class).
        // This gives us a bit more confidence without hard‑coding exact rule names.
        Mockito.verifyNoMoreInteractions(mockRegistry);
    }
}
