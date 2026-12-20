package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.NestedComponentRegistry;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertySetter_getClassNameViaImplicitRules_10_STest {

    /**
     * A simple dummy component used only for the purpose of this test.
     */
    public static class DummyComponent {
        // no‑op
    }

    @Test
    public void testGetClassNameViaImplicitRules() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // PropertySetter needs a BeanDescriptionCache (not a Context) in the
        // Logback version used for the compilation of this test.
        BeanDescriptionCache mockCache = Mockito.mock(BeanDescriptionCache.class);

        // The target object on which PropertySetter would normally operate – it
        // is irrelevant for this particular test.
        Object dummyTarget = new Object();

        // Create the PropertySetter instance under test.
        PropertySetter setter = new PropertySetter(dummyTarget, mockCache);

        // Mock a NestedComponentRegistry that knows an implicit rule mapping the
        // element name "dummy" to DummyComponent.
        NestedComponentRegistry registry = Mockito.mock(NestedComponentRegistry.class);
        Mockito.when(registry.getImplicitComponentClass("dummy"))
               .thenReturn(DummyComponent.class);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        // The aggregation type is not used by the code path we are testing,
        // therefore we can safely pass {@code null}.
        Class<?> result = setter.getClassNameViaImplicitRules(
                "dummy",
                null,               // aggregation type – not needed for this test
                registry);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertNotNull("The method should return a non‑null class for a known implicit rule", result);
        assertEquals("The returned class should match the class registered in the registry",
                DummyComponent.class, result);
    }
}
