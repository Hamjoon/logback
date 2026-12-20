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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link NewRuleAction#finish(SaxEventInterpretationContext)} method.
 */
public class NewRuleAction_finish_3_STest {

    /**
     * A minimal {@link Action} implementation used only for class‑instantiation verification.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }

    @Test
    public void testFinish() {
        // -----------------------------------------------------------------
        // Arrange – create the action and inject the required state.
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        // Use the public setters (the fields are private).
        action.setPattern("myPattern");
        action.setClassName(DummyAction.class.getName());

        // The action needs a Context for OptionHelper.instantiateByClassName.
        Context mockContext = Mockito.mock(Context.class);
        action.setContext(mockContext);

        // Mock the interpretation chain using deep stubs so we don't need the
        // concrete InterpretationContext class.
        SaxEventInterpretationContext saxEc = Mockito.mock(
                SaxEventInterpretationContext.class,
                Mockito.RETURNS_DEEP_STUBS);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getInterpretationContext().getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        action.finish(saxEc);

        // -----------------------------------------------------------------
        // Assert – verify that a rule was added with the expected selector and class.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Supplier<Action> capturedSupplier = supplierCaptor.getValue();

        // Verify the selector pattern.
        assertEquals("myPattern", capturedSelector.getPattern());

        // Verify that the supplier creates an instance of DummyAction.
        Action createdAction = capturedSupplier.get();
        assertTrue(createdAction instanceof DummyAction);
        assertEquals(DummyAction.class, createdAction.getClass());
    }
}
