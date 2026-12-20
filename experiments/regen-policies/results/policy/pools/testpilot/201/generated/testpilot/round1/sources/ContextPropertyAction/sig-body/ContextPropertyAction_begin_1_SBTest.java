package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.ContextPropertyAction;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code begin} method of {@link ContextPropertyAction}.
 * The method is expected to add a specific error message to the
 * {@link SaxEventInterpretationContext}.
 */
public class ContextPropertyAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        // Arrange: create a real interpretation context backed by a LoggerContext
        LoggerContext loggerContext = new LoggerContext();
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(loggerContext);

        // Create the action and inject the interpretation context
        ContextPropertyAction action = new ContextPropertyAction();
        action.setInterpretationContext(ec);

        // Mock the SAX Attributes (the method does not use them)
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the begin method
        action.begin(ec, "contextProperty", attrs);

        // Assert: exactly one error should have been recorded with the expected text
        assertThat("Error list size", ec.getErrorList(), Matchers.hasSize(1));
        assertThat("Error message",
                ec.getErrorList().get(0),
                Matchers.equalTo("The [contextProperty] element has been removed. Please use [property] element instead"));
    }
}
