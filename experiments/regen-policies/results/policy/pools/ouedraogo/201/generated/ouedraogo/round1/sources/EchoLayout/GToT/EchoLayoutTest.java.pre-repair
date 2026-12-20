package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoLayoutTest {

    /**
     * Verify that a normal non‑null String is echoed correctly and the
     * platform line separator defined in {@link CoreConstants#LINE_SEPARATOR}
     * is appended.
     */
    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "hello world";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }

    /**
     * Verify that a {@code null} event does not cause a {@code NullPointerException}
     * but is converted to the literal string {@code "null"} followed by the line
     * separator.
     */
    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(null));
    }

    /**
     * Verify that objects with a custom {@code toString()} implementation are
     * correctly converted to their string representation and the line separator
     * is appended.
     */
    @Test
    public void testDoLayoutWithCustomObject() {
        class Person {
            private final String name;
            Person(String name) { this.name = name; }
            @Override
            public String toString() {
                return "Person:" + name;
            }
        }

        EchoLayout<Person> layout = new EchoLayout<>();
        Person p = new Person("Alice");
        String expected = p.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(p));
    }

    /**
     * Ensure that the returned string always ends with the exact value of
     * {@link CoreConstants#LINE_SEPARATOR}. This guards against accidental
     * changes to the implementation (e.g., using {@code System.lineSeparator()}
     * directly).
     */
    @Test
    public void testResultEndsWithLineSeparator() {
        EchoLayout<Integer> layout = new EchoLayout<>();
        String result = layout.doLayout(123);
        assertTrue("Result should end with the configured LINE_SEPARATOR",
                result.endsWith(CoreConstants.LINE_SEPARATOR));
    }

    /**
     * The {@code doLayout} method does not depend on the lifecycle state of the
     * layout, but it should still behave correctly after the layout has been
     * started. This test guarantees that calling {@code start()} does not
     * interfere with normal operation.
     */
    @Test
    public void testDoLayoutAfterStart() {
        EchoLayout<String> layout = new EchoLayout<>();
        layout.start(); // Lifecycle start – no effect on doLayout
        String input = "started";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected, layout.doLayout(input));
    }
}
