package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_STest {

    /**
     * Tests the protected {@code validPreconditions} method of {@link EventEvaluatorAction}.
     * <p>
     * The method is expected to return {@code true} only when:
     * <ul>
     *   <li>The supplied {@code SaxEventInterpretationContext} yields an {@link EventEvaluatorModel}
     *       as the current model.</li>
     *   <li>The element name equals {@code "evaluator"} (the name used by Logback's configuration).</li>
     * </ul>
     * All other combinations should result in {@code false}.
     */
    @Test
    public void testValidPreconditions() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a real instance of EventEvaluatorAction and make the
        // protected method accessible via reflection.
        // -----------------------------------------------------------------
        EventEvaluatorAction action = new EventEvaluatorAction();
        Method validPreconditions = EventEvaluatorAction.class
                .getDeclaredMethod("validPreconditions",
                        SaxEventInterpretationContext.class,
                        String.class,
                        Attributes.class);
        validPreconditions.setAccessible(true);

        // -----------------------------------------------------------------
        // Helper to invoke the method and cast the result to boolean.
        // -----------------------------------------------------------------
        BiFunction<SaxEventInterpretationContext, String, Boolean> invoke = (ctx, elemName) -> {
            try {
                // Attributes are not used by the implementation, so we can pass null.
                return (Boolean) validPreconditions.invoke(action, ctx, elemName, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // -----------------------------------------------------------------
        // 1. Positive case: correct model type and correct element name.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxCorrectModel = new SaxEventInterpretationContext(null, null) {
            @Override
            public Model getModel() {
                return new EventEvaluatorModel();
            }
        };
        assertTrue("validPreconditions should be true for EventEvaluatorModel and element name 'evaluator'",
                invoke.apply(ctxCorrectModel, "evaluator"));

        // -----------------------------------------------------------------
        // 2. Negative case: wrong model type (plain Model) but correct element name.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxWrongModel = new SaxEventInterpretationContext(null, null) {
            @Override
            public Model getModel() {
                return new Model();
            }
        };
        assertFalse("validPreconditions should be false when the model is not an EventEvaluatorModel",
                invoke.apply(ctxWrongModel, "evaluator"));

        // -----------------------------------------------------------------
        // 3. Negative case: correct model type but wrong element name.
        // -----------------------------------------------------------------
        assertFalse("validPreconditions should be false for an unexpected element name",
                invoke.apply(ctxCorrectModel, "notEvaluator"));
    }
}
