package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

/**
 * Tests the {@code end} method of {@link NewRuleAction}.
 */
public class NewRuleAction_end_2_SDTest {

    /**
     * Verifies that {@code end} registers the previously created selector and action
     * with the {@link RuleStore} obtained from the {@link SaxEventInterpretationContext}.
     */
    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Instance under test
        NewRuleAction newRuleAction = new NewRuleAction();

        // Dummy selector and action that the end() method is expected to register
        ElementSelector dummySelector = new ElementSelector("dummySelector");
        DummyAction dummyAction = new DummyAction();

        // Inject the private fields that NewRuleAction expects to have been set
        // during the corresponding begin() call.
        java.lang.reflect.Field selectorField = NewRuleAction.class.getDeclaredField("selector");
        selectorField.setAccessible(true);
        selectorField.set(newRuleAction, dummySelector);

        java.lang.reflect.Field actionField = NewRuleAction.class.getDeclaredField("action");
        actionField.setAccessible(true);
        actionField.set(newRuleAction, dummyAction);

        // Mock the interpretation context hierarchy
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        // NewRuleAction (in recent Logback versions) obtains the RuleStore directly
        // from the SaxEventInterpretationContext.
        Mockito.when(ec.getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        newRuleAction.end(ec, "anyElementName");

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The rule store must receive exactly one addRule call with the selector
        // and the fully‑qualified class name of the action we injected.
        Mockito.verify(ruleStore, Mockito.times(1))
               .addRule(dummySelector, dummyAction.getClass().getName());

        // No other interactions are expected.
        Mockito.verifyNoMoreInteractions(ruleStore);
    }

    /**
     * Minimal concrete {@link Action} implementation used as a stub in the test.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) {
            // No‑op for test purposes
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // No‑op for test purposes
        }
    }
}
