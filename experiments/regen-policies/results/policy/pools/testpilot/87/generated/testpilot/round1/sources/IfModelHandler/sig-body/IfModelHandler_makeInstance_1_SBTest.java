package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code IfModelHandler.makeInstance}.
 */
public class IfModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mock collaborators
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockMic = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockMic);

        // Assert: the returned handler is not null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertThat("Handler should be an instance of IfModelHandler",
                handler, instanceOf(IfModelHandler.class));

        // Optional deeper check: verify that the handler holds the same Context instance.
        // This uses reflection because the Context field is protected in ModelHandlerBase.
        try {
            java.lang.reflect.Field ctxField = ModelHandlerBase.class.getDeclaredField("context");
            ctxField.setAccessible(true);
            Object storedContext = ctxField.get(handler);
            assertSame("Handler should store the supplied Context", mockContext, storedContext);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist or is inaccessible, fail the test – this indicates a
            // change in the implementation contract.
            fail("Unable to verify stored Context via reflection: " + e.getMessage());
        }
    }
}
