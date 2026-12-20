package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NOPAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        // Arrange: create the action and mock collaborators
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the method under test
        action.begin(ec, "anyElementName", attrs);

        // Assert: the NOPAction should not interact with the interpretation context
        Mockito.verifyNoInteractions(ec);
        // (Optionally) ensure that the attributes mock was also untouched
        Mockito.verifyNoInteractions(attrs);
    }
}
