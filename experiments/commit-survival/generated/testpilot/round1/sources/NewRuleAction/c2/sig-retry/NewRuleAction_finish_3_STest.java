package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests the {@code finish} method of {@link NewRuleAction}.
 */
public class NewRuleAction_finish_3_STest {

    /**
     * Verifies that {@code finish} registers a new rule with the
     * {@link RuleStore} using the pattern and class supplied via the
     * private fields {@code pattern} and {@code className}.
     */
    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // set the private fields that would normally be populated by begin()
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        java.lang.reflect.Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(action, DummyAction.class.getName());

        // mock the SaxEventInterpretationContext hierarchy
        SaxEventInterpretationContext saxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxCtx.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.finish(saxCtx);

        // ----- assert --------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classNameCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), classNameCaptor.capture());

        // the selector must contain the pattern we set
        assertEquals("myPattern", selectorCaptor.getValue().getPattern());

        // the class name supplied to the rule store must be that of DummyAction
        assertEquals(DummyAction.class.getName(), classNameCaptor.getValue());
    }

    /**
     * Simple {@link Action} implementation used only for class‑loading
     * verification in the test.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required.
    }
}
