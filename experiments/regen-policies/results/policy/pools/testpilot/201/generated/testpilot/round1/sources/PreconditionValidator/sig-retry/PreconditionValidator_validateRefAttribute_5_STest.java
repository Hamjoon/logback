package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute()}.
 */
public class PreconditionValidator_validateRefAttribute_5_STest {

    /**
     * Simple {@link ch.qos.logback.core.spi.ContextAware} implementation that records
     * error messages so that they can be asserted in the test.
     */
    private static class RecordingContextAware extends ContextAwareBase {
        final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " - " + ex);
        }
    }

    @Test
    public void testValidateRefAttribute() {
        // -----------------------------------------------------------------
        // 1. Missing (null / empty) ref attribute – should produce a “missing”
        //    error message.
        // -----------------------------------------------------------------
        RecordingContextAware ca = new RecordingContextAware();

        // mock the SAX attributes – return null for the "ref" attribute
        Attributes attrsMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissing.getValue("ref")).thenReturn(null);

        // mock the interpretation context – its content is irrelevant for this case
        SaxEventInterpretationContext ctxMissing = Mockito.mock(SaxEventInterpretationContext.class);

        // create the validator with the mocked collaborators
        PreconditionValidator validatorMissing =
                new PreconditionValidator(ca, ctxMissing, "someElement", attrsMissing);

        // invoke the validation logic
        validatorMissing.validateRefAttribute();

        // verify the expected error
        assertEquals(1, ca.errors.size());
        assertThat(ca.errors.get(0), containsString("Missing ref attribute"));

        // -----------------------------------------------------------------
        // 2. Non‑empty ref that cannot be resolved – should produce a
        //    “could not find object” error message.
        // -----------------------------------------------------------------
        ca.errors.clear();

        // mock the SAX attributes – return a non‑null ref value
        Attributes attrsNotFound = Mockito.mock(Attributes.class);
        Mockito.when(attrsNotFound.getValue("ref")).thenReturn("someMissingRef");

        // mock the interpretation context – return an empty object map
        SaxEventInterpretationContext ctxNotFound = Mockito.mock(SaxEventInterpretationContext.class);
        Map<String, Object> emptyMap = new HashMap<>();
        Mockito.when(ctxNotFound.getObjectMap()).thenReturn(emptyMap);

        // create the validator for the second scenario
        PreconditionValidator validatorNotFound =
                new PreconditionValidator(ca, ctxNotFound, "someElement", attrsNotFound);

        // invoke the validation logic
        validatorNotFound.validateRefAttribute();

        // verify the expected error
        assertEquals(1, ca.errors.size());
        assertThat(ca.errors.get(0), containsString("Could not find object named [someMissingRef]"));
    }
}
