package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import javax.xml.stream.Location;

/**
 * Unit tests for {@link StaxEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct construction of a {@code StaxEvent} instance.</li>
 *   <li>Behaviour of {@code getName()} for normal, empty and {@code null} values.</li>
 *   <li>Behaviour of {@code getLocation()} for normal and {@code null} values.</li>
 *   <li>Reference stability – the same {@link Location} instance returned on each call.</li>
 * </ul>
 */
public class StaxEventTest {

    /**
     * A very small concrete implementation of {@link Location} used only for testing.
     * All methods return deterministic, hard‑coded values.
     */
    private static class DummyLocation implements Location {

        private final int lineNumber;
        private final int columnNumber;
        private final long characterOffset;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        DummyLocation(int lineNumber, int columnNumber, long characterOffset,
                      String publicId, String systemId, String xmlVersion) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
            this.xmlVersion = xmlVersion;
        }

        @Override public int getLineNumber() {
            return lineNumber;
        }

        @Override public int getColumnNumber() {
            return columnNumber;
        }

        @Override public long getCharacterOffset() {
            return characterOffset;
        }

        @Override public String getPublicId() {
            return publicId;
        }

        @Override public String getSystemId() {
            return systemId;
        }

        @Override public String getXmlVersion() {
            return xmlVersion;
        }
    }

    @Test
    public void testConstructorAssignsNameAndLocation() {
        String expectedName = "myElement";
        DummyLocation expectedLocation = new DummyLocation(
                42,                // lineNumber
                13,                // columnNumber
                1234L,             // characterOffset
                "publicId",        // publicId
                "systemId",        // systemId
                "1.0"              // xmlVersion
        );

        StaxEvent event = new StaxEvent(expectedName, expectedLocation);

        // Verify getters return exactly what was passed to the constructor
        assertEquals("Name should be stored unchanged", expectedName, event.getName());
        assertSame("Location instance should be stored unchanged", expectedLocation, event.getLocation());
    }

    @Test
    public void testGetNameWithEmptyString() {
        StaxEvent event = new StaxEvent("", null);
        assertEquals("Empty string name must be returned unchanged", "", event.getName());
    }

    @Test
    public void testGetNameWhenNull() {
        StaxEvent event = new StaxEvent(null, null);
        assertNull("Name should be null when constructed with null", event.getName());
    }

    @Test
    public void testGetLocationWhenNull() {
        StaxEvent event = new StaxEvent("anyName", null);
        assertNull("Location should be null when constructed with null", event.getLocation());
    }

    @Test
    public void testLocationPropertiesArePreserved() {
        DummyLocation location = new DummyLocation(
                7,      // lineNumber
                3,      // columnNumber
                256L,   // characterOffset
                "pub",  // publicId
                "sys",  // systemId
                "1.1"   // xmlVersion
        );

        StaxEvent event = new StaxEvent("elem", location);
        Location returned = event.getLocation();

        // Ensure the returned Location reports the same values as the original stub
        assertEquals(7, returned.getLineNumber());
        assertEquals(3, returned.getColumnNumber());
        assertEquals(256L, returned.getCharacterOffset());
        assertEquals("pub", returned.getPublicId());
        assertEquals("sys", returned.getSystemId());
        assertEquals("1.1", returned.getXmlVersion());
    }

    @Test
    public void testGetLocationReturnsSameInstanceOnRepeatedCalls() {
        DummyLocation location = new DummyLocation(1, 1, 0L, null, null, null);
        StaxEvent event = new StaxEvent("repeat", location);

        Location firstCall = event.getLocation();
        Location secondCall = event.getLocation();

        assertSame("Repeated calls to getLocation() must return the same instance",
                firstCall, secondCall);
    }
}
