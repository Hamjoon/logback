package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SDTest {

    /**
     * Minimal concrete subclass of {@link BaseModelAction} that simply
     * exposes the protected {@code validPreconditions} method for testing.
     */
    private static class ConcreteBaseModelAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes)
                throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) throws ActionException {
            // no‑op for test
        }

        /**
         * The {@code BaseModelAction} class defines an abstract
         * {@code buildCurrentModel} method.  For the purpose of this test we
         * provide a no‑op implementation.
         */
        @Override
        protected void buildCurrentModel(SaxEventInterpretationContext context,
                                         String name,
                                         Attributes attributes) throws ActionException {
            // no‑op – the test does not need any model building logic
        }

        /** expose the protected method */
        boolean callValidPreconditions(SaxEventInterpretationContext ctx,
                                        String name,
                                        Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    /**
     * Subclass that overrides {@code validPreconditions} to return {@code false}
     * so we can verify that the overridden behaviour is honoured.
     */
    private static class OverriddenBaseModelAction extends ConcreteBaseModelAction {
        @Override
        protected boolean validPreconditions(SaxEventInterpretationContext intercon,
                                             String name,
                                             Attributes attributes) {
            return false;
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange: create mocks for the parameters required by the method
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "sampleElement";

        // Act & Assert: default implementation should return true
        ConcreteBaseModelAction defaultAction = new ConcreteBaseModelAction();
        assertTrue("BaseModelAction's default validPreconditions should return true",
                defaultAction.callValidPreconditions(mockContext, elementName, mockAttributes));

        // Act & Assert: overridden implementation should return false
        OverriddenBaseModelAction overriddenAction = new OverriddenBaseModelAction();
        assertFalse("Overridden validPreconditions should return false",
                overriddenAction.callValidPreconditions(mockContext, elementName, mockAttributes));
    }
}
