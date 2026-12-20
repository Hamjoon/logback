package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;

/**
 * Tests for {@link PreconditionValidator#validateNameAttribute()}.
 * The test verifies that the method delegates to {@code generic(Action.NAME_ATTRIBUTE)}
 * and returns the value produced by that delegate.
 */
public class PreconditionValidator_validateNameAttribute_3_SBTest {

    @Test
    public void testValidateNameAttribute() {
        // Mock the constructor dependencies.
        ContextAware contextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext saxContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attributes = Mockito.mock(Attributes.class);

        // Create a real validator and spy on it so we can stub the protected generic method.
        PreconditionValidator realValidator = new PreconditionValidator(contextAware, saxContext, "dummy", attributes);
        PreconditionValidator spyValidator = Mockito.spy(realValidator);

        // Prepare a sentinel object that generic(...) will return.
        PreconditionValidator sentinel = Mockito.mock(PreconditionValidator.class);

        // Stub the protected generic method to return the sentinel when called with the expected constant.
        Mockito.doReturn(sentinel)
               .when(spyValidator)
               .generic(Mockito.eq(Action.NAME_ATTRIBUTE));

        // Invoke the method under test.
        PreconditionValidator result = spyValidator.validateNameAttribute();

        // Verify that the result is exactly the sentinel returned by the stubbed generic method.
        assertSame("validateNameAttribute should return the value from generic()", sentinel, result);

        // Verify that generic was called once with the correct attribute name.
        Mockito.verify(spyValidator, Mockito.times(1))
               .generic(Mockito.eq(Action.NAME_ATTRIBUTE));
    }
}
