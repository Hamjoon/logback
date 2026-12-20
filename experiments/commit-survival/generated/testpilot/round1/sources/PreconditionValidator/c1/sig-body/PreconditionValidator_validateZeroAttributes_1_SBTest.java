package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PreconditionValidator_validateZeroAttributes_1_SBTest {

    /**
     * Tests {@link PreconditionValidator#validateZeroAttributes()} for the two
     * relevant branches:
     * <ul>
     *   <li>When {@code attributes} is {@code null} – the validator should stay
     *       valid and no error must be recorded.</li>
     *   <li>When {@code attributes} contains at least one attribute – the
     *       validator must become invalid and an appropriate error message must
     *       be added.</li>
     * </ul>
     */
    @Test
    public void testValidateZeroAttributes() throws Exception {
        // --------------------------------------------------------------------
        // Helper subclass that captures the error message and exposes the
        // protected {@code valid} flag.
        // --------------------------------------------------------------------
        class TestValidator extends PreconditionValidator {
            private String capturedError;

            @Override
            public void addError(String msg) {
                this.capturedError = msg;
                super.addError(msg);
            }

            String getCapturedError() {
                return capturedError;
            }

            boolean isValid() {
                return this.valid;
            }
        }

        // --------------------------------------------------------------------
        // 1) attributes == null  →  validator stays valid, no error recorded.
        // --------------------------------------------------------------------
        TestValidator validatorNull = new TestValidator();

        // set required protected fields via reflection
        java.lang.reflect.Field tagField = PreconditionValidator.class.getDeclaredField("tag");
        tagField.setAccessible(true);
        tagField.set(validatorNull, "myTag");

        java.lang.reflect.Field attrsField = PreconditionValidator.class.getDeclaredField("attributes");
        attrsField.setAccessible(true);
        attrsField.set(validatorNull, null); // attributes == null

        java.lang.reflect.Field interconField = PreconditionValidator.class.getDeclaredField("intercon");
        interconField.setAccessible(true);
        interconField.set(validatorNull, Mockito.mock(SaxEventInterpretationContext.class));

        // invoke the method under test
        PreconditionValidator returned1 = validatorNull.validateZeroAttributes();

        // assertions for the null‑attributes case
        assertSame("Method should return the same validator instance", validatorNull, returned1);
        assertTrue("Validator must stay valid when attributes are null", validatorNull.isValid());
        assertNull("No error should be recorded when attributes are null", validatorNull.getCapturedError());

        // --------------------------------------------------------------------
        // 2) attributes with length != 0  →  validator becomes invalid, error added.
        // --------------------------------------------------------------------
        TestValidator validatorNonZero = new TestValidator();

        // set tag
        tagField.set(validatorNonZero, "myTag");

        // mock Attributes with length 1
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getLength()).thenReturn(1);
        attrsField.set(validatorNonZero, mockAttrs);

        // set interpretation context (used only for line number – we mock it)
        SaxEventInterpretationContext mockCtx = Mockito.mock(SaxEventInterpretationContext.class);
        interconField.set(validatorNonZero, mockCtx);

        // invoke the method under test
        PreconditionValidator returned2 = validatorNonZero.validateZeroAttributes();

        // assertions for the non‑zero‑attributes case
        assertSame("Method should return the same validator instance", validatorNonZero, returned2);
        assertFalse("Validator must be marked invalid when attributes are present", validatorNonZero.isValid());

        String error = validatorNonZero.getCapturedError();
        assertNotNull("An error message must be recorded", error);
        assertTrue("Error message must contain the tag name",
                error.contains("Element [myTag] should have no attributes"));
    }
}
