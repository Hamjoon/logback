package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the {@link ModelInterpretationContext#getDefaultNestedComponentRegistry()} method.
 *
 * The original test tried to use a non‑existent constructor.  The real
 * {@code ModelInterpretationContext} only provides constructors that accept a
 * {@link Context} (and optionally a second {@code Object} argument).  This
 * fixed version uses the public {@code ModelInterpretationContext(Context)}
 * constructor, then verifies that the registry returned by the getter is
 * non‑null and that repeated calls return the same instance.
 */
public class ModelInterpretationContext_getDefaultNestedComponentRegistry_21_STest {

    @Test
    public void testGetDefaultNestedComponentRegistry() {
        // Arrange: mock the only required constructor argument
        Context mockContext = Mockito.mock(Context.class);

        // Act: create the class under test using the valid constructor
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Retrieve the registry via the method under test
        DefaultNestedComponentRegistry registry1 = mic.getDefaultNestedComponentRegistry();

        // Assert: the returned instance is not null
        assertNotNull("The registry should be instantiated", registry1);
        // Additionally, verify it is not null using Hamcrest (defensive check)
        assertThat(registry1, Matchers.notNullValue());

        // Verify that subsequent calls return the same instance (cached)
        DefaultNestedComponentRegistry registry2 = mic.getDefaultNestedComponentRegistry();
        assertSame("Subsequent calls should return the same registry instance",
                registry1, registry2);
    }
}
