package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getSaxEventInterpretationContext_3_SBTest {

    @Test
    public void testGetSaxEventInterpretationContext() {
        // ----- Arrange -------------------------------------------------------
        // a simple Context instance
        Context context = new ContextBase();

        // minimal objects required by the SaxEventInterpreter constructor
        RuleStore ruleStore = new RuleStoreBase();          // concrete RuleStore implementation
        ElementPath elementPath = new ElementPath();      // empty element path
        List<SaxEvent> saxEventList = Collections.emptyList();

        // concrete (anonymous) subclass of the abstract SaxEventInterpreter
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore, elementPath, saxEventList) {
            @Override
            public void interpret(SaxEvent event) {
                // no‑op for this test
            }

            @Override
            public void addImplicitAction(Action action) {
                // no‑op for this test
            }

            @Override
            public void addInstanceAction(Action action) {
                // no‑op for this test
            }

            @Override
            public void addInstanceRule(String pattern, Action action) {
                // no‑op for this test
            }

            @Override
            public void addImplicitRule(String pattern, Action action) {
                // no‑op for this test
            }
        };

        // ----- Act -----------------------------------------------------------
        SaxEventInterpretationContext actualInterpretationContext =
                interpreter.getSaxEventInterpretationContext();

        // ----- Assert ---------------------------------------------------------
        assertNotNull("The interpretation context should not be null", actualInterpretationContext);
        // the context stored inside the interpretation context must be the one we supplied
        assertEquals("The Context inside the interpretation context must be the one passed to the interpreter",
                context, actualInterpretationContext.getContext());
    }
}
