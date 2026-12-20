package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PreconditionValidator#validateClassAttribute()}.
 */
public class PreconditionValidator_validateClassAttribute_2_SBTest {

    /**
     * A minimal concrete {@link Action} implementation used only for testing.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name,
                          java.util.Map<String, String> attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }

    @Test
    public void testValidateClassAttribute() {
        // Arrange: create a dummy action and a validator bound to it.
        DummyAction dummyAction = new DummyAction();

        // The PreconditionValidator constructor required by Logback is:
        // PreconditionValidator(ContextAware ca, SaxEventInterpretationContext ec,
        //                       String elementName, Attributes attributes)
        // For the purpose of this test we can safely pass null for the
        // SaxEventInterpretationContext and Attributes because the method we
        // exercise (validateClassAttribute) does not depend on them.
        PreconditionValidator validator =
                new PreconditionValidator(dummyAction, null, "dummy-element", null);

        // Act: obtain the class‑attribute validator.
        PreconditionValidator classValidator = validator.validateClassAttribute();

        // Assert: the returned validator must be non‑null and distinct from the original.
        assertNotNull("validateClassAttribute() must not return null", classValidator);
        assertNotSame("validateClassAttribute() should return a new validator instance",
                validator, classValidator);

        // The validator's toString() implementation (in Logback) contains the attribute
        // name it validates. Verify that the string mentions the word “class”
        // (case‑insensitive).
        String description = classValidator.toString();
        assertThat("Validator description should mention the class attribute",
                description.toLowerCase(), Matchers.containsString("class"));
    }
}
