package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.argThat;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ----- setup common mocks -----
        ContextAware contextAware = mock(ContextAware.class);
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);

        // ----- case 1: missing (empty) attribute value -----
        Attributes attrsMissing = mock(Attributes.class);
        when(attrsMissing.getValue("name")).thenReturn(null); // attribute not present

        PreconditionValidator validatorMissing = new PreconditionValidator(
                contextAware,
                ic,
                "testElement",
                attrsMissing
        );

        validatorMissing.validateNameAttribute();

        // verify that an error was reported
        verify(contextAware, times(1)).addError(
                argThat(containsString("Missing attribute \"name\" for element \"testElement\""))
        );

        // ----- reset mock for the next case -----
        reset(contextAware);

        // ----- case 2: attribute value present -----
        Attributes attrsPresent = mock(Attributes.class);
        when(attrsPresent.getValue("name")).thenReturn("myName");

        PreconditionValidator validatorPresent = new PreconditionValidator(
                contextAware,
                ic,
                "testElement",
                attrsPresent
        );

        validatorPresent.validateNameAttribute();

        // verify that no error was added
        verify(contextAware, never()).addError(anyString());
    }
}
