package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code finish} method of {@link NewRuleAction}.
 *
 * The test verifies that {@code finish} creates an {@link ElementSelector}
 * from the supplied pattern and registers a new rule with the {@link RuleStore}
 * using the action class specified by {@code className}.
 */
public class NewRuleAction_finish_3_SBTest {

    /**
     * A minimal {@link Action} implementation used only for instantiation
     * by {@link NewRuleAction#finish(SaxEventInterpretationContext)}.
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
        // Arrange
        // -----------------------------------------------------------------
        // Create the action under test and configure its properties.
        NewRuleAction newRuleAction = new NewRuleAction();
        newRuleAction.setClassName(DummyAction.class.getName()); // the Action to be instantiated
        newRuleAction.setPattern("my.custom.pattern");           // pattern for the selector

        // The Action needs a Context; a mock is sufficient.
        Context mockContext = Mockito.mock(Context.class);
        newRuleAction.setContext(mockContext);

        // Mock the SaxEventInterpretationContext and its RuleStore.
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);
        Mockito.when(mockEc.getRuleStore()).thenReturn(mockRuleStore);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        newRuleAction.finish(mockEc);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Capture the arguments passed to RuleStore.addInstanceRule.
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Action> actionCaptor = ArgumentCaptor.forClass(Action.class);
        Mockito.verify(mockRuleStore, Mockito.times(1))
                .addInstanceRule(selectorCaptor.capture(), actionCaptor.capture());

        // Verify that the selector was created with the pattern we set.
        ElementSelector capturedSelector = selectorCaptor.getValue();
        // ElementSelector does not expose the raw pattern directly; its
        // {@code toString()} implementation contains it, so we check that.
        assertThat(capturedSelector.toString(), containsString("my.custom.pattern"));

        // Verify that the instantiated Action is of the expected type.
        Action capturedAction = actionCaptor.getValue();
        assertTrue("Action should be an instance of DummyAction", capturedAction instanceof DummyAction);

        // The Action should have received the same Context we supplied.
        assertThat(((DummyAction) capturedAction).getContext(), sameInstance(mockContext));
    }
}
