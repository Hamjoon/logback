package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link EndEvent}.
 * These tests verify that the {@code toString()} representation is built correctly
 * and that the accessor methods inherited from {@link StaxEvent} return the
 * values supplied via the constructor.
 */
public class EndEventTest {

    /**
     * Simple concrete implementation of {@link Location} used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final long characterOffset;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        SimpleLocation(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, -1, null, null, null);
        }

        SimpleLocation(int lineNumber, int columnNumber,
                       long characterOffset, String publicId,
                       String systemId, String xmlVersion) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
            this.characterOffset = characterOffset;
            this.publicId = publicId;
            this.systemId = systemId;
            this.xmlVersion = xmlVersion;
        }

        @Override public int getLineNumber() { return lineNumber; }

        @Override public int getColumnNumber() { return columnNumber; }

        @Override public long getCharacterOffset() { return characterOffset; }

        @Override public String getPublicId() { return publicId; }

        @Override public String getSystemId() { return systemId; }

        @Override public String getXMLVersion() { return xmlVersion; }
    }

    @Test
    public void testToStringFormatsCorrectly() {
        Location loc = new SimpleLocation(10, 20);
        EndEvent event = new EndEvent("myElement", loc);

        String expected = "EndEvent(myElement)  [10,20]";
        assertEquals("toString() should produce the expected format", expected, event.toString());
    }

    @Test
    public void testGetNameAndLocationReturnConstructorValues() {
        Location loc = new SimpleLocation(5, 7);
        String name = "sample";
        EndEvent event = new EndEvent(name, loc);

        assertEquals("getName() must return the name supplied to the constructor", name, event.getName());
        assertSame("getLocation() must return the exact Location instance supplied", loc, event.getLocation());
    }

    @Test
    public void testToStringHandlesSpecialCharactersInName() {
        Location loc = new SimpleLocation(1, 2);
        String specialName = "elem \"with\" spaces & symbols";
        EndEvent event = new EndEvent(specialName, loc);

        String expected = "EndEvent(" + specialName + ")  [1,2]";
        assertEquals("toString() must correctly embed special characters in the name", expected, event.toString());
    }

    @Test
    public void testToStringWithNullName() {
        Location loc = new SimpleLocation(3, 4);
        EndEvent event = new EndEvent(null, loc);

        String expected = "EndEvent(null)  [3,4]";
        assertEquals("toString() should handle a null name gracefully", expected, event.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringThrowsNPEWhenLocationIsNull() {
        // According to the implementation, location is dereferenced without a null‑check.
        EndEvent event = new EndEvent("any", null);
        // This call must throw NullPointerException.
        event.toString();
    }
}
