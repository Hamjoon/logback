package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class NOPAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        // Arrange: create mocks for the interpretation context and XML attributes
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes attrs = Mockito.mock(Attributes.class);

        // Act: invoke the NOPAction#begin method
        NOPAction action = new NOPAction();
        action.begin(ec, "anyElement", attrs);

        // Assert: the method should be a no‑op – no interaction with the context is expected
        Mockito.verifyNoInteractions(ec);
    }
}
