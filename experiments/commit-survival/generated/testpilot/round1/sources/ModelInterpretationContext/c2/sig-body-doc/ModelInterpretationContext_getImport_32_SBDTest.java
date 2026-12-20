package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#getImport(String)}.
 */
public class ModelInterpretationContext_getImport_32_SBDTest {

    @Test
    public void testGetImport() {
        // Mock the collaborators required by the constructor.
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        PropertyContainer mockPropertyContainer = Mockito.mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanCache = Mockito.mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = Mockito.mock(DefaultNestedComponentRegistry.class);

        // Create the instance under test.
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanCache,
                mockRegistry
        );

        // Register a known import.
        mic.addImport("knownStem", "com.example.KnownClass");

        // 1. Known stem should return the fully‑qualified class name.
        assertEquals("com.example.KnownClass", mic.getImport("knownStem"));

        // 2. Unknown stem should be returned unchanged.
        String unknownStem = "someOtherStem";
        assertEquals(unknownStem, mic.getImport(unknownStem));

        // 3. Null argument should return null.
        assertNull(mic.getImport(null));
    }
}
