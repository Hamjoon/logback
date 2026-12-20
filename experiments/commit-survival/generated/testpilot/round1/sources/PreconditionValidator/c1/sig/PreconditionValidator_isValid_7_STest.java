package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PreconditionValidator_isValid_7_STest {

    @Test
    public void testIsValid() {
        // Create a validator and give it a dummy context to avoid NPEs when it logs errors.
        PreconditionValidator validator = new PreconditionValidator();
        validator.setContext(new ContextAwareBase() {});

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
