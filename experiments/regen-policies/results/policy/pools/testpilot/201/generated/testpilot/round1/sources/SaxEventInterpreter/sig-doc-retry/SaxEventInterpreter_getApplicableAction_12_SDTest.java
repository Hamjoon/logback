package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SaxEventInterpreter#getApplicableAction(ElementPath, Attributes)}.
 */
public class SaxEventInterpreter_getApplicableAction_12_SDTest {

    /**
     * Verifies that {@code getApplicableAction} returns the action that was
     * registered for a matching element path and falls back to {@link NOPAction}
     * when no match is found.
     */
    @Test
    public void testGetApplicableAction() {
        // --------------------------------------------------------------------
        // Arrange – create interpreter and register a dummy action for a pattern
        // --------------------------------------------------------------------
        Context context = new ContextBase();
        RuleStore ruleStore = new SimpleRuleStore();
        ElementPath elementPath = new ElementPath();               // not used directly in this test
        List<SaxEvent> emptyEventList = new ArrayList<>();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context, ruleStore, elementPath, emptyEventList);

        // a simple concrete Action implementation for identification
        class DummyAction extends Action {
            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) {
                // no‑op
            }

            @Override
            public void end(InterpretationContext ic, String name) {
                // no‑op
            }
        }
        DummyAction dummyAction = new DummyAction();

        // register the dummy action for a specific element path pattern
        String pattern = "configuration/appender";
        ruleStore.addRule(pattern, dummyAction);

        // --------------------------------------------------------------------
        // Act – request the action for a matching ElementPath
        // --------------------------------------------------------------------
        ElementPath matchingPath = Mockito.mock(ElementPath.class);
        Mockito.when(matchingPath.toString()).thenReturn(pattern);
        Attributes anyAttributes = Mockito.mock(Attributes.class);

        Action foundAction = interpreter.getApplicableAction(matchingPath, anyAttributes);

        // --------------------------------------------------------------------
        // Assert – the registered action is returned
        // --------------------------------------------------------------------
        assertThat(
                "The action returned for a matching path should be the one registered",
                foundAction, sameInstance(dummyAction));

        // --------------------------------------------------------------------
        // Act – request the action for a non‑matching ElementPath
        // --------------------------------------------------------------------
        ElementPath nonMatchingPath = Mockito.mock(ElementPath.class);
        Mockito.when(nonMatchingPath.toString()).thenReturn("configuration/logger");
        Action fallbackAction = interpreter.getApplicableAction(nonMatchingPath, anyAttributes);

        // --------------------------------------------------------------------
        // Assert – a NOPAction (the default) is returned for non‑matching paths
        // --------------------------------------------------------------------
        assertTrue(
                "A non‑matching path should yield a NOPAction",
                fallbackAction instanceof NOPAction);
    }
}
