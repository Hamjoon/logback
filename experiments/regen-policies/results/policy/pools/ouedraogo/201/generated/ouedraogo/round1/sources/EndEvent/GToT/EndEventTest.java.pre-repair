package ch.qos.logback.core.joran.event;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

/**
 * Comprehensive JUnit‑4 test suite for {@link EndEvent}.
 *
 * The tests cover:
 *   • normal construction and getter behaviour,
 *   • the {@code toString()} format,
 *   • edge‑cases such as null arguments, negative/zero line numbers,
 *   • and the expected NullPointerException when the locator is null.
 */
public class EndEventTest {

    /** Helper to create a LocatorImpl with the given line/column numbers. */
    private static Locator locator(int line, int column) {
        LocatorImpl loc = new LocatorImpl();
        loc.setLineNumber(line);
        loc.setColumnNumber(column);
        return loc;
    }

    /* --------------------------------------------------------------------- */
    /*  Basic construction & getter tests                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndGetters_normalValues() {
        String ns = "http://example.com/ns";
        String local = "localName";
        String qName = "prefix:localName";
        Locator loc = locator(12, 34);

        EndEvent ev = new EndEvent(ns, local, qName, loc);

        assertThat(ev.getNamespaceURI(), is(ns));
        assertThat(ev.getLocalName(), is(local));
        assertThat(ev.getQName(), is(qName));
        assertThat(ev.getLocator(), sameInstance(loc));
    }

    @Test
    public void testConstructorAndGetters_nullValues() {
        EndEvent ev = new EndEvent(null, null, null, null);

        assertNull(ev.getNamespaceURI());
        assertNull(ev.getLocalName());
        assertNull(ev.getQName());
        assertNull(ev.getLocator());
    }

    /* --------------------------------------------------------------------- */
    /*  toString() normal behaviour                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_normal() {
        String qName = "myElement";
        Locator loc = locator(7, 19);
        EndEvent ev = new EndEvent("ns", "local", qName, loc);

        String result = ev.toString();

        // Expected pattern: "  EndEvent(myElement)  [7,19]"
        assertThat(result, is("  EndEvent(" + qName + ")  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]"));
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests for toString()                                        */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToString_nullLocator_throwsNPE() {
        EndEvent ev = new EndEvent("ns", "local", "qName", null);
        ev.toString(); // should throw NPE because locator is dereferenced
    }

    @Test
    public void testToString_nullQName() {
        Locator loc = locator(3, 5);
        EndEvent ev = new EndEvent("ns", "local", null, loc);

        String result = ev.toString();

        // qName part becomes the string "null"
        assertThat(result, is("  EndEvent(null)  [" + loc.getLineNumber() + "," + loc.getColumnNumber() + "]"));
    }

    @Test
    public void testToString_negativeLineAndColumn() {
        Locator loc = locator(-5, -10);
        EndEvent ev = new EndEvent("ns", "local", "elem", loc);

        String result = ev.toString();

        assertThat(result, is("  EndEvent(elem)  [-5,-10]"));
    }

    @Test
    public void testToString_zeroLineAndColumn() {
        Locator loc = locator(0, 0);
        EndEvent ev = new EndEvent("ns", "local", "elem", loc);

        String result = ev.toString();

        assertThat(result, is("  EndEvent(elem)  [0,0]"));
    }

    /* --------------------------------------------------------------------- */
    /*  Direct getter tests (redundant but explicit)                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetNamespaceURI() {
        EndEvent ev = new EndEvent("uri", "ln", "qn", locator(1, 1));
        assertEquals("uri", ev.getNamespaceURI());
    }

    @Test
    public void testGetLocalName() {
        EndEvent ev = new EndEvent("uri", "ln", "qn", locator(1, 1));
        assertEquals("ln", ev.getLocalName());
    }

    @Test
    public void testGetQName() {
        EndEvent ev = new EndEvent("uri", "ln", "qn", locator(1, 1));
        assertEquals("qn", ev.getQName());
    }

    @Test
    public void testGetLocator() {
        Locator loc = locator(42, 24);
        EndEvent ev = new EndEvent("uri", "ln", "qn", loc);
        assertSame(loc, ev.getLocator());
    }
}
