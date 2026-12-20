package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PreconditionValidator_validateValueAttribute_4_STest {

    @Test
    public void testValidateValueAttribute() throws Exception {
        // -----------------------------------------------------------------
        // 1) value attribute missing (null) -> method should return null and log an error
        // -----------------------------------------------------------------
        // mock the Context and its StatusManager to avoid NPEs inside addError()
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // other constructor arguments required by PreconditionValidator
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockSaxCtx = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);

        // spy the validator so we can verify that addError(..) is invoked
        PreconditionValidator validatorMissing = Mockito.spy(
                new PreconditionValidator(mockContextAware, mockSaxCtx, "testElement", mockAttributes));
        validatorMissing.setContext(mockContext);

        // force the private 'value' field to null (as if the attribute was absent)
        Field valueField = PreconditionValidator.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(validatorMissing, null);

        // invoke the method under test
        PreconditionValidator resultMissing = validatorMissing.validateValueAttribute();

        // the contract: returns null when the value attribute is missing
        assertNull("Result should be null when value attribute is missing", resultMissing);
        // and an error should have been logged
        Mockito.verify(validatorMissing).addError(Mockito.matches(".*value.*"));

        // -----------------------------------------------------------------
        // 2) value attribute present (non‑empty) -> method should return the validator itself
        // -----------------------------------------------------------------
        PreconditionValidator validatorPresent = new PreconditionValidator(
                mockContextAware, mockSaxCtx, "testElement", mockAttributes);
        validatorPresent.setContext(mockContext);

        // set a non‑empty value
        valueField.set(validatorPresent, "someValue");

        // invoke the method under test
        PreconditionValidator resultPresent = validatorPresent.validateValueAttribute();

        // the contract: returns the same instance when the value attribute is valid
        assertSame("Result should be the same validator instance when value is present",
                validatorPresent, resultPresent);

        // verify that no error was added – we need a spy for that
        PreconditionValidator spyPresent = Mockito.spy(
                new PreconditionValidator(mockContextAware, mockSaxCtx, "testElement", mockAttributes));
        spyPresent.setContext(mockContext);
        valueField.set(spyPresent, "anotherValue");
        spyPresent.validateValueAttribute();
        Mockito.verify(spyPresent, Mockito.never()).addError(Mockito.anyString());
    }
}
