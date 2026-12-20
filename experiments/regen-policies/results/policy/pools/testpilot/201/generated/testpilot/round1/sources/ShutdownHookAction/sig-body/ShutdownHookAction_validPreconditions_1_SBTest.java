package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ShutdownHookAction_validPreconditions_1_SBTest {

    @Test
    public void testValidPreconditions() throws Exception {
        // Arrange: create the action and a mock interpretation context
        ShutdownHookAction action = new ShutdownHookAction();
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "shutdownHook";
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // Use reflection to access the protected method
        Method validPreconditionsMethod = ShutdownHookAction.class
                .getDeclaredMethod("validPreconditions", SaxEventInterpretationContext.class, String.class, Attributes.class);
        validPreconditionsMethod.setAccessible(true);

        // Act: invoke the method
        Object result = validPreconditionsMethod.invoke(action, mockContext, elementName, mockAttributes);

        // Assert: the method should return true (as per its implementation)
        assertTrue("validPreconditions should return true for any inputs", (Boolean) result);
    }
}
