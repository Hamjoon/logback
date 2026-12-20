package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.event.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link PreconditionValidator#isValid()}.
 * The test manipulates the internal {@code valid} field via reflection
 * to verify that {@code isValid()} returns the current state of that field.
 */
public class PreconditionValidator_isValid_10_SBTest {

    /**
     * Minimal {@link ContextAware} implementation used only for constructing
     * {@link PreconditionValidator} in the test. All methods are no‑ops.
     */
    private static class DummyContextAware implements ContextAware {

        @Override
        public void setContext(Context context) {
            // no‑op
        }

        @Override
        public Context getContext() {
            return null; // not needed for this test
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }
    }

    @Test
    public void testIsValid() throws Exception {
        // ----- arrange -------------------------------------------------------
        DummyContextAware dummy = new DummyContextAware();

        // SaxEventInterpretationContext has a constructor that takes a ContextAware
        SaxEventInterpretationContext saxContext = new SaxEventInterpretationContext(dummy);

        // Attributes can be an empty implementation
        Attributes attrs = new AttributesImpl();

        // Create the validator with the required constructor arguments
        PreconditionValidator validator = new PreconditionValidator(
                dummy,               // ContextAware
                saxContext,          // SaxEventInterpretationContext
                "testElement",      // element name (any non‑null string)
                attrs                // Attributes
        );

        // Access the private 'valid' field via reflection
        Field validField = PreconditionValidator.class.getDeclaredField("valid");
        validField.setAccessible(true);

        // ----- act & assert --------------------------------------------------
        // 1. Verify the default state (should be false according to Logback's implementation)
        assertFalse("Default isValid() should be false", validator.isValid());

        // 2. Set the field to true and verify isValid() reflects the change
        validField.setBoolean(validator, true);
        assertTrue("isValid() should return true after setting valid to true", validator.isValid());

        // 3. Set the field back to false and verify again
        validField.setBoolean(validator, false);
        assertFalse("isValid() should return false after setting valid to false", validator.isValid());
    }
}
