package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_7_STest {

    /**
     * Creates a {@link PreconditionValidator} instance with the minimal
     * constructor arguments required by the current Logback implementation.
     */
    private PreconditionValidator createValidator() {
        // a real Context implementation – needed for the interpretation context
        ContextBase context = new ContextBase();

        // the interpretation context used by the validator
        SaxEventInterpretationContext interpretationContext = new SaxEventInterpretationContext(context);

        // dummy XML attributes (none are needed for the tests)
        Attributes attrs = new AttributesImpl();

        // the first constructor argument is a {@link ch.qos.logback.core.spi.ContextAware}
        // – an anonymous {@link ContextAwareBase} works fine
        ContextAwareBase contextAware = new ContextAwareBase() {};

        // construct the validator
        PreconditionValidator validator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                "test-element",
                attrs);

        // give the validator a proper Context so that any logging does not NPE
        validator.setContext(context);
        return validator;
    }

    @Test
    public void testIsValid() {
        PreconditionValidator validator = createValidator();

        // 1. Simple "if" attribute – true → valid
        validator.setIf("true");
        validator.setUnless(null);
        assertTrue("Validator should be valid when <if> evaluates to true", validator.isValid());

        // 2. Simple "if" attribute – false → invalid
        validator.setIf("false");
        validator.setUnless(null);
        assertFalse("Validator should be invalid when <if> evaluates to false", validator.isValid());

        // 3. Simple "unless" attribute – true → invalid
        validator.setIf(null);
        validator.setUnless("true");
        assertFalse("Validator should be invalid when <unless> evaluates to true", validator.isValid());

        // 4. Simple "unless" attribute – false → valid
        validator.setIf(null);
        validator.setUnless("false");
        assertTrue("Validator should be valid when <unless> evaluates to false", validator.isValid());

        // 5. Both attributes present – if true, unless false → valid
        validator.setIf("true");
        validator.setUnless("false");
        assertTrue("Validator should be valid when <if> is true and <unless> is false", validator.isValid());

        // 6. Both attributes present – if false, unless false → invalid (because <if> fails)
        validator.setIf("false");
        validator.setUnless("false");
        assertFalse("Validator should be invalid when <if> is false even if <unless> is false", validator.isValid());

        // 7. Both attributes present – if true, unless true → invalid (because <unless> fails)
        validator.setIf("true");
        validator.setUnless("true");
        assertFalse("Validator should be invalid when <unless> is true even if <if> is true", validator.isValid());
    }
}
