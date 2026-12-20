package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateRefAttribute_5_SBTest {

    @Test
    public void testValidateRefAttribute() {
        // Mock the constructor dependencies
        ContextAware contextAware = mock(ContextAware.class);
        SaxEventInterpretationContext interpretationContext = mock(SaxEventInterpretationContext.class);
        String elementName = "testElement";
        Attributes attrs = mock(Attributes.class);

        // Create a spy so we can verify internal calls
        PreconditionValidator validator = spy(new PreconditionValidator(contextAware,
                                                                        interpretationContext,
                                                                        elementName,
                                                                        attrs));

        // Invoke the method under test
        PreconditionValidator returned = validator.validateRefAttribute();

        // The method should return the same instance (fluent API)
        assertSame("validateRefAttribute should return the same validator instance", validator, returned);

        // Verify that the generic helper was called with the correct constant
        verify(validator).generic(JoranConstants.REF_ATTRIBUTE);
    }
}
