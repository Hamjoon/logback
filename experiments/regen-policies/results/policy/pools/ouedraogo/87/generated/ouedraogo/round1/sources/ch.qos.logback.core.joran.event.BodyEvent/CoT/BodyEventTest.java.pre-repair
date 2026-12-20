package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.xml.sax.Locator;

/**
 * Unit tests for {@link BodyEvent}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Normal behaviour of {@code getText()}, {@code append(String)} and {@code toString()}</li>
 *   <li>Edge‑cases such as {@code null} text, empty strings, trailing spaces and {@code null} arguments to {@code append}</li>
 *   <li>Correct handling of the {@link Locator} information in {@code toString()}</li>
 * </ul>
 */
public class BodyEventTest {

    /** Simple {@link Locator} implementation used for the tests. */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int offset) {}
    }

    /** -----------------------------------------------------------------------
     *  List of public methods (signatures) in BodyEvent
     *  -----------------------------------------------------------------------
     *  public String getText()
     *  public String toString()
     *  public void append(String str)
     *  -----------------------------------------------------------------------
     */

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetText_TrimsTrailingSpaces() {
        Locator loc = new SimpleLocator(10, 20);
        BodyEvent be = new BodyEvent("  hello world   ", loc);
        assertEquals("  hello world", be.getText()); // only trailing spaces removed
    }

    @Test
    public void testGetText_NullTextReturnsNull() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent be = new BodyEvent(null, loc);
        assertNull(be.getText());
    }

    @Test
    public void testGetText_EmptyString() {
        Locator loc = new SimpleLocator(5, 5);
        BodyEvent be = new BodyEvent("", loc);
        assertEquals("", be.getText());
    }

    @Test
    public void testAppend_AppendsText() {
        Locator loc = new SimpleLocator(2, 3);
        BodyEvent be = new BodyEvent("start", loc);
        be.append("-middle-");
        be.append("end");
        assertEquals("start-middle-end", be.getText());
    }

    @Test
    public void testAppend_WhenInitialTextIsNull() {
        Locator loc = new SimpleLocator(3, 4);
        BodyEvent be = new BodyEvent(null, loc);
        be.append("abc");
        // Java string concatenation turns null into the literal "null"
        assertEquals("nullabc", be.getText());
    }

    @Test
    public void testAppend_WithNullArgument() {
        Locator loc = new SimpleLocator(6, 7);
        BodyEvent be = new BodyEvent("prefix", loc);
        be.append(null);
        // "prefix" + null -> "prefixnull"
        assertEquals("prefixnull", be.getText());
    }

    @Test
    public void testToString_IncludesTrimmedTextAndLocatorInfo() {
        Locator loc = new SimpleLocator(12, 34);
        BodyEvent be = new BodyEvent("  data   ", loc);
        String expected = "BodyEvent(data)12,34";
        assertEquals(expected, be.toString());
    }

    // -----------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // -----------------------------------------------------------------------

    @Test
    public void testGetText_OnlySpaces() {
        Locator loc = new SimpleLocator(8, 9);
        BodyEvent be = new BodyEvent("    ", loc);
        // trim() on a string containing only spaces returns an empty string
        assertEquals("", be.getText());
    }

    @Test
    public void testAppend_MultipleCallsMaintainTrimmingBehavior() {
        Locator loc = new SimpleLocator(15, 25);
        BodyEvent be = new BodyEvent("a ", loc);
        be.append("b   ");
        be.append("c");
        // getText() trims only trailing spaces of the final concatenated string
        assertEquals("a b   c", be.getText());
    }

    @Test
    public void testToString_WithZeroLocatorValues() {
        Locator loc = new SimpleLocator(0, 0);
        BodyEvent be = new BodyEvent("txt", loc);
        String expected = "BodyEvent(txt)0,0";
        assertEquals(expected, be.toString());
    }

    @Test
    public void testAppend_LargeStringPerformance() {
        Locator loc = new SimpleLocator(1, 1);
        BodyEvent be = new BodyEvent("", loc);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            sb.append("x");
        }
        String large = sb.toString();
        be.append(large);
        assertEquals(large, be.getText());
    }

    // -----------------------------------------------------------------------
    // Verification of inherited public methods (behaviour inherited from SaxEvent)
    // -----------------------------------------------------------------------

    @Test
    public void testInheritedGettersReturnValuesPassedToSuperConstructor() {
        // SaxEvent fields are final public, we can read them directly.
        Locator loc = new SimpleLocator(42, 24);
        BodyEvent be = new BodyEvent("any", loc);
        assertNull(be.namespaceURI);
        assertNull(be.localName);
        assertNull(be.qName);
        assertSame(loc, be.locator);
    }
}
