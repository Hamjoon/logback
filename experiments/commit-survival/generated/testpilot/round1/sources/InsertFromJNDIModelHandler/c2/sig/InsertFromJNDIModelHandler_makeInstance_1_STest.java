package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.InsertFromJNDIModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.JNDIUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.ModelUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the static factory method {@code InsertFromJNDIModelHandler.makeInstance}.
 * The test verifies that the method returns a non‑null {@link ModelHandlerBase}
 * implementation whose concrete class name contains the expected handler name.
 */
public class InsertFromJNDIModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() {
        // Arrange: create mocks for the required collaborators.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method.
        ModelHandlerBase handler = InsertFromJNDIModelHandler.makeInstance(mockContext, mockInterpretationContext);

        // Assert: the handler must be non‑null.
        assertNotNull("makeInstance should never return null", handler);

        // Assert: the returned object must be a subclass of ModelHandlerBase.
        assertTrue("Returned object must be a ModelHandlerBase", handler instanceof ModelHandlerBase);

        // Assert: the concrete class name should contain the handler's simple name.
        String className = handler.getClass().getSimpleName();
        assertThat("Handler implementation class name should contain 'InsertFromJNDIModelHandler'",
                className, Matchers.containsString("InsertFromJNDIModelHandler"));
    }
}
