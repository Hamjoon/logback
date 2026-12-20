package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateZeroAttributes_1_SBTest {

    @Test
    public void testValidateZeroAttributes() throws Exception {
        // --------------------------------------------------------------------
        // 1) attributes == null  -> should return the same instance and not log error
        // --------------------------------------------------------------------
        ContextAware mockContext = mock(ContextAware.class);
        SaxEventInterpretationContext seicNull = new SaxEventInterpretationContext(mockContext);
        // (line number is irrelevant for this part)

        PreconditionValidator validatorNull = Mockito.spy(
                new PreconditionValidator(mockContext, seicNull, "anyTag", null));

        // invoke
        PreconditionValidator returnedNull = validatorNull.validateZeroAttributes();

        // same instance?
        assertSame("When attributes are null the same validator must be returned",
                validatorNull, returnedNull);
        // no error should have been added
        verify(validatorNull, never()).addError(anyString());

        // --------------------------------------------------------------------
        // 2) attributes with length != 0 -> should add an error and mark validator invalid
        // --------------------------------------------------------------------
        // mock Attributes with length 1
        Attributes mockAttrs = mock(Attributes.class);
        when(mockAttrs.getLength()).thenReturn(1);

        // real SaxEventInterpretationContext with a known line number
        SaxEventInterpretationContext seic = new SaxEventInterpretationContext(mockContext);
        // set the private lineNumber field to 42 (the class does not expose a public setter)
        Field lineField = SaxEventInterpretationContext.class.getDeclaredField("lineNumber");
        lineField.setAccessible(true);
        lineField.set(seic, 42);

        PreconditionValidator validatorBad = Mockito.spy(
                new PreconditionValidator(mockContext, seic, "myTag", mockAttrs));

        // invoke
        PreconditionValidator returnedBad = validatorBad.validateZeroAttributes();

        // same instance?
        assertSame("Validator should be returned even when attributes are illegal",
                validatorBad, returnedBad);

        // verify that an error was added containing the expected text
        verify(validatorBad, times(1)).addError(argThat(
                s -> s.contains("Element [myTag] should have no attributes")
                        && s.contains("near line 42")));

        // verify that the internal 'valid' flag is now false
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        boolean validValue = (boolean) validField.get(validatorBad);
        assertFalse("Validator should be marked invalid when attributes are present", validValue);
    }
}
