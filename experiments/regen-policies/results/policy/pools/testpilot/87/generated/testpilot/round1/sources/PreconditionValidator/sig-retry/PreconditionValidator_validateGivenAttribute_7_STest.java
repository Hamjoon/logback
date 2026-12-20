package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateGivenAttribute_7_STest {

    @Test
    public void testValidateGivenAttribute() {
        // Mock the ContextAware that will receive error messages
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);

        // Mock the interpretation context (its behaviour is not used in this test)
        SaxEventInterpretationContext presentCtx = Mockito.mock(SaxEventInterpretationContext.class);
        SaxEventInterpretationContext missingCtx = Mockito.mock(SaxEventInterpretationContext.class);

        // -------------------------------------------------
        // Happy path – attribute is present
        // -------------------------------------------------
        Attributes presentAttrs = Mockito.mock(Attributes.class);
        Mockito.when(presentAttrs.getValue("present")).thenReturn("someValue");

        // element name can be any non‑null string; it is only used for error messages
        String elementName = "testElement";

        PreconditionValidator validatorPresent =
                new PreconditionValidator(mockContextAware, presentCtx, elementName, presentAttrs);

        // invoke the method under test
        PreconditionValidator returnedValidator = validatorPresent.validateGivenAttribute("present");

        // The method should return the same validator instance (fluent API)
        assertSame("validateGivenAttribute should return the same validator instance",
                validatorPresent, returnedValidator);

        // No error should have been reported for a present attribute
        Mockito.verify(mockContextAware, Mockito.never()).addError(Mockito.anyString());

        // -------------------------------------------------
        // Error path – attribute is missing
        // -------------------------------------------------
        // Reset the mock to clear previous interactions
        Mockito.reset(mockContextAware);

        Attributes missingAttrs = Mockito.mock(Attributes.class);
        Mockito.when(missingAttrs.getValue("missing")).thenReturn(null);

        PreconditionValidator validatorMissing =
                new PreconditionValidator(mockContextAware, missingCtx, elementName, missingAttrs);

        // invoke the method under test – this should trigger an error
        validatorMissing.validateGivenAttribute("missing");

        // Verify that exactly one error was reported
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(mockContextAware, Mockito.times(1)).addError(errorCaptor.capture());

        // The error message should contain the name of the missing attribute
        String errorMessage = errorCaptor.getValue();
        assertThat("Error message should mention the missing attribute name",
                errorMessage, containsString("missing"));
    }
}
