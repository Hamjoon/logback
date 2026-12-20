package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class NewRuleAction_end_2_SBTest {

    /**
     * Verifies that {@link NewRuleAction#end(SaxEventInterpretationContext, String)} creates an
     * {@link ElementSelector} from the pattern supplied in {@code begin(...)} and registers a new
     * rule with the {@link RuleStore}. The rule must contain an instance of the class supplied in
     * the {@code class} attribute.
     */
    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – mock the Joran infrastructure and prepare attributes
        // -----------------------------------------------------------------
        final String pattern = "myPattern";
        final String actionClassName = DummyAction.class.getName();

        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("pattern")).thenReturn(pattern);
        Mockito.when(attrs.getValue("class")).thenReturn(actionClassName);

        // SaxEventInterpretationContext and its collaborators (deep stubs allow us to
        // stub chained calls without needing the concrete JoranInterpreter class)
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);
        Context context = Mockito.mock(Context.class);
        Mockito.when(ec.getContext()).thenReturn(context);

        // Mock RuleStore that will be returned from the interpreter
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(ec.getJoranInterpreter().getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act – invoke begin() to store the pattern / class, then end()
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.begin(ec, "newRule", attrs);
        action.end(ec, "newRule");

        // -----------------------------------------------------------------
        // Assert – a rule must have been added with the correct selector and action
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass((Class) Supplier.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull("ElementSelector must not be null", capturedSelector);
        assertTrue("Selector must contain the original pattern",
                capturedSelector.toString().contains(pattern));

        Supplier<Action> supplier = supplierCaptor.getValue();
        assertNotNull("Supplier must not be null", supplier);
        Action createdAction = supplier.get();
        assertTrue("The registered action must be an instance of DummyAction",
                createdAction instanceof DummyAction);
    }

    /**
     * Minimal {@link Action} implementation used only for instantiation via
     * {@link ch.qos.logback.core.util.OptionHelper#instantiateByClassName(String, Class, Context)}.
     */
    public static class DummyAction extends ActionBase {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws Exception {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) throws Exception {
            // no‑op
        }
    }
}
