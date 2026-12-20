package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_validateClassAttribute_2_STest {

    /**
     * Minimal concrete implementation of {@link PreconditionValidator} that
     * supplies the abstract contract required for the validation logic.
     */
    private static class MyValidator extends PreconditionValidator {

        MyValidator(org.apache.joran.spi.ContextAware contextAware,
                    SaxEventInterpretationContext interpretationContext,
                    String elementName,
                    Attributes attributes) {
            super(contextAware, interpretationContext, elementName, attributes);
        }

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
        // mocks needed for the constructor
        org.apache.joran.spi.ContextAware caSuccess = Mockito.mock(org.apache.joran.spi.ContextAware.class);
        SaxEventInterpretationContext icSuccess = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrSuccess = Mockito.mock(Attributes.class);
        // Thread implements Runnable, so this should pass
        Mockito.when(attrSuccess.getValue("myClass")).thenReturn("java.lang.Thread");

        MyValidator validatorSuccess = new MyValidator(caSuccess, icSuccess, "elem", attrSuccess);
        // a dummy Context is required for OptionHelper.instantiateByClassName
        validatorSuccess.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultSuccess = validatorSuccess.validateClassAttribute();
        assertSame("When the class attribute is valid the validator should return itself",
                validatorSuccess, resultSuccess);

        // --------------------------------------------------------------------
        // 2. FAILURE CASE – missing required attribute
        // --------------------------------------------------------------------
        org.apache.joran.spi.ContextAware caMissing = Mockito.mock(org.apache.joran.spi.ContextAware.class);
        SaxEventInterpretationContext icMissing = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrMissing = Mockito.mock(Attributes.class);
        Mockito.when(attrMissing.getValue("myClass")).thenReturn(null);

        MyValidator validatorMissing = Mockito.spy(new MyValidator(caMissing, icMissing, "elem", attrMissing));
        validatorMissing.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultMissing = validatorMissing.validateClassAttribute();
        assertNull("When the required attribute is missing the validator should return null",
                resultMissing);
        Mockito.verify(validatorMissing).addError(Mockito.matches("Missing required attribute.*myClass.*"));

        // --------------------------------------------------------------------
        // 3. FAILURE CASE – class does not implement the expected type
        // --------------------------------------------------------------------
        org.apache.joran.spi.ContextAware caBad = Mockito.mock(org.apache.joran.spi.ContextAware.class);
        SaxEventInterpretationContext icBad = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrBad = Mockito.mock(Attributes.class);
        // String does NOT implement Runnable, validation must fail
        Mockito.when(attrBad.getValue("myClass")).thenReturn("java.lang.String");

        MyValidator validatorBad = Mockito.spy(new MyValidator(caBad, icBad, "elem", attrBad));
        validatorBad.setContext(Mockito.mock(Context.class));

        PreconditionValidator resultBad = validatorBad.validateClassAttribute();
        assertNull("When the class does not satisfy the expected type the validator should return null",
                resultBad);
        Mockito.verify(validatorBad).addError(Mockito.matches("Class .*java\\.lang\\.String.* does not implement.*Runnable.*"));
    }
}
