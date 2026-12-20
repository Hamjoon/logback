package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Unit test for {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}.
 */
public class NewRuleAction_begin_1_SDTest {

    /**
     * Minimal {@link Action} implementation used by the test.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }

    @Test
    public void testBegin() {
        // -----------------------------------------------------------------
        // Arrange – mock the SAX attributes that NewRuleAction expects.
        // -----------------------------------------------------------------
        Attributes attributes = Mockito.mock(Attributes.class);
        Mockito.when(attributes.getValue("pattern")).thenReturn("myPattern");
        Mockito.when(attributes.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // -----------------------------------------------------------------
        // Arrange – mock the interpretation context hierarchy.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        // NewRuleAction calls ec.subst(..) on the attribute values – return the raw value.
        Mockito.when(saxEc.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);

        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.begin(saxEc, "newRule", attributes);

        // -----------------------------------------------------------------
        // Assert – verify that a rule with the expected selector and action
        //          was added to the RuleStore.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), actionCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Action capturedAction = actionCaptor.getValue();

        assertEquals("myPattern", capturedSelector.getElementPath());
        assertTrue("The created action should be an instance of DummyAction",
                capturedAction instanceof DummyAction);
    }
}
