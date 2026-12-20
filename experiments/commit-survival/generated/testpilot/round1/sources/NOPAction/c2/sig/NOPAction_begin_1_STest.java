package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NOPAction_begin_1_STest {

    @Test
    public void testBegin() {
        // Arrange: create mocks for the interpretation context and attributes
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Attributes attrs = mock(Attributes.class);

        // Act: invoke the NOPAction#begin method with both non‑null and null attributes
        NOPAction action = new NOPAction();
        action.begin(ec, "testElement", attrs);
        action.begin(ec, "anotherElement", null);

        // Assert: the NOPAction must not interact with the context or the attributes
        verifyNoInteractions(ec);
        verifyNoInteractions(attrs);
    }
}
