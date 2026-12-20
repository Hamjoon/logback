package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 *
 * The method is a thin delegator to {@link Action#generic(String)} with the
 * constant {@link Action#NAME_ATTRIBUTE}. This test verifies that the delegation
 * occurs correctly and that the returned value is the same instance when the
 * delegate returns it.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // --------------------------------------------------------------------
        // Prepare the constructor arguments required by PreconditionValidator.
        // --------------------------------------------------------------------
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext interpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        String elementName = "testElement";
        Attributes attributes = Mockito.mock(Attributes.class);

        // Create a real instance with the required arguments and spy on it.
        PreconditionValidator realValidator = new PreconditionValidator(
                contextAware,
                interpretationContext,
                elementName,
                attributes
        );
        PreconditionValidator validator = Mockito.spy(realValidator);

        // Stub the protected generic method to return the validator itself when called
        // with the expected constant.
        Mockito.doReturn(validator).when(validator).generic(Action.NAME_ATTRIBUTE);

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        PreconditionValidator result = validator.validateNameAttribute();

        // Verify that the generic method was called exactly once with the correct attribute name.
        Mockito.verify(validator, Mockito.times(1)).generic(Action.NAME_ATTRIBUTE);

        // The result should be the same instance that we stubbed to be returned.
        assertSame("validateNameAttribute should return the same instance as generic()", validator, result);
    }
}
