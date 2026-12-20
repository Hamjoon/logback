package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_getLastEvent_10_STest {

    @Test
    public void testGetLastEvent() throws Exception {
        // Arrange – create a recorder with a dummy ContextAware
        Context context = new ContextBase();
        ContextAware contextAware = new ContextAwareImpl(context, "testRecorder");
        SaxEventRecorder recorder = new SaxEventRecorder(contextAware);

        // Act & Assert – before any event the result must be null
        assertThat(recorder.getLastEvent(), is(nullValue()));

        // Record a simple startElement event
        String uri = "";
        String localName = "";
        String qName = "testElement";
        Attributes attrs = new AttributesImpl(); // empty attribute list
        recorder.startElement(uri, localName, qName, attrs);

        // The last event should now be the one we just recorded
        assertThat(recorder.getLastEvent(), is(notNullValue()));
        assertThat(recorder.getLastEvent().getName(), is(equalTo("testElement")));
        assertThat(recorder.getLastEvent().getNamespaceURI(), is(equalTo(uri)));
        assertThat(recorder.getLastEvent().getAttributes(), is(sameInstance(attrs)));
    }
}
