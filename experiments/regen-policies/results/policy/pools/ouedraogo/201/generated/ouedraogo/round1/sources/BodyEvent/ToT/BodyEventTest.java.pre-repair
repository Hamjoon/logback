package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.xml.sax.Locator;

/**
 * Comprehensive JUnit‑4 test suite for {@link BodyEvent}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with various {@code text} values (null, empty, spaces, normal text).</li>
 *   <li>{@link BodyEvent#getText()} – trimming behaviour and null handling.</li>
 *   <li>{@link BodyEvent#append(String)} – normal appends, appending {@code null}, and effect on {@code getText()}.</li>
 *   <li>{@link BodyEvent#toString()} – correct formatting, inclusion of trimmed text and locator line/column numbers.</li>
 *   <li>Locator exposure via {@link SaxEvent#getLocator()}.</li>
 * </ul>
 *
 * No mocking of library classes (SaxEvent, BodyEvent) is performed; only the external
 * {@link Locator} interface is mocked with Mockito, which is permitted.
 */
public class BodyEventTest {

    private static final int LINE_NUMBER = 42;
    private static final int COLUMN_NUMBER = 7;
    private Locator locator;

    @Before
    public void setUp() {
        // Create a mock Locator that returns predictable line/column numbers.
        locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(LINE_NUMBER);
        Mockito.when(locator.getColumnNumber()).thenReturn(COLUMN_NUMBER);
    }

    /*** --------------------- getText() tests --------------------- ***/

    @Test
    public void getText_ShouldReturnTrimmedString_WhenTextHasLeadingAndTrailingSpaces() {
        BodyEvent be = new BodyEvent("  hello world  ", locator);
        assertEquals("hello world", be.getText());
    }

    @Test
    public void getText_ShouldReturnEmptyString_WhenTextIsOnlySpaces() {
        BodyEvent be = new BodyEvent("   \t   ", locator);
        assertEquals("", be.getText());
    }

    @Test
    public void getText_ShouldReturnSameString_WhenTextHasNoSurroundingSpaces() {
        BodyEvent be = new BodyEvent("foo", locator);
        assertEquals("foo", be.getText());
    }

    @Test
    public void getText_ShouldReturnNull_WhenTextIsNull() {
        BodyEvent be = new BodyEvent(null, locator);
        assertNull(be.getText());
    }

    /*** --------------------- append(String) tests --------------------- ***/

    @Test
    public void append_ShouldConcatenateString_ToExistingText() {
        BodyEvent be = new BodyEvent("start", locator);
        be.append("-middle-");
        be.append("end");
        assertEquals("start-middle-end", be.getText());
    }

    @Test
    public void append_ShouldTreatNullArgument_AsLiteralNullString() {
        BodyEvent be = new BodyEvent("prefix", locator);
        be.append(null); // results in "prefixnull"
        assertEquals("prefixnull", be.getText());
    }

    @Test
    public void append_ShouldHandleInitialNullText() {
        BodyEvent be = new BodyEvent(null, locator);
        be.append("first");
        // The internal field becomes "nullfirst" because of string concatenation with a null reference.
        assertEquals("nullfirst", be.getText());
    }

    /*** --------------------- toString() tests --------------------- ***/

    @Test
    public void toString_ShouldContainTrimmedText_AndLocatorPosition() {
        BodyEvent be = new BodyEvent("  spaced text  ", locator);
        String expected = "BodyEvent(spaced text)" + LINE_NUMBER + "," + COLUMN_NUMBER;
        assertEquals(expected, be.toString());
    }

    @Test
    public void toString_ShouldHandleNullTextGracefully() {
        BodyEvent be = new BodyEvent(null, locator);
        String expected = "BodyEvent(null)" + LINE_NUMBER + "," + COLUMN_NUMBER;
        assertEquals(expected, be.toString());
    }

    @Test
    public void toString_ShouldReflectAppendedContent() {
        BodyEvent be = new BodyEvent("a", locator);
        be.append("b");
        be.append("c");
        String expected = "BodyEvent(abc)" + LINE_NUMBER + "," + COLUMN_NUMBER;
        assertEquals(expected, be.toString());
    }

    /*** --------------------- SaxEvent (super‑class) exposure --------------------- ***/

    @Test
    public void getLocator_ShouldReturnTheLocatorProvidedAtConstruction() {
        BodyEvent be = new BodyEvent("text", locator);
        assertSame(locator, be.getLocator());
    }

    @Test
    public void getNamespaceURI_LocalName_QName_ShouldAllBeNull_AsPerConstructor() {
        BodyEvent be = new BodyEvent("text", locator);
        assertNull(be.getNamespaceURI());
        assertNull(be.getLocalName());
        assertNull(be.getQName());
    }

    /*** --------------------- Combined behavioural test --------------------- ***/

    @Test
    public void combinedScenario_MultipleOperations_ProduceConsistentState() {
        BodyEvent be = new BodyEvent("  init  ", locator);
        // Initial state
        assertEquals("init", be.getText());
        assertEquals("BodyEvent(init)" + LINE_NUMBER + "," + COLUMN_NUMBER, be.toString());

        // Append and re‑check
        be.append("-append");
        assertEquals("init-append", be.getText());
        assertEquals("BodyEvent(init-append)" + LINE_NUMBER + "," + COLUMN_NUMBER, be.toString());

        // Append null and verify the quirky "null" literal handling
        be.append(null);
        assertEquals("init-appendnull", be.getText());
        assertEquals("BodyEvent(init-appendnull)" + LINE_NUMBER + "," + COLUMN_NUMBER, be.toString());
    }
}
