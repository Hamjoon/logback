package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ActionMap;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a SaxEventInterpreter with a custom ActionMap containing a
        // single entry for the element name "known".
        // -----------------------------------------------------------------
        SaxEventInterpreter interpreter = new SaxEventInterpreter();
        interpreter.setContext(new ContextBase());

        // a simple concrete Action implementation (no‑op behaviour)
        Action knownAction = new Action() {
            @Override
            public void setContext(Context context) {
                // no‑op
            }

            @Override
            public void setInterpretationContext(InterpretationContext ic) {
                // no‑op
            }

            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) {
                // no‑op
            }

            @Override
            public void end(InterpretationContext ic) {
                // no‑op
            }
        };

        ActionMap actionMap = new ActionMap();
        actionMap.put("known", knownAction);

        // inject the custom ActionMap via reflection (the field is private)
        Field mapField = SaxEventInterpreter.class.getDeclaredField("actionMap");
        mapField.setAccessible(true);
        mapField.set(interpreter, actionMap);

        // -----------------------------------------------------------------
        // 1) Verify that a matching element name yields the registered Action.
        // -----------------------------------------------------------------
        ElementPath knownPath = Mockito.mock(ElementPath.class);
        Mockito.when(knownPath.getElementName()).thenReturn("known");
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        Action resultForKnown = interpreter.getApplicableAction(knownPath, dummyAttributes);
        assertSame("The interpreter should return the Action registered for the element name",
                knownAction, resultForKnown);

        // -----------------------------------------------------------------
        // 2) Verify that an unknown element name yields a NOPAction.
        // -----------------------------------------------------------------
        ElementPath unknownPath = Mockito.mock(ElementPath.class);
        Mockito.when(unknownPath.getElementName()).thenReturn("unknown");

        Action resultForUnknown = interpreter.getApplicableAction(unknownPath, dummyAttributes);
        assertTrue("For an element without a registered Action the interpreter must return a NOPAction",
                resultForUnknown instanceof NOPAction);
    }
}
