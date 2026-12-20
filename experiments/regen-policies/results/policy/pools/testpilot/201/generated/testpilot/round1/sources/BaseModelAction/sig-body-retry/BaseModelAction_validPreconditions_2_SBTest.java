package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertTrue;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

/**
 * Tests for {@link BaseModelAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}.
 */
public class BaseModelAction_validPreconditions_2_SBTest {

    /**
     * A concrete subclass exposing the protected {@code validPreconditions} method.
     */
    private static class TestAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            // No‑op for testing
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // No‑op for testing
        }

        /**
         * Required abstract method from {@link BaseModelAction}.
         * Implemented as a no‑op for the purpose of this test.
         */
        @Override
        protected void buildCurrentModel(SaxEventInterpretationContext ic,
                                         String name,
                                         Attributes attributes) throws ActionException {
            // No‑op for testing
        }

        /**
         * Delegates to the protected method in {@link BaseModelAction}.
         */
        public boolean callValidPreconditions(SaxEventInterpretationContext ic,
                                               String name,
                                               Attributes attributes) {
            return super.validPreconditions(ic, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange: mock the required context and attributes
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "sampleElement";

        TestAction action = new TestAction();

        // Act & Assert: the method should return true for normal inputs
        boolean result = action.callValidPreconditions(mockContext, elementName, mockAttributes);
        assertTrue("validPreconditions should return true for non‑null arguments", result);
        assertThat(result, is(true));

        // Act & Assert: also true when the Attributes argument is null
        boolean resultWithNullAttrs = action.callValidPreconditions(mockContext, elementName, null);
        assertTrue("validPreconditions should return true even when Attributes is null", resultWithNullAttrs);
        assertThat(resultWithNullAttrs, is(true));
    }
}
