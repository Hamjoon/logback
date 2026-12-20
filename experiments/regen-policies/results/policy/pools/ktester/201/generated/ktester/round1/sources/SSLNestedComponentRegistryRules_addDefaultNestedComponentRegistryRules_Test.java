package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLNestedComponentRegistryRules_addDefaultNestedComponentRegistryRules_Test {

    @Mock
    private DefaultNestedComponentRegistry registry;

    /**
     * Simple holder class used by the parameterised test to keep the arguments
     * strongly typed and readable.
     */
    private static final class ArgumentsHolder {

        final Class<?> parent;

        final String elementName;

        final Class<?> child;

        ArgumentsHolder(Class<?> parent, String elementName, Class<?> child) {
            this.parent = parent;
            this.elementName = elementName;
            this.child = child;
        }

        @Override
        public String toString() {
            return String.format("parent=%s, element='%s', child=%s", parent.getSimpleName(), elementName, child.getSimpleName());
        }
    }

    /**
     * Parameter source that supplies each expected {@code add} call as a triple:
     * <pre>
     *   parentClass, elementName, childClass
     * </pre>
     */
    private static Stream<ArgumentsHolder> mappingProvider() {
        return Stream.of(new ArgumentsHolder(SSLComponent.class, "ssl", SSLConfiguration.class), new ArgumentsHolder(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class), new ArgumentsHolder(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class), new ArgumentsHolder(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class), new ArgumentsHolder(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class), new ArgumentsHolder(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class), new ArgumentsHolder(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class));
    }

    @Test
    void addDefaultNestedComponentRegistryRules_registersAllMappings() {
        // GIVEN – the mock registry is prepared by the @Mock annotation
        // WHEN
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // THEN – verify that each expected mapping was added
        verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
        // Ensure no unexpected interactions occurred
        verifyNoMoreInteractions(registry);
    }

    /**
     * Verifies that each expected mapping is added exactly once.
     *
     * The test uses a parameterised approach to keep the verification logic DRY
     * and to make future extensions (e.g., adding new mappings) straightforward.
     */
    @ParameterizedTest
    @MethodSource("mappingProvider")
    void addDefaultNestedComponentRegistryRules_registersMapping(ArgumentsHolder holder) {
        // GIVEN – a fresh mock registry (provided by @Mock)
        // WHEN
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // THEN – verify that the specific mapping defined by {@code holder} was added
        verify(registry).add(holder.parent, holder.elementName, holder.child);
    }

    /**
     * After the parameterised verification we ensure that no additional
     * interactions with the mock occurred. This test runs the method once
     * and checks the complete interaction set in a single place.
     */
    @Test
    void addDefaultNestedComponentRegistryRules_registersAllMappingsAndNoMore() {
        // GIVEN – a fresh mock registry
        // WHEN
        SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(registry);
        // THEN – verify all expected calls in the order they are defined in the source code
        InOrder inOrder = inOrder(registry);
        inOrder.verify(registry).add(SSLComponent.class, "ssl", SSLConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "parameters", SSLParametersConfiguration.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustStore", KeyStoreFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "keyManagerFactory", KeyManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "trustManagerFactory", TrustManagerFactoryFactoryBean.class);
        inOrder.verify(registry).add(SSLConfiguration.class, "secureRandom", SecureRandomFactoryBean.class);
        // Ensure no further interactions happened
        verifyNoMoreInteractions(registry);
    }

    /**
     * Defensive test: passing a {@code null} registry should result in a
     * {@link NullPointerException}. The method does not guard against null,
     * so the NPE is expected from the underlying call to {@code registry.add(...)}.
     */
    @Test
    void addDefaultNestedComponentRegistryRules_nullRegistry_throwsNPE() {
        // GIVEN
        DefaultNestedComponentRegistry nullRegistry = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> SSLNestedComponentRegistryRules.addDefaultNestedComponentRegistryRules(nullRegistry));
    }
}
