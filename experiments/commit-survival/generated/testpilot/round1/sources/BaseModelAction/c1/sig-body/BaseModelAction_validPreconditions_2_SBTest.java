package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_validPreconditions_2_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code validPreconditions} method
     * for testing purposes.
     */
    private static class TestableBaseModelAction extends BaseModelAction {
        @Override
        public void begin(SaxEventInterpretationContext context, String name, Attributes attributes) {
            // no‑op – we only need the class to be concrete
        }

        @Override
        public void end(SaxEventInterpretationContext context, String name) {
            // no‑op
        }

        boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange: create a concrete instance and mock collaborators
        TestableBaseModelAction action = new TestableBaseModelAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "someElement";

        // Act: invoke the protected method via the public wrapper
        boolean result = action.callValidPreconditions(mockContext, elementName, mockAttributes);

        // Assert: according to the current Logback implementation the method should return true
        // for any non‑null arguments. The test therefore verifies that the method does not
        // unexpectedly reject a normal call.
        assertTrue("validPreconditions should return true for normal inputs", result);
    }
}
