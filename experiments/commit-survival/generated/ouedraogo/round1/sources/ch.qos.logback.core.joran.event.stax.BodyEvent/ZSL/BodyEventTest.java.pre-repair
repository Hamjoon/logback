package ch.qos.logback.core.joran.event.stax;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import javax.xml.stream.Location;

/**
 * Unit tests for {@link BodyEvent}.
 */
public class BodyEventTest {

    /**
     * Simple concrete implementation of {@link Location} for testing purposes.
     */
    private static class SimpleLocation implements Location {
        private final int line;
        private final int column;

        SimpleLocation(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public int getLineNumber() { return line; }

        @Override public int getColumnNumber() { return column; }

        @Override public int getCharacterOffset() { return -1; }

        @Override public String getPublicId() { return null; }

        @Override public String getSystemId() { return null; }
    }

    @Test
    public void constructorAndGetters_ShouldInitializeFieldsCorrectly() {
        String initialText = "Hello";
        SimpleLocation loc = new SimpleLocation(10, 20);
        BodyEvent event = new BodyEvent(initialText, loc);

        // verify text
        assertEquals("Initial text must be returned by getText()", initialText, event.getText());

        // verify location inherited from StaxEvent
        Location retrievedLoc = event.getLocation();
        assertNotNull("Location must not be null", retrievedLoc);
        assertEquals(10, retrievedLoc.getLineNumber());
        assertEquals(20, retrievedLoc.getColumnNumber());
    }

    @Test
    public void append_ShouldConcatenateText() {
        BodyEvent event = new BodyEvent("foo", new SimpleLocation(1, 1));

        event.append("bar");
        assertEquals("foobar", event.getText());

        event.append("");
        assertEquals("foobar", event.getText());

        event.append("baz");
        assertEquals("foobarbaz", event.getText());
    }

    @Test
    public void append_WithNullInitialText_ShouldHandleGracefully() {
        // According to Java string concatenation, null becomes the literal "null"
        BodyEvent event = new BodyEvent(null, new SimpleLocation(2, 3));

        // Before append
        assertNull("Initial text is null", event.getText());

        event.append("test");
        assertEquals("nulltest", event.getText());
    }

    @Test
    public void toString_ShouldIncludeTextAndLocation() {
        SimpleLocation loc = new SimpleLocation(42, 7);
        BodyEvent event = new BodyEvent("sample", loc);

        String expected = "BodyEvent(sample)42,7";
        assertEquals("toString must follow the defined format", expected, event.toString());

        // after appending more text
        event.append("-extra");
        String expectedAfterAppend = "BodyEvent(sample-extra)42,7";
        assertEquals("toString must reflect updated text", expectedAfterAppend, event.toString());
    }

    @Test
    public void toString_WithNullText_ShouldRepresentNullLiteral() {
        SimpleLocation loc = new SimpleLocation(5, 9);
        BodyEvent event = new BodyEvent(null, loc);

        // Expected string uses "null" as the text representation
        String expected = "BodyEvent(null)5,9";
        assertEquals(expected, event.toString());

        // Append after null
        event.append("data");
        // Now text becomes "nulldata"
        String expectedAfterAppend = "BodyEvent(nulldata)5,9";
        assertEquals(expectedAfterAppend, event.toString());
    }

    @Test
    public void getLocation_ShouldReturnExactInstancePassedToConstructor() {
        SimpleLocation loc = new SimpleLocation(99, 100);
        BodyEvent event = new BodyEvent("any", loc);

        // The location returned should be the exact same instance
        assertSame("Location instance should be the one supplied to the constructor", loc, event.getLocation());
    }

    @Test
    public void getName_InheritedFromStaxEvent_ShouldBeNull() {
        // The BodyEvent constructor passes null as the name to the super constructor.
        BodyEvent event = new BodyEvent("text", new SimpleLocation(1, 1));
        assertNull("Name should be null because BodyEvent passes null to super", event.getName());
    }
}
