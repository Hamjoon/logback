package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and basic getters</li>
 *   <li>Appending text (including null handling)</li>
 *   <li>String representation via {@code toString()}</li>
 *   <li>Interaction with the inherited {@link StaxEvent} API</li>
 * </ul>
 */
public class BodyEventTest {

    /**
     * Simple concrete implementation of {@link Location} used for testing.
     */
    private static class SimpleLocation implements Location {
        private final int lineNumber;
        private final int columnNumber;
        private final int characterOffset;
        private final String publicId;
        private final String systemId;
        private final String xmlVersion;

        SimpleLocation(int lineNumber, int columnNumber) {
            this(lineNumber, columnNumber, -1, null, null, null);
        }

        SimpleLocation(int lineNumber, int columnNumber,
                       int characterOffset, String publicId,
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
        @Override public int getCharacterOffset() { return characterOffset; }
        @Override public String getPublicId() { return publicId; }
        @Override public String getSystemId() { return systemId; }
        @Override public String getXmlVersion() { return xmlVersion; }
    }

    @Test
    public void constructor_initializesFieldsCorrectly() {
        String initialText = "Hello";
        SimpleLocation loc = new SimpleLocation(10, 20);
        BodyEvent event = new BodyEvent(initialText, loc);

        // verify text
        assertEquals("Initial text should be stored", initialText, event.getText());

        // verify inherited name (null because super constructor received null)
        assertNull("Name should be null as per constructor", event.getName());

        // verify location reference
        assertSame("Location instance should be the same as supplied", loc, event.getLocation());
    }

    @Test
    public void append_concatenatesTextCorrectly() {
        BodyEvent event = new BodyEvent("Foo", new SimpleLocation(1, 1));
        event.append("Bar");
        assertEquals("FooBar", event.getText());

        // Append again to verify cumulative behaviour
        event.append("Baz");
        assertEquals("FooBarBaz", event.getText());
    }

    @Test
    public void append_handlesNullArgumentGracefully() {
        BodyEvent event = new BodyEvent("Start", new SimpleLocation(2, 2));
        event.append(null); // Java concatenates "null"
        assertEquals("Startnull", event.getText());
    }

    @Test
    public void toString_includesTextAndLocation() {
        BodyEvent event = new BodyEvent("Sample", new SimpleLocation(5, 15));
        String expected = "BodyEvent(Sample)5,15";
        assertEquals("toString format must match specification", expected, event.toString());

        // Verify with Hamcrest matcher for readability
        assertThat(event.toString(), startsWith("BodyEvent(Sample)"));
        assertThat(event.toString(), endsWith("5,15"));
    }

    @Test
    public void toString_reflectsChangesAfterAppend() {
        BodyEvent event = new BodyEvent("A", new SimpleLocation(3, 7));
        event.append("B");
        String expected = "BodyEvent(AB)3,7";
        assertEquals(expected, event.toString());
    }

    @Test
    public void constructor_allowsNullText_andAppendWorks() {
        BodyEvent event = new BodyEvent(null, new SimpleLocation(8, 4));
        // getText should return null
        assertNull(event.getText());

        // Append a non‑null string; result should be "null<appended>"
        event.append("X");
        assertEquals("nullX", event.getText());

        // Append null again; result should be "nullXnull"
        event.append(null);
        assertEquals("nullXnull", event.getText());

        // toString must use the current text value
        String expected = "BodyEvent(nullXnull)8,4";
        assertEquals(expected, event.toString());
    }

    @Test
    public void multipleInstancesMaintainIndependentState() {
        SimpleLocation loc1 = new SimpleLocation(1, 1);
        SimpleLocation loc2 = new SimpleLocation(2, 2);

        BodyEvent ev1 = new BodyEvent("One", loc1);
        BodyEvent ev2 = new BodyEvent("Two", loc2);

        ev1.append("-A");
        ev2.append("-B");

        assertEquals("One-A", ev1.getText());
        assertEquals("Two-B", ev2.getText());

        assertEquals("BodyEvent(One-A)1,1", ev1.toString());
        assertEquals("BodyEvent(Two-B)2,2", ev2.toString());
    }
}
