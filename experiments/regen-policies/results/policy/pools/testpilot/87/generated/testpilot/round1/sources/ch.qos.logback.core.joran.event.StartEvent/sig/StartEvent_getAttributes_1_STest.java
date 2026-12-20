package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StartEvent_getAttributes_1_STest {

    @Test
    public void testGetAttributes() {
        // Arrange – create a mock Attributes instance with predictable behaviour
        Attributes mockAttrs = Mockito.mock(Attributes.class);
        Mockito.when(mockAttrs.getLength()).thenReturn(2);
        Mockito.when(mockAttrs.getQName(0)).thenReturn("first");
        Mockito.when(mockAttrs.getValue(0)).thenReturn("one");
        Mockito.when(mockAttrs.getQName(1)).thenReturn("second");
        Mockito.when(mockAttrs.getValue(1)).thenReturn("two");

        // ElementPath can be instantiated directly – an empty path is sufficient for this test
        ElementPath elementPath = new ElementPath();

        // Create the StartEvent under test
        StartEvent event = new StartEvent(elementPath, "sampleElement", mockAttrs, 42);

        // Act – retrieve the attributes from the event
        Attributes attrsFromEvent = event.getAttributes();

        // Assert – the returned object should be the same instance we supplied
        assertSame("StartEvent should return the exact Attributes instance supplied at construction",
                mockAttrs, attrsFromEvent);

        // Additional sanity checks on the mock to ensure the test is meaningful
        assertThat(attrsFromEvent.getLength(), is(2));
        assertThat(attrsFromEvent.getQName(0), is("first"));
        assertThat(attrsFromEvent.getValue(0), is("one"));
        assertThat(attrsFromEvent.getQName(1), is("second"));
        assertThat(attrsFromEvent.getValue(1), is("two"));
    }
}
