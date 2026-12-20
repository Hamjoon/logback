package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventRecorder_getLastEvent_10_STest {

    @Test
    public void testGetLastEvent() throws Exception {
        // Arrange – create a recorder with a dummy Context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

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

        // Verify that the recorded event contains the expected element name.
        // We use toString() because the exact accessor methods may vary across
        // Logback versions, but the string representation always includes the
        // qualified name of the element.
        assertThat(recorder.getLastEvent().toString(), containsString("testElement"));
    }
}
