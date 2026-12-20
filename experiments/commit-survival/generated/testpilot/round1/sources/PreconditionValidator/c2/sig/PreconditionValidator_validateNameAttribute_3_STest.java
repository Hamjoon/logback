package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // ----- setup common mocks -----
        ContextAware contextAware = mock(ContextAware.class);
        SaxEventInterpretationContext ic = mock(SaxEventInterpretationContext.class);

        // ----- case 1: missing (empty) attribute value -----
        PreconditionValidator validatorMissing = new PreconditionValidator(
                contextAware,
                ic,
                "testElement",
                "name",
                null   // empty value
        );

        validatorMissing.validateNameAttribute();

        // verify that an error was reported
        verify(contextAware, times(1)).addError(
                containsString("Missing attribute \"name\" for element \"testElement\"")
        );

        // ----- reset mock for the next case -----
        reset(contextAware);

        // ----- case 2: attribute value present -----
        PreconditionValidator validatorPresent = new PreconditionValidator(
                contextAware,
                ic,
                "testElement",
                "name",
                "myName"
        );

        validatorPresent.validateNameAttribute();

        // verify that no error was added
        verify(contextAware, never()).addError(anyString());
    }
}
