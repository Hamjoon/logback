package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Unit tests for {@link BodyEvent}.
 *
 * These tests exercise all public behaviour:
 * <ul>
 *   <li>construction with various text values</li>
 *   <li>{@link BodyEvent#getText()} trimming logic</li>
 *   <li>{@link BodyEvent#append(String)} concatenation behaviour</li>
 *   <li>{@link BodyEvent#toString()} formatting including locator information</li>
 * </ul>
 */
public class BodyEventTest {

    /**
     * Helper to create a Locator with deterministic line/column numbers.
     */
    private static LocatorImpl createLocator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    @Test
    public void getText_TrimsBothLeadingAndTrailingWhitespace() {
        LocatorImpl loc = createLocator(10, 20);
        BodyEvent ev = new BodyEvent("  hello world  ", loc);
        // The implementation uses String.trim(), which removes both leading and trailing spaces.
        assertEquals("hello world", ev.getText());
    }

    @Test
    public void getText_ReturnsNullWhenUnderlyingTextIsNull() {
        LocatorImpl loc = createLocator(1, 1);
        BodyEvent ev = new BodyEvent(null, loc);
        assertNull(ev.getText());
    }

    @Test
    public void getText_DoesNotAlterInternalStateWhenTextHasNoWhitespace() {
        LocatorImpl loc = createLocator(5, 5);
        BodyEvent ev = new BodyEvent("noSpace", loc);
        assertEquals("noSpace", ev.getText());
        // calling again should return the same trimmed value
        assertEquals("noSpace", ev.getText());
    }

    @Test
    public void append_ConcatenatesStringToExistingText() {
        LocatorImpl loc = createLocator(2, 3);
        BodyEvent ev = new BodyEvent("start", loc);
        ev.append("-middle");
        ev.append("-end");
        // The internal text should now be "start-middle-end"
        assertEquals("start-middle-end", ev.getText());
    }

    @Test
    public void append_WithNullInitialTextCreatesLiteralNullPrefix() {
        LocatorImpl loc = createLocator(7, 8);
        BodyEvent ev = new BodyEvent(null, loc);
        ev.append("abc");
        // Java string concatenation treats null as the literal "null"
        assertEquals("nullabc", ev.getText());
    }

    @Test
    public void append_WithEmptyStringLeavesTextUnchanged() {
        LocatorImpl loc = createLocator(9, 9);
        BodyEvent ev = new BodyEvent("base", loc);
        ev.append("");
        assertEquals("base", ev.getText());
    }

    @Test
    public void toString_IncludesTrimmedTextAndLocatorInfo() {
        LocatorImpl loc = createLocator(12, 34);
        BodyEvent ev = new BodyEvent("  spaced text  ", loc);
        // Expected format: BodyEvent(trimmedText)line,column
        String expected = "BodyEvent(spaced text)12,34";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void toString_HandlesNullTextGracefully() {
        LocatorImpl loc = createLocator(3, 4);
        BodyEvent ev = new BodyEvent(null, loc);
        // When text is null, getText() returns null, and string concatenation yields "null"
        String expected = "BodyEvent(null)3,4";
        assertEquals(expected, ev.toString());
    }

    @Test
    public void getText_AfterMultipleAppendsAndTrims() {
        LocatorImpl loc = createLocator(15, 25);
        BodyEvent ev = new BodyEvent("  a", loc);
        ev.append("b  ");
        ev.append("   c");
        // Internal text becomes "  ab  "   c"
        // After trim() we expect "ab  "   c" without leading spaces
        assertEquals("ab  \"   c", ev.getText());
    }

    @Test
    public void constructor_PackagePrivateAccess_AllowsCreationWithinSamePackage() {
        // This test simply ensures that the package‑private constructor can be called from a test
        // located in the same package. No assertion needed; if compilation succeeds the test passes.
        LocatorImpl loc = createLocator(0, 0);
        BodyEvent ev = new BodyEvent("test", loc);
        assertNotNull(ev);
        assertEquals("test", ev.getText());
    }
}
