package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import org.xml.sax.InputSource;

import static org.junit.Assert.*;

public class SaxEventRecorder_resolveEntity_1_STest {

    @Test
    public void testResolveEntity() throws Exception {
        // Arrange: create a recorder and give it a minimal context
        SaxEventRecorder recorder = new SaxEventRecorder();
        Context ctx = new ContextBase();
        recorder.setContext(ctx);

        // Act & Assert: known Logback DTD – should be resolved to a non‑null InputSource
        String knownSystemId = "http://example.com/logback.dtd";
        InputSource knownSource = recorder.resolveEntity(null, knownSystemId);
        assertNotNull("InputSource should be returned for a known logback.dtd", knownSource);
        assertNotNull("ByteStream of the InputSource must not be null", knownSource.getByteStream());
        assertEquals("SystemId must be preserved", knownSystemId, knownSource.getSystemId());

        // Act & Assert: unknown systemId – should return null
        InputSource unknownSource = recorder.resolveEntity(null, "unknown.dtd");
        assertNull("InputSource must be null for an unknown systemId", unknownSource);
    }
}
