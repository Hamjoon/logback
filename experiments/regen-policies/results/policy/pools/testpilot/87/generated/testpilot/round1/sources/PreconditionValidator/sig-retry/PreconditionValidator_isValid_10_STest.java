package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_10_STest {

    /**
     * Helper that creates a {@link PreconditionValidator} with the given
     * condition string.  The condition is supplied via a minimal {@link Attributes}
     * implementation because the public constructor of {@code PreconditionValidator}
     * expects an {@code Attributes} object.
     */
    private static PreconditionValidator createValidator(ContextAwareBase ca,
                                                         SaxEventInterpretationContext ic,
                                                         String condition) {
        Attributes attrs = null;
        if (condition != null) {
            AttributesImpl impl = new AttributesImpl();
            // attribute name used by PreconditionValidator is "condition"
            impl.addAttribute("", "condition", "condition", "CDATA", condition);
            attrs = impl;
        }
        // the third argument (element name) is not used by the validator,
        // therefore we can safely pass {@code null}
        return new PreconditionValidator(ca, ic, null, attrs);
    }

    @Test
    public void testIsValid() {
        // -----------------------------------------------------------------
        // 1) When no condition is supplied the validator must consider the
        //    configuration valid.
        // -----------------------------------------------------------------
        ContextAwareBase caNoCond = new ContextAwareBase() {};
        SaxEventInterpretationContext icNoCond =
                new SaxEventInterpretationContext(caNoCond, caNoCond.getContext());

        PreconditionValidator validatorNoCond = createValidator(caNoCond, icNoCond, null);
        assertTrue("Validator should be valid when condition is null/empty",
                validatorNoCond.isValid());

        // -----------------------------------------------------------------
        // 2) A literal false condition must make the validator reject the
        //    configuration.
        // -----------------------------------------------------------------
        PreconditionValidator validatorFalse = createValidator(caNoCond, icNoCond, "false");
        assertFalse("Validator should be invalid when condition evaluates to false",
                validatorFalse.isValid());

        // -----------------------------------------------------------------
        // 3) Condition containing a property placeholder must be resolved
        //    against the context's property map.  When the resolved value is
        //    the string \"true\" the validator must accept the configuration.
        // -----------------------------------------------------------------
        ContextAwareBase caWithProp = new ContextAwareBase() {};
        // put the property that will be substituted
        caWithProp.getContext().putProperty("myProp", "true");
        SaxEventInterpretationContext icWithProp =
                new SaxEventInterpretationContext(caWithProp, caWithProp.getContext());

        PreconditionValidator validatorPlaceholderTrue =
                createValidator(caWithProp, icWithProp, "${myProp}");
        assertTrue("Validator should be valid when resolved condition is true",
                validatorPlaceholderTrue.isValid());

        // -----------------------------------------------------------------
        // 4) The same placeholder resolving to \"false\" must make the validator
        //    reject the configuration.
        // -----------------------------------------------------------------
        caWithProp.getContext().putProperty("myProp", "false");
        PreconditionValidator validatorPlaceholderFalse =
                createValidator(caWithProp, icWithProp, "${myProp}");
        assertFalse("Validator should be invalid when resolved condition is false",
                validatorPlaceholderFalse.isValid());
    }
}
