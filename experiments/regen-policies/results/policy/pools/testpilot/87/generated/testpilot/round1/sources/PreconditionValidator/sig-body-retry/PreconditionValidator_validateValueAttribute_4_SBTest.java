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
        // Arrange: create mocks required by PreconditionValidator
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);
        ContextAware action = mock(ContextAware.class);
        Attributes attrs = mock(Attributes.class);
        String elementName = "testElement";

        // Create a spy so we can verify the internal call to validateGivenAttribute
        PreconditionValidator validator = spy(new PreconditionValidator(action, ic, elementName, attrs));

        // Stub the delegated method to simply return the validator (fluent API)
        doReturn(validator).when(validator).validateGivenAttribute(anyString());

        // Act: invoke the method under test
        PreconditionValidator result = validator.validateValueAttribute();

        // Assert: the method should return the same instance (fluent)
        assertSame("validateValueAttribute should return the same PreconditionValidator instance",
                validator, result);

        // Verify that validateGivenAttribute was called exactly once with the VALUE attribute name
        verify(validator, times(1)).validateGivenAttribute(JoranConstants.VALUE_ATTR);
    }
}
