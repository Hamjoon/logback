package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@link ShutdownHookAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)} method.
 * The method is {@code protected}, therefore a small test‑specific subclass is used to expose it.
 */
public class ShutdownHookAction_validPreconditions_1_SBTest {

    /**
     * Simple subclass that makes {@code validPreconditions} public for testing.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        @Override
        public boolean validPreconditions(SaxEventInterpretationContext interpretationContext,
                                          String name,
                                          Attributes attributes) {
            // delegate to the original protected implementation
            return super.validPreconditions(interpretationContext, name, attributes);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange: create a testable action and mock the required parameters
        TestableShutdownHookAction action = new TestableShutdownHookAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "shutdownHook";

        // Act: invoke the method under test
        boolean result = action.validPreconditions(mockContext, elementName, mockAttributes);

        // Assert: the method should return true (as per the current implementation)
        assertTrue("validPreconditions should return true for any inputs", result);
    }
}
