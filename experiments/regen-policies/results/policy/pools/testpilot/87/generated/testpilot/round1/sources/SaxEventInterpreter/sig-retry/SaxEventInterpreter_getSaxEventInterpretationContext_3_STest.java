package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_STest {

    /**
     * Minimal concrete subclass of {@link SaxEventInterpreter} that
     * exposes the protected {@code setInterpretationContext} method
     * so the test can inject a {@link SaxEventInterpretationContext}.
     */
    private static class TestInterpreter extends SaxEventInterpreter {

        TestInterpreter(Context context,
                        RuleStore ruleStore,
                        ElementPath elementPath,
                        List<SaxEvent> saxEventList) {
            super(context, ruleStore, elementPath, saxEventList);
        }

        @Override
        public void interpretEvent(SaxEvent event) {
            // No‑op – we only need a concrete class for the test.
        }

        /** Expose the protected setter for the test. */
        public void setInterpretationContextPublic(SaxEventInterpretationContext ctx) {
            setInterpretationContext(ctx);
        }
    }

    @Test
    public void testGetSaxEventInterpretationContext() {
        // Prepare the required constructor arguments.
        Context context = new ContextBase();
        RuleStore ruleStore = new RuleStoreBase();          // default implementation
        ElementPath elementPath = new ElementPath();        // empty path
        List<SaxEvent> saxEventList = new ArrayList<>();   // no events needed

        // Create the concrete interpreter.
        TestInterpreter interpreter = new TestInterpreter(context, ruleStore, elementPath, saxEventList);

        // Build the interpretation context that the interpreter should return.
        SaxEventInterpretationContext interpretationContext =
                new SaxEventInterpretationContext(context, interpreter);

        // Wire the interpretation context into the interpreter via the exposed method.
        interpreter.setInterpretationContextPublic(interpretationContext);

        // Retrieve via the method under test.
        SaxEventInterpretationContext retrieved = interpreter.getSaxEventInterpretationContext();

        // Verify that the retrieved object is the same one we set.
        assertNotNull("The interpretation context should not be null", retrieved);
        assertSame("The retrieved context must be the one that was set", interpretationContext, retrieved);
    }
}
