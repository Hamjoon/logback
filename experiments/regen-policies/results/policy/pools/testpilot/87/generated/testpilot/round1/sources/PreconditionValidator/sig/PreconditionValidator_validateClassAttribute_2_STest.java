package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class PreconditionValidator_validateClassAttribute_2_STest {

    @Test
    public void testValidateClassAttribute() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a PreconditionValidator instance and inject a mocked
        // SaxEventInterpretationContext that will return a mocked Attributes
        // -----------------------------------------------------------------
        PreconditionValidator validator = new PreconditionValidator();

        // spy the validator so we can verify calls to addError (inherited from Action)
        PreconditionValidator spyValidator = spy(validator);

        // mock the Context required by Action (setContext only stores it, we do not
        // need any behaviour from it for this test)
        Context mockContext = mock(Context.class);
        spyValidator.setContext(mockContext);

        // mock the SaxEventInterpretationContext and its Attributes
        SaxEventInterpretationContext mockIcn = mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = mock(Attributes.class);
        when(mockIcn.getAttributes()).thenReturn(mockAttrs);

        // -----------------------------------------------------------------
        // Inject the mock interpretation context into the validator.
        // The field name used by Action is "ic".  Use reflection to set it.
        // -----------------------------------------------------------------
        java.lang.reflect.Field icField = PreconditionValidator.class.getDeclaredField("ic");
        icField.setAccessible(true);
        icField.set(spyValidator, mockIcn);

        // -----------------------------------------------------------------
        // 1) Scenario: missing "class" attribute → an error must be logged.
        // -----------------------------------------------------------------
        when(mockAttrs.getValue(JoranConstants.ATTRIBUTE_CLASS)).thenReturn(null);

        // invoke the method under test
        PreconditionValidator returned1 = spyValidator.validateClassAttribute();

        // the method should return the same validator (fluent API)
        assertSame("validateClassAttribute should return the same instance", spyValidator, returned1);

        // capture the error message that was added
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(spyValidator, times(1)).addError(errorCaptor.capture());

        // the error message should mention the missing class attribute
        assertThat(errorCaptor.getValue(),
                containsString("Missing \"" + JoranConstants.ATTRIBUTE_CLASS + "\" attribute"));

        // -----------------------------------------------------------------
        // 2) Scenario: valid "class" attribute → no error should be added.
        // -----------------------------------------------------------------
        // reset interactions on the spy
        reset(spyValidator);
        // make the attribute present and point to a real class
        when(mockAttrs.getValue(JoranConstants.ATTRIBUTE_CLASS)).thenReturn("java.lang.String");

        // invoke again
        PreconditionValidator returned2 = spyValidator.validateClassAttribute();

        // still fluent
        assertSame("validateClassAttribute should still return the same instance", spyValidator, returned2);

        // verify that no error was logged this time
        verify(spyValidator, never()).addError(anyString());
    }
}
