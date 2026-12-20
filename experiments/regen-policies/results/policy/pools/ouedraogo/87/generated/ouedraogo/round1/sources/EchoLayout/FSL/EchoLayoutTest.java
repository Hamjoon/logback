package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoLayoutTest {

    /**
     * Simple sanity check that EchoLayout implements the Layout interface.
     */
    @Test
    public void testImplementsLayout() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertTrue("EchoLayout should implement Layout", layout instanceof Layout);
    }

    /**
     * Verify that the default header/footer related methods inherited from LayoutBase
     * return {@code null} when nothing has been set.
     */
    @Test
    public void testDefaultHeadersAndFootersAreNull() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
        assertNull(layout.getContentType());
    }

    /**
     * The core behaviour: a non‑null String is echoed followed by the line separator.
     */
    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "hello world";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    /**
     * Empty strings must still have the line separator appended.
     */
    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR; // "" + lineSeparator
        assertEquals(expected, layout.doLayout(input));
    }

    /**
     * A {@code null} event is converted to the literal string {@code "null"} by
     * Java's string concatenation, then the line separator is appended.
     */
    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(null));
    }

    /**
     * Verify that objects of any type are handled via {@code toString()}.
     */
    @Test
    public void testDoLayoutWithCustomObject() {
        EchoLayout<Object> layout = new EchoLayout<>();
        Foo foo = new Foo("custom");
        String expected = foo.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(foo));
    }

    /**
     * Ensure that calling {@code doLayout} repeatedly does not mutate internal state.
     */
    @Test
    public void testDoLayoutMultipleCallsConsistency() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "repeat";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        for (int i = 0; i < 5; i++) {
            assertEquals("Iteration " + i + " failed", expected, layout.doLayout(input));
        }
    }

    /**
     * A simple POJO used in {@link #testDoLayoutWithCustomObject()}.
     */
    private static final class Foo {
        private final String value;

        Foo(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Foo[" + value + "]";
        }
    }
}
