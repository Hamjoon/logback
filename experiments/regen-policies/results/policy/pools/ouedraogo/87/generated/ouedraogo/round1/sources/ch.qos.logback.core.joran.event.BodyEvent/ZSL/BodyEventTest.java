package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.Locator;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with a valid {@link Locator}</li>
 *   <li>{@link BodyEvent#getText()} trimming behaviour and null handling</li>
 *   <li>{@link BodyEvent#append(String)} concatenation logic</li>
 *   <li>{@link BodyEvent#toString()} formatting and integration with {@link Locator}</li>
 * </ul>
 */
public class BodyEventTest {

    /**
     * Minimal {@link Locator} implementation used only for testing.
     * It allows us to control line/column numbers without pulling in any
     * external library implementation.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }

        // The remaining methods are not needed for the current tests;
        // they return neutral/default values.
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    }

    @Test
    public void testGetTextTrimsTrailingAndLeadingSpaces() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent event = new BodyEvent("  hello world   ", loc);
        assertEquals("hello world", event.getText());
    }

    @Test
    public void testGetTextReturnsNullWhenTextIsNull() {
        Locator loc = new SimpleLocator(2, 5);
        BodyEvent event = new BodyEvent(null, loc);
        assertNull(event.getText());
    }

    @Test
    public void testAppendConcatenatesCorrectly() {
        Locator loc = new SimpleLocator(3, 10);
        BodyEvent event = new BodyEvent("foo", loc);
        event.append("bar");
        assertEquals("foobar", event.getText());

        // Append another piece and verify cumulative result
        event.append("baz");
        assertEquals("foobarbaz", event.getText());
    }

    @Test
    public void testAppendWithNullStringResultsInLiteralNull() {
        Locator loc = new SimpleLocator(4, 20);
        BodyEvent event = new BodyEvent("start", loc);
        event.append(null);
        // Java's string concatenation with null yields the literal "null"
        assertEquals("startnull", event.getText());
    }

    @Test
    public void testToStringUsesTrimmedTextAndLocatorInfo() {
        Locator loc = new SimpleLocator(10, 20);
        BodyEvent event = new BodyEvent("  spaced text  ", loc);
        String expected = "BodyEvent(spaced text)10,20";
        assertEquals(expected, event.toString());
    }

    @Test
    public void testMultipleAppendsAndFinalTrim() {
        Locator loc = new SimpleLocator(7, 15);
        BodyEvent event = new BodyEvent("  a  ", loc);
        event.append(" b ");
        event.append("c   ");
        // The internal text becomes "  a   b c   "
        // After trimming, expected result is "a   b c"
        assertEquals("a   b c", event.getText());
    }

    @Test
    public void testLocatorIsPreservedAfterConstruction() {
        SimpleLocator loc = new SimpleLocator(42, 99);
        BodyEvent event = new BodyEvent("data", loc);
        // SaxEvent exposes the locator as a public final field and via getter
        assertSame(loc, event.locator);
        assertSame(loc, event.getLocator());
        assertEquals(42, event.getLocator().getLineNumber());
        assertEquals(99, event.getLocator().getColumnNumber());
    }

    @Test
    public void testToStringReflectsLocatorChangesWhenLocatorIsMutable() {
        // Even though Locator is typically immutable, this test proves that
        // BodyEvent uses the locator instance at the time of toString().
        SimpleLocator loc = new SimpleLocator(5, 5);
        BodyEvent event = new BodyEvent("text", loc);
        assertEquals("BodyEvent(text)5,5", event.toString());

        // Replace with a new locator instance
        SimpleLocator newLoc = new SimpleLocator(8, 12);
        // Direct field access is allowed because it's public in SaxEvent
        event.locator = newLoc;
        assertEquals("BodyEvent(text)8,12", event.toString());
    }
}
