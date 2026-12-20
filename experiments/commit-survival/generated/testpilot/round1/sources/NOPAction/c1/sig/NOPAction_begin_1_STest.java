package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

// ch.qos.logback.core.joran.action.NOPAction
// public void begin(SaxEventInterpretationContext ec, String name, Attributes attributes)
public class NOPAction_begin_1_STest {

    @Test
    public void testBegin() {
        // Arrange: create the action and mock collaborators
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the method under test
        action.begin(ec, "testElement", attrs);

        // Assert: NOPAction must not interact with the context or the attributes
        Mockito.verifyNoInteractions(ec, attrs);
    }
}
