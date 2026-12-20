package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 *
 * The original test relied on non‑existent API of {@code PreconditionValidator}.
 * This version uses the public constructor
 *
 * <pre>
 *   PreconditionValidator(ContextAware ca,
 *                         SaxEventInterpretationContext ic,
 *                         String elementName,
 *                         Attributes attributes)
 * </pre>
 *
 * and a tiny {@code TestContextAware} implementation that records error
 * messages so that they can be asserted.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    /**
     * Simple {@link ContextAware} implementation that stores every error
     * message in a list for later inspection.
     */
    private static class TestContextAware extends ContextAwareBase implements ContextAware {
        private final List<String> errors = new ArrayList<>();

        @Override
        public void addError(String msg) {
            errors.add(msg);
            // also delegate to the default implementation (which logs)
            super.addError(msg);
        }

        List<String> getErrors() {
            return errors;
        }

        void clearErrors() {
            errors.clear();
        }
    }

    /**
     * Minimal stub for {@link SaxEventInterpretationContext}.  The validator
     * does not use any behaviour of this class for the {@code validateNameAttribute}
     * check, therefore a simple subclass with a {@code null} delegate is enough.
     */
    private static class DummySaxEventInterpretationContext extends SaxEventInterpretationContext {
        DummySaxEventInterpretationContext() {
            super(null); // the underlying {@code InterpretationContext} is not needed here
        }
    }

    @Test
    public void testValidateNameAttribute() {
        // -----------------------------------------------------------------
        // 1) Happy path – the required "name" attribute is present.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();

        TestContextAware ca = new TestContextAware();
        ca.setContext(context);

        DummySaxEventInterpretationContext dummyIc = new DummySaxEventInterpretationContext();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "myLogger");

        PreconditionValidator validator = new PreconditionValidator(ca, dummyIc, "logger", attrs);
        validator.validateNameAttribute();

        // No error should have been recorded
        assertEquals("When the name attribute is present no error must be added",
                0, ca.getErrors().size());

        // -----------------------------------------------------------------
        // 2) Error path – the required "name" attribute is missing.
        // -----------------------------------------------------------------
        ca.clearErrors(); // reset error state

        AttributesImpl attrsMissing = new AttributesImpl(); // no "name" attribute

        PreconditionValidator validatorMissing = new PreconditionValidator(ca, dummyIc, "logger", attrsMissing);
        validatorMissing.validateNameAttribute();

        // Exactly one error must be recorded
        assertEquals("When the name attribute is missing exactly one error must be added",
                1, ca.getErrors().size());

        // The error message should mention the missing attribute name
        String errorMsg = ca.getErrors().get(0);
        assertTrue("Error message should contain the missing attribute name",
                errorMsg.contains("name"));
    }
}
