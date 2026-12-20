package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PreconditionValidator_validateZeroAttributes_1_STest {

    @Test
    public void testValidateZeroAttributes() {
        // --------------------------------------------------------------------
        // 1) Set up the collaborators required by SaxEventInterpretationContext.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(mockContext, mockInterpreter);

        // --------------------------------------------------------------------
        // 2) Mock a ContextAwareBase to capture error logging.
        // --------------------------------------------------------------------
        ContextAwareBase mockContextAware = Mockito.mock(ContextAwareBase.class);

        // --------------------------------------------------------------------
        // 3) Happy path – no attributes present.
        // --------------------------------------------------------------------
        Attributes emptyAttributes = Mockito.mock(Attributes.class);
        Mockito.when(emptyAttributes.getLength()).thenReturn(0);

        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware, ic, "testElement", emptyAttributes);

        PreconditionValidator result = validator.validateZeroAttributes();

        // The validator should return itself when there are no attributes.
        assertThat("Result should be the same validator instance when no attributes are present",
                result, sameInstance(validator));

        // No error should have been logged.
        Mockito.verify(mockContextAware, Mockito.never())
                .addError(Mockito.anyString());

        // --------------------------------------------------------------------
        // 4) Failure path – an attribute is present.
        // --------------------------------------------------------------------
        Attributes nonEmptyAttributes = Mockito.mock(Attributes.class);
        Mockito.when(nonEmptyAttributes.getLength()).thenReturn(1);

        PreconditionValidator validatorWithAttr = new PreconditionValidator(
                mockContextAware, ic, "testElement", nonEmptyAttributes);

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
