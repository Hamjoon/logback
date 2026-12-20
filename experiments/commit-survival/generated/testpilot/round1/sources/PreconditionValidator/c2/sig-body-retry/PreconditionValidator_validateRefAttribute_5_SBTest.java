package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

public class PreconditionValidator_validateRefAttribute_5_SBTest {

    @Test
    public void testValidateRefAttribute() {
        // Arrange: create mocks for the collaborators required by PreconditionValidator
        ContextAware ca = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);
        String elementName = "testElement";

        // Create the validator instance under test
        PreconditionValidator validator = new PreconditionValidator(ca, ic, elementName, attrs);

        // Act: invoke the method we want to test
        PreconditionValidator returned = validator.validateRefAttribute();

        // Assert: validateRefAttribute should return the same instance (fluent API contract)
        assertSame("validateRefAttribute should return the same PreconditionValidator instance",
                validator, returned);
    }
}
