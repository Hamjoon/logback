package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class PreconditionValidator_validateNameAttribute_3_STest {

    @Test
    public void testValidateNameAttribute() {
        // --------------------------------------------------------------------
        // Arrange – mock Logback Context and its StatusManager so we can capture
        // error reporting performed by the validator.
        // --------------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Mock the other constructor arguments required by PreconditionValidator
        ContextAware mockContextAware = Mockito.mock(ContextAware.class);
        SaxEventInterpretationContext mockInterpretationContext = Mockito.mock(SaxEventInterpretationContext.class);
        String dummyElementName = "dummy";
        Attributes dummyAttributes = Mockito.mock(Attributes.class);

        // Create the validator using the constructor that the production class
        // defines (ContextAware, SaxEventInterpretationContext, String, Attributes)
        PreconditionValidator validator = new PreconditionValidator(
                mockContextAware,
                mockInterpretationContext,
                dummyElementName,
                dummyAttributes
        );

        // The validator (via ActionBase) needs a Context to be able to obtain
        // the StatusManager.  We inject the mocked Context here.
        validator.setContext(mockContext);

        // --------------------------------------------------------------------
        // 1) Missing “name” attribute – validator should report an error and
        //    return null.
        // --------------------------------------------------------------------
        validator.setName(null); // simulate missing attribute
        PreconditionValidator missingResult = validator.validateNameAttribute();

        assertNull("When the name attribute is missing the method should return null",
                missingResult);

        // Verify that an error status was added to the StatusManager.
        Mockito.verify(mockStatusManager).add(Mockito.argThat((Status s) ->
                s.getMessage().contains("Missing \"name\" attribute")
        ));

        // Reset interactions for the next scenario.
        Mockito.reset(mockStatusManager);

        // --------------------------------------------------------------------
        // 2) Valid “name” attribute – validator should return itself and not
        //    report any error.
        // --------------------------------------------------------------------
        validator.setName("validName");
        PreconditionValidator validResult = validator.validateNameAttribute();

        assertSame("When the name attribute is present the method should return the validator itself",
                validator, validResult);

        // No error should have been reported.
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));
    }
}
