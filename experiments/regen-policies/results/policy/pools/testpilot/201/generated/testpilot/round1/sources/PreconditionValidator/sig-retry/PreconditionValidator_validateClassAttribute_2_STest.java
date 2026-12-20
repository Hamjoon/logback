package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link PreconditionValidator#validateClassAttribute()}.
 */
public class PreconditionValidator_validateClassAttribute_2_STest {

    @Test
    public void testValidateClassAttribute() throws Exception {
        // -------------------------------------------------
        // SUCCESS CASE – a loadable class name is supplied
        // -------------------------------------------------
        // mocks needed for the constructor
        ContextAware caSuccess = Mockito.mock(ContextAware.class);
        Attributes attrsSuccess = Mockito.mock(Attributes.class);
        SaxEventInterpretationContext icSuccess = Mockito.mock(SaxEventInterpretationContext.class);
        // the attribute name used by the validator is "class"
        Mockito.when(icSuccess.getAttribute("class")).thenReturn("java.lang.String");

        // create the validator with the required constructor arguments
        PreconditionValidator validatorSuccess =
                new PreconditionValidator(caSuccess, icSuccess, "someElement", attrsSuccess);

        // invoke the method under test – it should return the validator itself
        PreconditionValidator returned = validatorSuccess.validateClassAttribute();
        assertSame("validateClassAttribute should return the same validator instance on success",
                validatorSuccess, returned);

        // -------------------------------------------------
        // FAILURE CASE – an unknown class name is supplied
        // -------------------------------------------------
        ContextAware caFail = Mockito.mock(ContextAware.class);
        Attributes attrsFail = Mockito.mock(Attributes.class);
        SaxEventInterpretationContext icFail = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(icFail.getAttribute("class")).thenReturn("non.existent.FooBar");

        PreconditionValidator validatorFail =
                new PreconditionValidator(caFail, icFail, "someElement", attrsFail);

        // invoke and expect an IllegalStateException
        try {
            validatorFail.validateClassAttribute();
            fail("Expected IllegalStateException because the class cannot be loaded");
        } catch (IllegalStateException ex) {
            // verify that the exception message mentions the problematic class name
            assertThat(ex.getMessage(), containsString("non.existent.FooBar"));
        }
    }
}
