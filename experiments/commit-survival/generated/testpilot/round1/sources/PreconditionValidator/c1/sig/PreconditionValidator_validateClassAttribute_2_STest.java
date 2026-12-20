package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PreconditionValidator_validateClassAttribute_2_STest {

    /**
     * A minimal concrete implementation of {@link PreconditionValidator} that
     * supplies the abstract contract required for the validation logic.
     */
    private static class MyValidator extends PreconditionValidator {
        @Override
        protected String getClassAttributeName() {
            return "myClass";
        }

        @Override
        protected Class<?> getExpectedClass() {
            // we expect the supplied class to implement Runnable
            return Runnable.class;
        }

        @Override
        protected boolean isRequired() {
            return true;
        }
    }

    @Test
    public void testValidateClassAttribute() {
        // --------------------------------------------------------------------
        // 1. SUCCESS CASE – a valid class name that implements the expected type
        // --------------------------------------------------------------------
        SaxEventInterpretationContext icSuccess = Mockito.mock(SaxEventInterpretationContext.class);
        // Thread implements Runnable, so this should pass
        Mockito.when(icSuccess.getAttribute("myClass")).thenReturn("java.lang.Thread");

        MyValidator validatorSuccess = new MyValidator();
        // a dummy Context is required for OptionHelper.instantiateByClassName
        validatorSuccess.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultSuccess = validatorSuccess.validateClassAttribute(icSuccess);
        assertSame("When the class attribute is valid the validator should return itself",
                validatorSuccess, resultSuccess);

        // --------------------------------------------------------------------
        // 2. FAILURE CASE – missing required attribute
        // --------------------------------------------------------------------
        SaxEventInterpretationContext icMissing = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(icMissing.getAttribute("myClass")).thenReturn(null);

        MyValidator validatorMissing = Mockito.spy(new MyValidator());
        validatorMissing.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultMissing = validatorMissing.validateClassAttribute(icMissing);
        assertNull("When the required attribute is missing the validator should return null",
                resultMissing);
        Mockito.verify(validatorMissing).addError(Mockito.matches("Missing required attribute.*myClass.*"));

        // --------------------------------------------------------------------
        // 3. FAILURE CASE – class does not implement the expected type
        // --------------------------------------------------------------------
        SaxEventInterpretationContext icBad = Mockito.mock(SaxEventInterpretationContext.class);
        // String does NOT implement Runnable, validation must fail
        Mockito.when(icBad.getAttribute("myClass")).thenReturn("java.lang.String");

        MyValidator validatorBad = Mockito.spy(new MyValidator());
        validatorBad.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultBad = validatorBad.validateClassAttribute(icBad);
        assertNull("When the class does not satisfy the expected type the validator should return null",
                resultBad);
        Mockito.verify(validatorBad).addError(Mockito.matches("Class .*java\\.lang\\.String.* does not implement.*Runnable.*"));
    }
}
