package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class PreconditionValidator_isValid_10_STest {

    @Test
    public void testIsValid() {
        // -----------------------------------------------------------------
        // 1) When no condition is supplied the validator must consider the
        //    configuration valid.
        // -----------------------------------------------------------------
        PreconditionValidator validator = new PreconditionValidator();

        // a minimal ContextAwareBase is enough for the interpretation context
        ContextAwareBase caNoCond = new ContextAwareBase() {};
        SaxEventInterpretationContext icNoCond = new SaxEventInterpretationContext(caNoCond, null);

        assertTrue("Validator should be valid when condition is null/empty", validator.isValid(icNoCond));

        // -----------------------------------------------------------------
        // 2) A literal false condition must make the validator reject the
        //    configuration.
        // -----------------------------------------------------------------
        validator.setCondition("false");
        assertFalse("Validator should be invalid when condition evaluates to false", validator.isValid(icNoCond));

        // -----------------------------------------------------------------
        // 3) Condition containing a property placeholder must be resolved
        //    against the context's property map.  When the resolved value is
        //    the string \"true\" the validator must accept the configuration.
        // -----------------------------------------------------------------
        validator.setCondition("${myProp}");

        // set the property in the context so that substitution yields "true"
        ContextAwareBase caWithProp = new ContextAwareBase() {};
        caWithProp.getContext().putProperty("myProp", "true");
        SaxEventInterpretationContext icWithProp = new SaxEventInterpretationContext(caWithProp, null);

        assertTrue("Validator should be valid when resolved condition is true", validator.isValid(icWithProp));

        // -----------------------------------------------------------------
        // 4) The same placeholder resolving to \"false\" must make the validator
        //    reject the configuration.
        // -----------------------------------------------------------------
        caWithProp.getContext().putProperty("myProp", "false");
        assertFalse("Validator should be invalid when resolved condition is false", validator.isValid(icWithProp));
    }
}
