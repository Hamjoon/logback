package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PreconditionValidator#validateRefAttribute(SaxEventInterpretationContext, String)}.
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
        // Arrange – a context‑aware that records errors
        RecordingContextAware ca = new RecordingContextAware();
        PreconditionValidator validator = new PreconditionValidator(ca);

        // -----------------------------------------------------------------
        // 1. Missing (null / empty) ref attribute – should produce a “missing”
        //    error message.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ctxMissing = Mockito.mock(SaxEventInterpretationContext.class);
        validator.validateRefAttribute(ctxMissing, null);
        assertEquals(1, ca.errors.size());
        assertThat(ca.errors.get(0), containsString("Missing ref attribute"));

        // -----------------------------------------------------------------
        // 2. Non‑empty ref that cannot be resolved – should produce a
        //    “could not find object” error message.
        // -----------------------------------------------------------------
        ca.errors.clear();
        SaxEventInterpretationContext ctxNotFound = Mockito.mock(SaxEventInterpretationContext.class);
        Map<String, Object> emptyMap = new HashMap<>();
        Mockito.when(ctxNotFound.getObjectMap()).thenReturn(emptyMap);

        validator.validateRefAttribute(ctxNotFound, "someMissingRef");
        assertEquals(1, ca.errors.size());
        assertThat(ca.errors.get(0), containsString("Could not find object named [someMissingRef]"));
    }
}
