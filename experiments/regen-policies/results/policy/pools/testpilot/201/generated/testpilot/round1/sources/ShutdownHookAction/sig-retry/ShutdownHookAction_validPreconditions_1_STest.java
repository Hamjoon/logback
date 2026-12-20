package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ShutdownHookAction_validPreconditions_1_STest {

    /**
     * Helper subclass that exposes the protected {@code validPreconditions} method as public.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }
    }

    @Test
    public void testValidPreconditions() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes emptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttrs.getLength()).thenReturn(0);

        Attributes nonEmptyAttrs = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttrs.getLength()).thenReturn(1);
        Mockito.when(nonEmptyAttrs.getLocalName(0)).thenReturn("someAttribute");
        Mockito.when(nonEmptyAttrs.getValue(0)).thenReturn("someValue");

        TestableShutdownHookAction action = new TestableShutdownHookAction();

        // Act & Assert

        // 1. Correct element name and no attributes -> should be valid
        assertTrue("validPreconditions should return true for correct name and empty attributes",
                action.callValidPreconditions(mockContext, "shutdownHook", emptyAttrs));

        // 2. Incorrect element name -> should be valid as the default implementation does not check the name
        assertTrue("validPreconditions should return true for wrong element name (default behavior)",
                action.callValidPreconditions(mockContext, "wrongName", emptyAttrs));

        // 3. Correct element name but with unexpected attributes -> should be invalid
        assertFalse("validPreconditions should return false when attributes are present",
                action.callValidPreconditions(mockContext, "shutdownHook", nonEmptyAttrs));
    }
}
