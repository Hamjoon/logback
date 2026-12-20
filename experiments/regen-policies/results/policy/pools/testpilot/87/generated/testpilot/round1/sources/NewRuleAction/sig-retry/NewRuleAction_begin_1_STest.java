package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class NewRuleAction_begin_1_STest {

    /**
     * Verifies that {@link NewRuleAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * correctly creates an {@link ElementSelector} from the supplied {@code pattern}
     * attribute and registers a new rule with the {@link RuleStore} using an instance
     * of the class supplied via the {@code actionClass} attribute.
     */
    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn("myPattern");
        Mockito.when(attrs.getValue("actionClass")).thenReturn(DummyAction.class.getName());

        // mock the Joran context hierarchy – use deep stubs to avoid needing the
        // concrete InterpretationContext type
        SaxEventInterpretationContext saxEc = Mockito.mock(
                SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getInterpretationContext().getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(saxEc, "newRule", attrs);

        // ----- assert ---------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor =
                ArgumentCaptor.forClass(ElementSelector.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor =
                ArgumentCaptor.forClass((Class) Supplier.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        // the selector must contain the pattern we supplied
        // ElementSelector's toString() returns the selector string, which is sufficient
        assertThat(selectorCaptor.getValue().toString(), is("myPattern"));

        // the supplied Supplier must create an instance of DummyAction
        Supplier<Action> supplier = supplierCaptor.getValue();
        assertNotNull("Supplier should not be null", supplier);
        Action createdAction = supplier.get();
        assertThat(createdAction, instanceOf(DummyAction.class));
    }

    /**
     * Minimal {@link Action} implementation used solely for the purpose of this test.
     * It must be public and have a public no‑arg constructor because {@link NewRuleAction}
     * instantiates it via reflection.
     */
    public static class DummyAction extends ActionBase {
        // No additional behaviour required for the test.
    }
}
