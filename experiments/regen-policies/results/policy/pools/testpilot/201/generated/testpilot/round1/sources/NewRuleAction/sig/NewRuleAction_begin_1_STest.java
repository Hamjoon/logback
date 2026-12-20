package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_begin_1_STest {

    /**
     * Verifies that {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly reads the {@code pattern} and {@code actionClass} attributes, creates an
     * {@link ElementSelector} with the supplied pattern, instantiates the supplied action
     * class and registers the rule with the {@link RuleStore}.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX Attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("myTestPattern");
        Mockito.when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the Joran context chain: SaxEventInterpretationContext -> InterpretationContext -> RuleStore
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(saxEc, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // 1. Verify that the internal fields have been set (via reflection)
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("myTestPattern", patternField.get(action));

        java.lang.reflect.Field classField = NewRuleAction.class.getDeclaredField("actionClass");
        classField.setAccessible(true);
        assertEquals(DummyAction.class.getName(), classField.get(action));

        // 2. Capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        // 3. Verify the selector contains the expected pattern
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull(capturedSelector);
        assertThat(capturedSelector.getElementPath(), is("myTestPattern"));

        // 4. Verify the instantiated action is of the expected type
        Action capturedAction = actionCaptor.getValue();
        assertNotNull(capturedAction);
        assertThat(capturedAction, instanceOf(DummyAction.class));
    }

    /**
     * A minimal {@link Action} implementation used solely for the purpose of this test.
     */
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(SaxEventInterpretationContext ec, String localName, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec) {
            // no‑op
        }
    }
}
