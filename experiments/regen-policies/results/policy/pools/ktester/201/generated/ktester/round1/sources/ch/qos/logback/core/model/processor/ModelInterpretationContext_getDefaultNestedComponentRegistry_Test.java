package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_getDefaultNestedComponentRegistry_Test {

    @Mock
    Context // mock Context – no real implementation required
    mockContext;

    /**
     * Verify that a freshly created {@link ModelInterpretationContext}
     * returns a non‑null {@link DefaultNestedComponentRegistry} and that
     * repeated calls return the same instance.
     */
    @Test
    void getDefaultNestedComponentRegistry_returnsSameInstance() {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);
        // Act
        DefaultNestedComponentRegistry registry1 = mic.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = mic.getDefaultNestedComponentRegistry();
        // Assert
        assertNotNull(registry1, "Registry should not be null on first call");
        assertSame(registry1, registry2, "Repeated calls must return the same instance");
    }

    /**
     * Verify that the copy‑constructor creates its own {@link DefaultNestedComponentRegistry}
     * instance (i.e. the registry objects are distinct). The internal state is duplicated
     * by {@code DefaultNestedComponentRegistry.duplicate(...)} – we only assert that the
     * two contexts do not share the same registry object.
     */
    @Test
    void copyConstructor_createsSeparateRegistryInstance()throws Exception {
        // Arrange
        ModelInterpretationContext original = new ModelInterpretationContext(mockContext);
        DefaultNestedComponentRegistry originalRegistry = original.getDefaultNestedComponentRegistry();
        // Use reflection to invoke a hypothetical copy‑constructor if it exists.
        // This block will only run when the constructor is present.
        ModelInterpretationContext copy;
        try {
            copy = ModelInterpretationContext.class.getDeclaredConstructor(ModelInterpretationContext.class).newInstance(original);
        } catch (NoSuchMethodException e) {
            // If the constructor does not exist, the test is intentionally skipped.
            Assumptions.assumeTrue(false, "Copy‑constructor not available");
            return;
        }
        // Act
        DefaultNestedComponentRegistry copyRegistry = copy.getDefaultNestedComponentRegistry();
        // Assert
        assertNotNull(copyRegistry, "Copied registry should not be null");
        assertNotSame(originalRegistry, copyRegistry, "Copy should have its own registry instance");
    }

    /**
     * Verify that two independent {@link ModelInterpretationContext} objects
     * each own a distinct {@link DefaultNestedComponentRegistry}. The registry
     * must not be shared across contexts.
     */
    @Test
    void getDefaultNestedComponentRegistry_distinctInstancesPerContext() {
        // Arrange: create two separate contexts. The same mock can be reused
        // because the registry does not depend on the Context's state.
        ModelInterpretationContext mic1 = new ModelInterpretationContext(mockContext);
        ModelInterpretationContext mic2 = new ModelInterpretationContext(mockContext);
        // Act
        DefaultNestedComponentRegistry registry1 = mic1.getDefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry registry2 = mic2.getDefaultNestedComponentRegistry();
        // Assert
        assertNotNull(registry1, "First context's registry should not be null");
        assertNotNull(registry2, "Second context's registry should not be null");
        assertNotSame(registry1, registry2, "Each ModelInterpretationContext must have its own registry instance");
    }
}