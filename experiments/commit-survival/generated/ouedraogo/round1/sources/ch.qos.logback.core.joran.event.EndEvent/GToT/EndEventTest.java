package ch.qos.logback.core.joran.event;

import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class EndEventTest {

    /** -----------------------------------------------------------------
     *  Simple concrete implementation of {@link Locator} used by the tests.
     *  ----------------------------------------------------------------- */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override
        public String getPublicId() {
            return null;
        }

        @Override
        public String getSystemId() {
            return null;
        }

        @Override
        public int getLineNumber() {
            return lineNumber;
        }

        @Override
        public int getColumnNumber() {
            return columnNumber;
        }

        @Override
        public int getCharacterOffset() {
            return -1;
        }

        @Override
        public String getXMLVersion() {
            return null;
        }
    }

    /** -----------------------------------------------------------------
     *  1. Basic functionality – toString()
     *  ----------------------------------------------------------------- */
    @Test
    public void testToStringBasic() {
        Locator locator = new SimpleLocator(10, 20);
        EndEvent event = new EndEvent("nsURI", "local", "qName", locator);
        String expected = "  EndEvent(qName)  [10,20]";
        assertEquals(expected, event.toString());
    }

    /** -----------------------------------------------------------------
     *  2. Inherited getters (namespaceURI, localName, qName, locator)
     *  ----------------------------------------------------------------- */
    @Test
    public void testInheritedGetters() {
        Locator locator = new SimpleLocator(5, 7);
        EndEvent event = new EndEvent("http://example.com/ns", "myLocal", "myQName", locator);

        assertEquals("http://example.com/ns", event.getNamespaceURI());
        assertEquals("myLocal", event.getLocalName());
        assertEquals("myQName", event.getQName());
        assertSame(locator, event.getLocator());
    }

    /** -----------------------------------------------------------------
     *  3. Edge case – null qName (should be printed as “null”)
     *  ----------------------------------------------------------------- */
    @Test
    public void testToStringWithNullQName() {
        Locator locator = new SimpleLocator(1, 2);
        EndEvent event = new EndEvent("ns", "local", null, locator);
        String expected = "  EndEvent(null)  [1,2]";
        assertEquals(expected, event.toString());
    }

    /** -----------------------------------------------------------------
     *  4. Edge case – negative line/column numbers (still displayed)
     *  ----------------------------------------------------------------- */
    @Test
    public void testToStringWithNegativeLineColumn() {
        Locator locator = new SimpleLocator(-5, -8);
        EndEvent event = new EndEvent("ns", "local", "qName", locator);
        String expected = "  EndEvent(qName)  [-5,-8]";
        assertEquals(expected, event.toString());
    }

    /** -----------------------------------------------------------------
     *  5. Edge case – null locator (toString should throw NPE)
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullLocatorThrowsNPE() {
        EndEvent event = new EndEvent("ns", "local", "qName", null);
        // The following call is expected to throw NPE because locator is null
        event.toString();
    }

    /** -----------------------------------------------------------------
     *  6. Edge case – null locator (getter should simply return null)
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetLocatorReturnsNullWhenLocatorIsNull() {
        EndEvent event = new EndEvent("ns", "local", "qName", null);
        assertNull(event.getLocator());
    }
}
