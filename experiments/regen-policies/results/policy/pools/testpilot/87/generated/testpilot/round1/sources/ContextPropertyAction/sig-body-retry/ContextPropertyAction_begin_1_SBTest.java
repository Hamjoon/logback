package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.mockito.Mockito.*;

public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the interpretation context and attributes
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        Attributes mockAttrs = mock(Attributes.class);

        // Use a spy so we can verify that the action itself logs the expected error
        ContextPropertyAction action = spy(new ContextPropertyAction());

        // Act: invoke the begin method
        action.begin(mockEc, "contextProperty", mockAttrs);

        // Assert: verify that the action logged the expected error message
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        verify(action, times(1)).addError(expectedMessage);
    }
}
