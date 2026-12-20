package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NOPAction_begin_1_STest {

    @Test
    public void testBegin() {
        // Arrange: create mocks for the context and attributes
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Act: invoke the NOPAction#begin method
        NOPAction action = new NOPAction();
        action.begin(ec, "anyElementName", attrs);

        // Assert: the method should be a no‑op – no interaction with the context should have occurred
        // (verify that no methods were called on the mock)
        verifyNoInteractions(ec);
        // Also verify that the attributes mock was not used
        verifyNoInteractions(attrs);
    }
}
