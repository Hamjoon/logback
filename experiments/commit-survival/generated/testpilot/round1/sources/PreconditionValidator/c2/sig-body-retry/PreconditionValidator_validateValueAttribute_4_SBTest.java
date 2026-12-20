package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateValueAttribute_4_SBTest {

    @Test
    public void testValidateValueAttribute() {
        // Mock the constructor dependencies
        ContextAware contextAware = mock(ContextAware.class);
        SaxEventInterpretationContext interpretationContext = mock(SaxEventInterpretationContext.class);
        Attributes attributes = mock(Attributes.class);
        String elementName = "testElement";

        // Create a real instance with the required constructor arguments
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                elementName,
                attributes
        );

        // Spy on the real instance so we can stub the protected generic method
        PreconditionValidator spy = spy(validator);

        // Stub the protected generic(String) method so that it returns the spy itself
        // when called with the expected constant.
        doReturn(spy).when(spy).generic(eq(JoranConstants.VALUE_ATTR));

        // Invoke the method under test
        PreconditionValidator result = spy.validateValueAttribute();

        // Verify that the generic method was called exactly once with the correct argument
        verify(spy, times(1)).generic(eq(JoranConstants.VALUE_ATTR));

        // The method should return the same instance (fluent API)
        assertSame("validateValueAttribute should return the same validator instance",
                spy, result);
    }
}
