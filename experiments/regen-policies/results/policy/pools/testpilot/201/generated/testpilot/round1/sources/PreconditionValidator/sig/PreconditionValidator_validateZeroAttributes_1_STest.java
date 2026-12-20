package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // --------------------------------------------------------------------
        // Setup a mock ContextAwareBase to capture any error messages that the
        // validator may emit.
        // --------------------------------------------------------------------
        ContextAwareBase mockContextAware = Mockito.mock(ContextAwareBase.class);

        // --------------------------------------------------------------------
        // Create an interpretation context that uses the mocked ContextAware.
        // --------------------------------------------------------------------
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContextAware);

        // --------------------------------------------------------------------
        // 1) Verify the happy path – no attributes present.
        // --------------------------------------------------------------------
        PreconditionValidator validator = new PreconditionValidator(ic, "testElement");
        PreconditionValidator result = validator.validateZeroAttributes();

        // The validator should return itself (non‑null) when the attribute map is empty.
        assertThat("Result should be the same validator instance when no attributes are present",
                result, sameInstance(validator));

        // No error should have been logged.
        Mockito.verify(mockContextAware, Mockito.never())
                .addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 2) Verify the failure path – an attribute is present.
        // --------------------------------------------------------------------
        // Add a dummy attribute to the context.
        ic.getAttributeMap().put("someKey", "someValue");

        // Create a fresh validator (the previous one may have been used already).
        PreconditionValidator validatorWithAttr = new PreconditionValidator(ic, "testElement");
        PreconditionValidator resultWithAttr = validatorWithAttr.validateZeroAttributes();

        // When attributes exist the method should return null.
        assertThat("Result should be null when attributes are present",
                resultWithAttr, nullValue());

        // An error message containing the element name should have been logged exactly once.
        Mockito.verify(mockContextAware, Mockito.times(1))
                .addError(Mockito.argThat(msg -> msg != null && msg.contains("testElement")));

        // Clean up the mock for any further interactions (not strictly necessary here).
        Mockito.reset(mockContextAware);
    }
}
