package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class PreconditionValidator_validateClassAttribute_2_STest {

    /**
     * Tests {@link PreconditionValidator#validateClassAttribute()} for both the
     * successful path (a valid class name that implements {@link ch.qos.logback.core.spi.ContextAware})
     * and the failure path (missing class attribute). The test verifies the
     * returned value and that appropriate error messages are recorded.
     */
    @Test
    public void testValidateClassAttribute() {
        // -----------------------------------------------------------------
        // Helper context that records error messages instead of logging them.
        // -----------------------------------------------------------------
        class RecordingContext extends ContextAwareBase {
            final List<String> errors = new ArrayList<>();

            @Override
            public void addError(String msg) {
                errors.add(msg);
            }

            @Override
            public void addError(String msg, Throwable ex) {
                errors.add(msg + " : " + ex.getMessage());
            }
        }

        // --------------------------------------------------------------
        // SUCCESS CASE: a class that implements ContextAware (ContextAwareBase)
        // --------------------------------------------------------------
        RecordingContext successCtx = new RecordingContext();
        PreconditionValidator successValidator = new PreconditionValidator();
        successValidator.setContext(successCtx);

        SaxEventInterpretationContext successIc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(successIc.getAttribute("class"))
                .thenReturn(ContextAwareBase.class.getName()); // valid class
        successValidator.setInterpretationContext(successIc);

        // invoke the method under test
        PreconditionValidator returnedSuccess = successValidator.validateClassAttribute();

        // the validator should return itself and no errors should be recorded
        assertSame("Validator should return itself on success", successValidator, returnedSuccess);
        assertTrue("No errors should be recorded for a valid class", successCtx.errors.isEmpty());

        // --------------------------------------------------------------
        // FAILURE CASE: missing 'class' attribute
        // --------------------------------------------------------------
        RecordingContext failureCtx = new RecordingContext();
        PreconditionValidator failureValidator = new PreconditionValidator();
        failureValidator.setContext(failureCtx);

        SaxEventInterpretationContext failureIc = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(failureIc.getAttribute("class")).thenReturn(null); // attribute missing
        failureValidator.setInterpretationContext(failureIc);

        // invoke the method under test
        PreconditionValidator returnedFailure = failureValidator.validateClassAttribute();

        // the validator should return null (validation failed)
        assertNull("Validator should return null when class attribute is missing", returnedFailure);
        // an error message containing the word 'class' must have been recorded
        assertThat("An error about the missing class attribute must be recorded",
                failureCtx.errors, hasItem(containsStringIgnoringCase("class")));
    }
}
