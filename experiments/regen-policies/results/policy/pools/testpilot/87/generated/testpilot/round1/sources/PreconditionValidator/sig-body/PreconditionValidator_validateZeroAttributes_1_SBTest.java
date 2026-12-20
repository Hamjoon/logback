package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateZeroAttributes_1_SBTest {

    @Test
    public void testValidateZeroAttributes() throws Exception {
        // --------------------------------------------------------------------
        // 1) attributes == null  -> should return the same instance and not log error
        // --------------------------------------------------------------------
        PreconditionValidator validatorNull = Mockito.spy(new PreconditionValidator());

        // set private field 'attributes' to null
        Field attrField = PreconditionValidator.class.getDeclaredField("attributes");
        attrField.setAccessible(true);
        attrField.set(validatorNull, null);

        // invoke
        PreconditionValidator returnedNull = validatorNull.validateZeroAttributes();

        // same instance?
        assertSame("When attributes are null the same validator must be returned", validatorNull, returnedNull);
        // no error should have been added
        verify(validatorNull, never()).addError(anyString());

        // --------------------------------------------------------------------
        // 2) attributes with length != 0 -> should add an error and mark validator invalid
        // --------------------------------------------------------------------
        PreconditionValidator validatorBad = Mockito.spy(new PreconditionValidator());

        // mock Attributes with length 1
        Attributes mockAttrs = mock(Attributes.class);
        when(mockAttrs.getLength()).thenReturn(1);

        // mock SaxEventInterpretationContext to supply a line number
        SaxEventInterpretationContext mockSeic = mock(SaxEventInterpretationContext.class);
        when(mockSeic.getLineNumber()).thenReturn(42);

        // set private fields: attributes, tag, seic
        attrField.set(validatorBad, mockAttrs);

        Field tagField = PreconditionValidator.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(validatorBad, "myTag");

        Field seicField = PreconditionValidator.class.getDeclaredField("seic");
        seicField.setAccessible(true);
        seicField.set(validatorBad, mockSeic);

        // invoke
        PreconditionValidator returnedBad = validatorBad.validateZeroAttributes();

        // same instance?
        assertSame("Validator should be returned even when attributes are illegal", validatorBad, returnedBad);

        // verify that an error was added containing the expected text
        verify(validatorBad, times(1)).addError(argThat(containsString("Element [myTag] should have no attributes"))
                .and(argThat(containsString("near line 42"))));

        // verify that the internal 'valid' flag is now false
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);
        boolean validValue = (boolean) validField.get(validatorBad);
        assertFalse("Validator should be marked invalid when attributes are present", validValue);
    }
}
