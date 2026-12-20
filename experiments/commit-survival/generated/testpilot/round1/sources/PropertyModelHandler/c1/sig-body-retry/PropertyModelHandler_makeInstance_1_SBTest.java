package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.InterpretationContext;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModelHandler#makeInstance(Context, InterpretationContext)}.
 */
public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockInterpretationContext = Mockito.mock(InterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockInterpretationContext);

        // Assert: a non‑null handler of the correct concrete type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertThat(handler, instanceOf(PropertyModelHandler.class));

        // Additional sanity check: the handler should retain the supplied Context.
        // The Context field is defined in the superclass ModelHandlerBase as a protected member.
        // Use reflection to verify the field value without breaking encapsulation.
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object actualContext = ctxField.get(handler);
            assertSame("The handler must keep the supplied Context instance", mockContext, actualContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying the stored Context: " + e.getMessage());
        }
    }
}
