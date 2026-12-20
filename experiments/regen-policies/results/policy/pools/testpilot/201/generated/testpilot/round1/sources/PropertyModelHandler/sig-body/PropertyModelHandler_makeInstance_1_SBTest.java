package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PropertyModelHandler#makeInstance(Context, ModelInterpretationContext)}.
 */
public class PropertyModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required parameters
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and is of the expected type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Additional sanity check: the handler should retain the supplied Context.
        // PropertyModelHandler inherits the protected field 'context' from ModelHandlerBase.
        // We verify it via reflection to avoid relying on package‑private accessors.
        try {
            java.lang.reflect.Field ctxField = PropertyModelHandler.class.getSuperclass()
                    .getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the supplied Context", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify stored Context via reflection: " + e.getMessage());
        }
    }
}
