package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute()}.
 */
public class PreconditionValidator_validateRefAttribute_5_SBTest {

    /** Simple {@link ContextAwareBase} implementation that records error messages. */
    private static class RecordingContextAware extends ContextAwareBase {
        final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }
    }

    @Test
    public void testValidateRefAttribute() {
        // --------------------------------------------------------------------
        // 1. Attribute missing – an error should be recorded.
        // --------------------------------------------------------------------
        RecordingContextAware caMissing = new RecordingContextAware();
        SaxEventInterpretationContext ic = Mockito.mock(SaxEventInterpretationContext.class);
        Map<String, String> attrsMissing = new HashMap<>(); // no "ref" entry

        PreconditionValidator validatorMissing = new PreconditionValidator(
                caMissing, ic, "testElement", attrsMissing);

        // invoke the method under test
        PreconditionValidator returnedMissing = validatorMissing.validateRefAttribute();

        // the validator returns itself (fluent API)
        assertSame("validateRefAttribute should return the same validator instance",
                validatorMissing, returnedMissing);

        // exactly one error should have been added, containing the attribute name
        assertEquals("One error expected when the ref attribute is missing",
                1, caMissing.errors.size());
        assertThat(caMissing.errors.get(0),
                Matchers.containsString("Missing required attribute [ref]"));

        // --------------------------------------------------------------------
        // 2. Attribute present – no error should be recorded.
        // --------------------------------------------------------------------
        RecordingContextAware caPresent = new RecordingContextAware();
        Map<String, String> attrsPresent = new HashMap<>();
        attrsPresent.put(JoranConstants.REF_ATTRIBUTE, "someRefValue");

        PreconditionValidator validatorPresent = new PreconditionValidator(
                caPresent, ic, "testElement", attrsPresent);

        PreconditionValidator returnedPresent = validatorPresent.validateRefAttribute();

        assertSame("validateRefAttribute should return the same validator instance",
                validatorPresent, returnedPresent);
        assertTrue("No errors should be recorded when the ref attribute is present",
                caPresent.errors.isEmpty());
    }
}
