package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link NewRuleAction#finish(SaxEventInterpretationContext)} method.
 */
public class NewRuleAction_finish_3_STest {

    /**
     * A minimal {@link Action} implementation used only for class‑instantiation verification.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, java.util.Map<String, String> attributes) {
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
        // NewRuleAction stores the values in package‑private fields; we are in the same
        // package, so we can set them directly.
        action.pattern = "myPattern";
        action.className = DummyAction.class.getName();

        // The action needs a Context for OptionHelper.instantiateByClassName.
        Context mockContext = Mockito.mock(Context.class);
        action.setContext(mockContext);

        // Mock the interpretation chain.
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        action.finish(saxEc);

        // -----------------------------------------------------------------
        // Assert – verify that a rule was added with the expected selector and class.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Class<?>> classCaptor = ArgumentCaptor.forClass(Class.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), classCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Class<?> capturedClass = classCaptor.getValue();

        assertEquals("myPattern", capturedSelector.getElementPath());
        assertEquals(DummyAction.class, capturedClass);
    }
}
