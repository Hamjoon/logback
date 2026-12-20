package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class PreconditionValidator_validateRefAttribute_5_SBTest {

    @Test
    public void testValidateRefAttribute() {
        // Arrange: create mocks for the collaborators required by PreconditionValidator
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        ContextAware ca = Mockito.mock(ContextAware.class);

        // Create the validator instance under test
        PreconditionValidator validator = new PreconditionValidator(ic, ca);

        // Act: invoke the method we want to test
        PreconditionValidator returned = validator.validateRefAttribute();

        // Assert: validateRefAttribute should return the same instance (fluent API contract)
        assertSame("validateRefAttribute should return the same PreconditionValidator instance", validator, returned);
    }
}
