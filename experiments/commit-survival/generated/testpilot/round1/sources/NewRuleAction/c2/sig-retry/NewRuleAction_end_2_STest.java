package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.helpers.AttributesImpl;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code end} method of {@link NewRuleAction}.
 */
public class NewRuleAction_end_2_STest {

    /**
     * A minimal {@link Action} implementation used only for instantiation
     * by {@link NewRuleAction#begin(SaxEventInterpretationContext, String, org.xml.sax.Attributes)}.
     */
    public static class DummyAction extends Action {
        @Override public void setContext(ch.qos.logback.core.Context context) {}
        @Override public void setInterpretationContext(SaxEventInterpretationContext interpretationContext) {}
        @Override public void begin(SaxEventInterpretationContext ec, String name, org.xml.sax.Attributes attributes) {}
        @Override public void end(SaxEventInterpretationContext ec, String name) {}
        @Override public void finish() {}
    }

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the SaxEventInterpretationContext and its collaborators.
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        RuleStore ruleStore = mock(RuleStore.class);

        // Stub the substitution method to return the raw value.
        when(saxEc.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        // Wire the interpretation context hierarchy.
        when(saxEc.getInterpretationContext()).thenReturn(ic);
        when(ic.getRuleStore()).thenReturn(ruleStore);

        // Prepare attributes that NewRuleAction expects.
        AttributesImpl attrs = new AttributesImpl();
        String expectedPattern = "myPattern";
        String expectedActionClass = DummyAction.class.getName();
        attrs.addAttribute("", "", "pattern", "CDATA", expectedPattern);
        attrs.addAttribute("", "", "actionClass", "CDATA", expectedActionClass);

        // Create the action under test.
        NewRuleAction newRuleAction = new NewRuleAction();

        // ----- act -----------------------------------------------------------
        // Call begin to initialise internal state (pattern, action, etc.).
        newRuleAction.begin(saxEc, "newRule", attrs);
        // Now invoke the method under test.
        newRuleAction.end(saxEc, "newRule");

        // ----- assert --------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule.
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Supplier> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        // Verify that the selector contains the pattern we supplied.
        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull("Selector must not be null", capturedSelector);
        assertThat("Selector pattern must match the attribute value",
                capturedSelector.getElementPath(), is(expectedPattern));

        // Verify that the supplied Action instance is of the expected type.
        Supplier<?> supplier = supplierCaptor.getValue();
        assertNotNull("Supplier must not be null", supplier);
        Object suppliedAction = supplier.get();
        assertNotNull("Supplied Action must not be null", suppliedAction);
        assertThat("Supplied Action must be an instance of DummyAction",
                suppliedAction, instanceOf(DummyAction.class));
    }
}
