package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NOPAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        // Arrange: create mocks for the interpretation context and attributes
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Act: invoke the NOPAction#begin method
        NOPAction action = new NOPAction();
        action.begin(ec, "anyElementName", attrs);

        // Assert: the method should be a no‑op – no interaction with the context or attributes
        verifyNoInteractions(ec);
        verifyNoInteractions(attrs);
    }
}
