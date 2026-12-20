package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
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
        // mock collaborators
        ContextAware mockContextAware = mock(ContextAware.class);
        Context mockContext = mock(Context.class);
        SaxEventInterpretationContext mockIcn = mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = mock(Attributes.class);

        // create the validator with the constructor that the class actually provides
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,          // the parent ContextAware
                mockIcn,                  // interpretation context
                "test-element",           // element name (arbitrary)
                mockAttrs                 // attributes (not used directly by the method)
        );

        // spy the validator so we can verify calls to addError (inherited from Action)
        PreconditionValidator spyValidator = spy(validator);
        spyValidator.setContext(mockContext);   // required for Action#setContext

        // -----------------------------------------------------------------
        // 1) Scenario: missing "class" attribute → an error must be logged.
        // -----------------------------------------------------------------
        // The validator asks the interpretation context for the attribute value.
        when(mockIcn.getAttribute("class")).thenReturn(null);

        // invoke the method under test
        PreconditionValidator returned1 = spyValidator.validateClassAttribute();

        // the method should return the same validator (fluent API)
        assertSame("validateClassAttribute should return the same instance", spyValidator, returned1);

        // capture the error message that was added
        ArgumentCaptor<String> errorCaptor = ArgumentCaptor.forClass(String.class);
        verify(spyValidator, times(1)).addError(errorCaptor.capture());

        // the error message should mention the missing class attribute
        assertThat(errorCaptor.getValue(),
                containsString("Missing \"class\" attribute"));

        // -----------------------------------------------------------------
        // 2) Scenario: valid "class" attribute → no error should be added.
        // -----------------------------------------------------------------
        // reset interactions on the spy
        reset(spyValidator);
        // make the attribute present and point to a real class
        when(mockIcn.getAttribute("class")).thenReturn("java.lang.String");

        // invoke again
        PreconditionValidator returned2 = spyValidator.validateClassAttribute();

        // still fluent
        assertSame("validateClassAttribute should still return the same instance", spyValidator, returned2);

        // verify that no error was logged this time
        verify(spyValidator, never()).addError(anyString());
    }
}
