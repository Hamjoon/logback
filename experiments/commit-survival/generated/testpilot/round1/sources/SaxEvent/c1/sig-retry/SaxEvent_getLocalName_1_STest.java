package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_STest {

    @Test
    public void testGetLocalName() {
        // The actual event type constant is not required for this test,
        // because getLocalName() does not depend on it. Using a dummy value (e.g., 0)
        // avoids the compilation error caused by the missing START_ELEMENT constant.
        SaxEvent event = new SaxEvent(0, "elem", null, "myLocal", null);
        assertEquals("myLocal", event.getLocalName());

        // Event with a null local name
        SaxEvent eventNull = new SaxEvent(0, "elem", null, null, null);
        assertNull(eventNull.getLocalName());
    }
}
