package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class IfModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // -------------------------------------------------
        // 1) Successful creation when a valid condition is set
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIC = Mockito.mock(ModelInterpretationContext.class);

        // Build a minimal IfModel with a simple condition that evaluates to true
        IfModel validIfModel = new IfModel();
        // The IfModel API provides a setter for the condition attribute
        validIfModel.setCondition("true");

        // The handler obtains the current model from the interpretation context
        Mockito.when(mockIC.getModel()).thenReturn(validIfModel);

        // Invoke the static factory method
        ModelHandlerBase handler = IfModelHandler.makeInstance(mockContext, mockIC);

        // Verify that a non‑null handler of the expected concrete type is returned
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of IfModelHandler",
                handler instanceof IfModelHandler);

        // -------------------------------------------------
        // 2) Failure when the IfModel lacks a required condition attribute
        // -------------------------------------------------
        IfModel invalidIfModel = new IfModel(); // no condition set

        // Re‑program the mock to return the invalid model
        Mockito.when(mockIC.getModel()).thenReturn(invalidIfModel);

        try {
            IfModelHandler.makeInstance(mockContext, mockIC);
            fail("Expected ModelHandlerException because the IfModel has no condition");
        } catch (ModelHandlerException expected) {
            // Expected path – the exception message should mention the missing condition
            String msg = expected.getMessage();
            assertNotNull("Exception message should not be null", msg);
            assertTrue("Exception message should mention 'condition'",
                    msg.toLowerCase().contains("condition"));
        }
    }
}
