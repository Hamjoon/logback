package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class ShutdownHookAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() {
        // Create a real instance of the class under test
        ShutdownHookAction action = new ShutdownHookAction();

        // Use reflection to access the protected method
        Method validPreconditionsMethod;
        try {
            validPreconditionsMethod = ShutdownHookAction.class.getDeclaredMethod(
                    "validPreconditions",
                    SaxEventInterpretationContext.class,
                    String.class,
                    Attributes.class);
            validPreconditionsMethod.setAccessible(true);
        } catch (NoSuchMethodException e) {
            fail("Could not locate method validPreconditions: " + e);
            return; // unreachable, but keeps compiler happy
        }

        // Mock the required parameters
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String elementName = "shutdownHook";

        // Invoke the method and verify the result
        try {
            boolean result = (boolean) validPreconditionsMethod.invoke(
                    action,
                    mockContext,
                    elementName,
                    mockAttributes);
            assertTrue("validPreconditions should return true for any inputs in this implementation", result);
        } catch (Exception e) {
            fail("Invocation of validPreconditions failed: " + e);
        }
    }
}
