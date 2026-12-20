package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class EventEvaluatorAction_validPreconditions_1_STest {

    /**
     * Exposes the protected {@code validPreconditions} method for testing.
     */
    private static class TestableEventEvaluatorAction extends EventEvaluatorAction {
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                       String name,
                                       Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Dummy evaluator that correctly implements {@link EventEvaluator}.
     */
    public static class DummyEvaluator implements EventEvaluator<Object> {
        @Override
        public boolean evaluate(Object event) {
            return false;
        }
    }

    /**
     * Class that does NOT implement {@link EventEvaluator}.
     */
    public static class NotAnEvaluator {
    }

    @Test
    public void testValidPreconditions() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        TestableEventEvaluatorAction action = new TestableEventEvaluatorAction();

        // mock the interpretation context – its behaviour is not relevant for
        // the logic we are testing, we only need a non‑null instance.
        SaxEventInterpretationContext ctx = Mockito.mock(SaxEventInterpretationContext.class);

        // -----------------------------------------------------------------
        // 1. Missing mandatory "class" attribute → should be false
        // -----------------------------------------------------------------
        Attributes missingClassAttr = Mockito.mock(Attributes.class);
        Mockito.when(missingClassAttr.getValue("class")).thenReturn(null);
        // The ActionBase implementation checks for the attribute value,
        // not the length, so no further stubbing is required.
        boolean resultMissing = action.callValidPreconditions(ctx, "eventEvaluator", missingClassAttr);
        assertFalse("validPreconditions must return false when the mandatory 'class' attribute is missing",
                resultMissing);

        // -----------------------------------------------------------------
        // 2. Correct class that implements EventEvaluator → should be true
        // -----------------------------------------------------------------
        Attributes correctAttr = Mockito.mock(Attributes.class);
        Mockito.when(correctAttr.getValue("class")).thenReturn(DummyEvaluator.class.getName());

        boolean resultCorrect = action.callValidPreconditions(ctx, "eventEvaluator", correctAttr);
        assertTrue("validPreconditions must return true for a loadable class that implements EventEvaluator",
                resultCorrect);

        // -----------------------------------------------------------------
        // 3. Class that does NOT implement EventEvaluator → should be false
        // -----------------------------------------------------------------
        Attributes wrongAttr = Mockito.mock(Attributes.class);
        Mockito.when(wrongAttr.getValue("class")).thenReturn(NotAnEvaluator.class.getName());

        boolean resultWrong = action.callValidPreconditions(ctx, "eventEvaluator", wrongAttr);
        assertFalse("validPreconditions must return false when the class does not implement EventEvaluator",
                resultWrong);
    }
}
