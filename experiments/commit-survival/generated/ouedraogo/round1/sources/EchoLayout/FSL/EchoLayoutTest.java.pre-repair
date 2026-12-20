package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoLayoutTest {

    /**
     * Verify that a normal {@link String} event is echoed unchanged
     * except for the mandatory line separator appended by {@code doLayout}.
     */
    @Test
    public void doLayout_AppendsLineSeparator_ToStringValue() {
        EchoLayout<String> layout = new EchoLayout<>();

        String input = "hello world";
        String result = layout.doLayout(input);

        // The result must be the original string plus exactly one line separator.
        assertEquals(input + CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * Ensure that {@code null} events are handled gracefully.
     * In Java, string concatenation with a {@code null} reference yields the
     * literal "null". The layout should therefore return "null" followed by
     * the line separator.
     */
    @Test
    public void doLayout_NullEvent_ReturnsStringNullPlusSeparator() {
        EchoLayout<Object> layout = new EchoLayout<>();

        String result = layout.doLayout(null);

        assertEquals("null" + CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * Test that non‑String objects are converted via {@code toString()}
     * before the line separator is added.
     */
    @Test
    public void doLayout_NonStringEvent_UsesToString() {
        EchoLayout<Integer> layout = new EchoLayout<>();

        Integer input = 42;
        String result = layout.doLayout(input);

        assertEquals("42" + CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * Custom class with an overridden {@code toString()} to verify that
     * the layout does not make any assumptions about the concrete type.
     */
    @Test
    public void doLayout_CustomObject_UsesCustomToString() {
        EchoLayout<Object> layout = new EchoLayout<>();

        class Person {
            final String name;
            Person(String name) { this.name = name; }
            @Override
            public String toString() {
                return "Person:" + name;
            }
        }

        Person p = new Person("Alice");
        String result = layout.doLayout(p);

        assertEquals("Person:Alice" + CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * If the incoming string already ends with a line separator,
     * {@code doLayout} must still append another one (i.e., it does not
     * attempt to de‑duplicate separators).
     */
    @Test
    public void doLayout_StringAlreadyEndsWithSeparator_AppendsAnother() {
        EchoLayout<String> layout = new EchoLayout<>();

        String input = "line1" + CoreConstants.LINE_SEPARATOR;
        String result = layout.doLayout(input);

        assertEquals(input + CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * An empty string should become just the line separator.
     */
    @Test
    public void doLayout_EmptyString_ReturnsOnlySeparator() {
        EchoLayout<String> layout = new EchoLayout<>();

        String result = layout.doLayout("");

        assertEquals(CoreConstants.LINE_SEPARATOR, result);
    }

    /**
     * Verify that the layout works correctly with a multi‑character
     * line separator (e.g., Windows CRLF). The constant is platform‑dependent,
     * but we can assert that the returned value ends with exactly that constant.
     */
    @Test
    public void doLayout_ResultEndsWithExactLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();

        String result = layout.doLayout("any");

        assertTrue("Result must end with the platform line separator",
                result.endsWith(CoreConstants.LINE_SEPARATOR));

        // Ensure there is only one occurrence of the separator at the end.
        String withoutSeparator = result.substring(0,
                result.length() - CoreConstants.LINE_SEPARATOR.length());
        assertFalse("The part before the final separator must not end with another separator",
                withoutSeparator.endsWith(CoreConstants.LINE_SEPARATOR));
    }
}
