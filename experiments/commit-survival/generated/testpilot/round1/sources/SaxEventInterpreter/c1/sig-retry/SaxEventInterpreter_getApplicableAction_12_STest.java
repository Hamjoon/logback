package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class SaxEventInterpreter_getApplicableAction_12_STest {

    @Test
    public void testGetApplicableAction() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a SaxEventInterpreter with a custom Action map containing a
        // single entry for the element name "known".
        // -----------------------------------------------------------------
        Context context = new ContextBase();

        // The real constructor of SaxEventInterpreter requires a Context,
        // a RuleStore, an ElementPath and a List<SaxEvent>.  We can safely
        // provide mocks / empty values for the latter three arguments.
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        ElementPath dummyPath = new ElementPath();               // just a placeholder
        List<SaxEvent> emptyEvents = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, dummyPath, emptyEvents);

        // Use a Mockito mock for the Action – we do not need any real behaviour.
        Action knownAction = Mockito.mock(Action.class);

        // Build a simple Map<String, Action> and inject it via reflection.
        Map<String, Action> customMap = new HashMap<>();
        customMap.put("known", knownAction);

        Field mapField = SaxEventInterpreter.class.getDeclaredField("actionMap");
        mapField.setAccessible(true);
        mapField.set(interpreter, customMap);

        // -----------------------------------------------------------------
        // 1) Verify that a matching element name yields the registered Action.
        // -----------------------------------------------------------------
        ElementPath knownPath = Mockito.mock(ElementPath.class);
        Mockito.when(knownPath.getElementName()).thenReturn("known");
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        Action resultForKnown = interpreter.getApplicableAction(knownPath, dummyAttributes);
        assertSame(
                "The interpreter should return the Action registered for the element name",
                knownAction,
                resultForKnown);

        // -----------------------------------------------------------------
        // 2) Verify that an unknown element name yields a NOPAction.
        // -----------------------------------------------------------------
        ElementPath unknownPath = Mockito.mock(ElementPath.class);
        Mockito.when(unknownPath.getElementName()).thenReturn("unknown");

        Action resultForUnknown = interpreter.getApplicableAction(unknownPath, dummyAttributes);
        assertTrue(
                "For an element without a registered Action the interpreter must return a NOPAction",
                resultForUnknown instanceof NOPAction);
    }
}
