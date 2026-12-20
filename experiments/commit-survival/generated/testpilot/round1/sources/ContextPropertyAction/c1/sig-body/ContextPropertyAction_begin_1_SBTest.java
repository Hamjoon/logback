package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and the SAX attributes
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = Mockito.mock(Attributes.class);

        // Create the action and inject the mocked context
        ContextPropertyAction action = new ContextPropertyAction();
        action.setInterpretationContext(mockEc);

        // Act: invoke the begin method
        action.begin(mockEc, "contextProperty", mockAttrs);

        // Assert: verify that an error with the expected message was added to the context
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        Mockito.verify(mockEc).addError(expectedMessage);
    }
}
