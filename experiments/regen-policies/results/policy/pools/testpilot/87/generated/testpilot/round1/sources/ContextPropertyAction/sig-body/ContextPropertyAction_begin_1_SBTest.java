package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and attributes
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = mock(Attributes.class);
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the begin method
        action.begin(mockEc, "contextProperty", mockAttrs);

        // Assert: verify that an error with the expected message was added to the context
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        verify(mockEc, times(1)).addError(expectedMessage);
    }
}
