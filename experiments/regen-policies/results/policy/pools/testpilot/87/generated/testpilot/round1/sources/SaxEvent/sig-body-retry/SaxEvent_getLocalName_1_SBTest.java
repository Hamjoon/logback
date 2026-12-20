package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEvent_getLocalName_1_SBTest {

    @Test
    public void testGetLocalName() {
        String expectedLocalName = "myElement";

        // SaxEvent constructor signature: SaxEvent(String namespaceURI,
        //                                          String localName,
        //                                          String qName,
        //                                          Locator locator)
        // We only care about the localName, so the other arguments can be null.
        SaxEvent event = new SaxEvent(null, expectedLocalName, null, null);

        assertEquals(expectedLocalName, event.getLocalName());
    }
}
