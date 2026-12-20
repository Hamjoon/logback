package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        // Arrange: mock the SAX Attributes (the method does not use them)
        Attributes attrs = Mockito.mock(Attributes.class);

        // Mock the interpretation context – we only need to verify that an error is added
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);

        // Create the action (no need to set the context explicitly; the begin method receives it)
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the begin method
        action.begin(ec, "contextProperty", attrs);

        // Assert: the expected error message must have been added exactly once
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        Mockito.verify(ec, Mockito.times(1)).addError(expectedMessage);
    }
}
