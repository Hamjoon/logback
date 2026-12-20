package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Comprehensive JUnit‑4 test suite for {@link BodyEvent}.
 *
 * The tests cover:
 *   • Normal behaviour of each public method.
 *   • Edge‑cases such as null values and trimming.
 *   • Expected failures (e.g., NPE when locator is null).
 *
 * No external library code is used beyond the classes provided in the
 * assignment and Mockito for creating a simple {@link Locator} mock.
 */
public class BodyEventTest {

    private Locator mockLocator;

    @Before
    public void setUp() {
        // Create a mock Locator that returns deterministic line/column numbers.
        mockLocator = Mockito.mock(Locator.class);
        Mockito.when(mockLocator.getLineNumber()).thenReturn(10);
        Mockito.when(mockLocator.getColumnNumber()).thenReturn(20);
    }

    /* -------------------------------------------------------------
     * Tests for getText()
     * ------------------------------------------------------------- */

    @Test
    public void getText_ShouldTrimTrailingSpaces() {
        BodyEvent ev = new BodyEvent(" hello world   ", mockLocator);
        assertEquals(" hello world", ev.getText()); // leading space kept, trailing removed
    }

    @Test
    public void getText_WithNullText_ShouldReturnNull() {
        BodyEvent ev = new BodyEvent(null, mockLocator);
        assertNull(ev.getText());
    }

    @Test
    public void getText_WithOnlyTrailingSpaces_ShouldReturnEmptyString() {
        BodyEvent ev = new BodyEvent("   ", mockLocator);
        assertEquals("", ev.getText());
    }

    /* -------------------------------------------------------------
     * Tests for append(String)
     * ------------------------------------------------------------- */

    @Test
    public void append_NonNullString_ShouldConcatenate() {
        BodyEvent ev = new BodyEvent("start", mockLocator);
        ev.append("-middle-");
        assertEquals("start-middle-", ev.getText());
    }

    @Test
    public void append_WhenOriginalTextIsNull_ShouldTreatNullAsString() {
        BodyEvent ev = new BodyEvent(null, mockLocator);
        ev.append("abc");
        // Java string concatenation with a null left operand yields "nullabc"
        assertEquals("nullabc", ev.getText());
    }

    @Test
    public void append_NullArgument_ShouldAppendLiteralNull() {
        BodyEvent ev = new BodyEvent("base", mockLocator);
        ev.append(null);
        assertEquals("basenull", ev.getText());
    }

    /* -------------------------------------------------------------
     * Tests for toString()
     * ------------------------------------------------------------- */

    @Test
    public void toString_ShouldIncludeTrimmedTextAndLocatorInfo() {
        BodyEvent ev = new BodyEvent("data   ", mockLocator);
        String result = ev.toString();
        assertThat(result, startsWith("BodyEvent(data)"));
        assertThat(result, endsWith("10,20"));
        assertEquals("BodyEvent(data)10,20", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_WithNullLocator_ShouldThrowNPE() {
        // The constructor accepts a null Locator; calling toString() will dereference it.
        BodyEvent ev = new BodyEvent("any", null);
        ev.toString(); // should raise NPE
    }

    /* -------------------------------------------------------------
     * Additional sanity test: ensure that the super‑class fields are
     * correctly initialised (they are public final, so we can read them).
     * ------------------------------------------------------------- */

    @Test
    public void superClassFields_ShouldBeNullWhenConstructedViaPackageConstructor() {
        BodyEvent ev = new BodyEvent("x", mockLocator);
        assertNull(ev.namespaceURI);
        assertNull(ev.localName);
        assertNull(ev.qName);
        assertSame(mockLocator, ev.locator);
    }
}
