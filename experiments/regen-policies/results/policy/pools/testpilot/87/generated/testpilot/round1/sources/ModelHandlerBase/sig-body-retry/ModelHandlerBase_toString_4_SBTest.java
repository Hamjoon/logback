package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ModelHandlerBase_toString_4_SBTest {

    @Test
    public void testToString() {
        // Provide a concrete Context required by the ModelHandlerBase constructor
        Context context = new ContextBase();

        // Create an anonymous concrete subclass of the abstract ModelHandlerBase
        ModelHandlerBase handler = new ModelHandlerBase(context) {
            @Override
            public void handle(ModelInterpretationContext mic, Model model) {
                // No‑op implementation for testing purposes
            }
        };

        // The toString() implementation should return the runtime class name
        String expected = handler.getClass().getName();
        String actual = handler.toString();

        assertEquals("ModelHandlerBase.toString() should return the runtime class name",
                     expected, actual);
    }
}
