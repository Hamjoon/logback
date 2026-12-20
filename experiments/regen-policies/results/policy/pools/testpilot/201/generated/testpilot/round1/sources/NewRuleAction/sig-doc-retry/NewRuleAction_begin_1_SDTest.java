package ch.qos.logback.core.joran.action;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.joran.action.NewRuleAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;
import java.util.function.Supplier;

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
        // Arrange – mock the interpretation context hierarchy using deep stubs.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext saxEc = Mockito.mock(
                SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);

        // NewRuleAction calls ec.subst(..) on the attribute values – return the raw value.
        Mockito.when(saxEc.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Mock the RuleStore that will receive the new rule.
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        // Deep‑stub the call chain saxEc.getInterpretationContext().getRuleStore()
        Mockito.when(saxEc.getInterpretationContext().getRuleStore())
               .thenReturn(ruleStore);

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
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass((Class) Supplier.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Supplier<Action> actionSupplier = supplierCaptor.getValue();
        Action capturedAction = actionSupplier.get();

        // In the current Logback API the selector exposes the pattern via getPattern().
        assertEquals("myPattern", capturedSelector.getPattern());

        assertTrue("The created action should be an instance of DummyAction",
                capturedAction instanceof DummyAction);
    }
}
