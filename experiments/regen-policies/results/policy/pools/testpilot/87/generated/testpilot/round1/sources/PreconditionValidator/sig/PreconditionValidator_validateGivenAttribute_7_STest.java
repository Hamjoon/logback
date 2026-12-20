package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateGivenAttribute_7_STest {

    @Test
    public void testValidateGivenAttribute() {
        // Mock the ContextAware that will receive error messages
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);

        // Mock the interpretation context for the "present" attribute case
        SaxEventInterpretationContext presentCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(presentCtx.getAttribute("present")).thenReturn("someValue");

        // Create validator and test the happy path (attribute is present)
        PreconditionValidator validatorPresent = new PreconditionValidator(mockContextAware, presentCtx);
        PreconditionValidator returnedValidator = validatorPresent.validateGivenAttribute("present");

        // The method should return the same validator instance (fluent API)
        assertSame("validateGivenAttribute should return the same validator instance", validatorPresent, returnedValidator);

        // No error should have been reported for a present attribute
        Mockito.verify(mockContextAware, Mockito.never()).addError(Mockito.anyString());

        // Reset the mock to clear previous interactions
        Mockito.reset(mockContextAware);

        // Mock the interpretation context for the "missing" attribute case
        SaxEventInterpretationContext missingCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(missingCtx.getAttribute("missing")).thenReturn(null);

        // Create a new validator for the missing attribute scenario
        PreconditionValidator validatorMissing = new PreconditionValidator(mockContextAware, missingCtx);
        validatorMissing.validateGivenAttribute("missing");

        // Verify that an error was reported
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockContextAware, Mockito.times(1)).addError(errorCaptor.capture());

        // The error message should contain the name of the missing attribute
        String errorMessage = errorCaptor.getValue();
        assertThat("Error message should mention the missing attribute name", errorMessage, containsString("missing"));
    }
}
