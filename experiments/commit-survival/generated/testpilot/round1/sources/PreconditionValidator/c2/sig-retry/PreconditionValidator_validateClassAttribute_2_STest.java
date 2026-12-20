package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class PreconditionValidator_validateClassAttribute_2_STest {

    /**
     * Helper validator that records error messages instead of delegating them to a
     * real {@link ch.qos.logback.core.spi.Context}. This allows the test to
     * inspect the messages produced by {@link PreconditionValidator#validateClassAttribute()}.
     */
    private static class RecordingValidator extends PreconditionValidator {

        final List<String> errors = new ArrayList<>();

        RecordingValidator(ContextAware ca,
                           SaxEventInterpretationContext ic,
                           String elementName,
                           Attributes attrs) {
            super(ca, ic, elementName, attrs);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " : " + ex.getMessage());
        }
    }

    @Test
    public void testValidateClassAttribute() {
        // -----------------------------------------------------------------
        // SUCCESS CASE: a class that implements ContextAware (ContextAwareBase)
        // -----------------------------------------------------------------
        ContextAware dummyContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext successIc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(successIc.getAttribute("class"))
                .thenReturn(ContextAwareBase.class.getName()); // valid class name

        RecordingValidator successValidator =
                new RecordingValidator(dummyContextAware, successIc, "testElement", null);

        // invoke the method under test
        PreconditionValidator returnedSuccess = successValidator.validateClassAttribute();

        // the validator should return itself and no errors should be recorded
        assertSame("Validator should return itself on success", successValidator, returnedSuccess);
        assertTrue("No errors should be recorded for a valid class", successValidator.errors.isEmpty());

        // -----------------------------------------------------------------
        // FAILURE CASE: missing 'class' attribute
        // -----------------------------------------------------------------
        SaxEventInterpretationContext failureIc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(failureIc.getAttribute("class")).thenReturn(null); // attribute missing

        RecordingValidator failureValidator =
                new RecordingValidator(dummyContextAware, failureIc, "testElement", null);

        // invoke the method under test
        PreconditionValidator returnedFailure = failureValidator.validateClassAttribute();

        // the validator should return null (validation failed)
        assertNull("Validator should return null when class attribute is missing", returnedFailure);
        // an error message containing the word 'class' must have been recorded
        assertThat("An error about the missing class attribute must be recorded",
                failureValidator.errors, hasItem(containsStringIgnoringCase("class")));
    }
}
