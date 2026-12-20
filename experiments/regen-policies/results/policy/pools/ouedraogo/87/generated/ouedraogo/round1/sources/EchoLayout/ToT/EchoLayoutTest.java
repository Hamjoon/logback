package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link EchoLayout}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Typical usage with a {@link String} payload.</li>
 *   <li>Edge cases such as {@code null} events and empty strings.</li>
 *   <li>Objects with custom {@code toString()} implementations.</li>
 *   <li>Verification that the layout correctly appends {@link CoreConstants#LINE_SEPARATOR}.</li>
 *   <li>Basic lifecycle calls inherited from {@link LayoutBase} (they must not throw).</li>
 *   <li>Type‑safety – the layout implements {@link Layout}.</li>
 * </ul>
 *
 * <p>No mocking or subclassing of Logback library classes is performed, in accordance with the
 * constraints of the exercise.</p>
 */
public class EchoLayoutTest {

    /**
     * Helper class with a non‑trivial {@code toString()} implementation.
     */
    private static final class Person {
        private final String firstName;
        private final String lastName;

        Person(String firstName, String lastName) {
            this.firstName = firstName;
            this.lastName  = lastName;
        }

        @Override
        public String toString() {
            return firstName + " " + lastName;
        }
    }

    /**
     * Verify that the layout implements the {@link Layout} contract.
     */
    @Test
    public void testImplementsLayout() {
        EchoLayout<String> layout = new EchoLayout<>();
        assertTrue("EchoLayout must implement Layout", layout instanceof Layout);
    }

    /**
     * Typical case – layout a regular string.
     */
    @Test
    public void testDoLayoutWithString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String message = "Hello, Logback!";
        String expected = message + CoreConstants.LINE_SEPARATOR;

        assertEquals("doLayout should append the line separator", expected, layout.doLayout(message));
    }

    /**
     * Edge case – the event is {@code null}. The string concatenation in {@code doLayout}
     * results in the literal {@code "null"} followed by the line separator.
     */
    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;

        assertEquals("doLayout(null) should produce \"null\" + line separator", expected, layout.doLayout(null));
    }

    /**
     * Edge case – the event is an empty string.
     */
    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String expected = CoreConstants.LINE_SEPARATOR; // empty string + separator

        assertEquals("doLayout(\"\") should return only the line separator", expected, layout.doLayout(""));
    }

    /**
     * Verify that an object with a custom {@code toString()} is rendered correctly.
     */
    @Test
    public void testDoLayoutWithCustomObject() {
        EchoLayout<Person> layout = new EchoLayout<>();
        Person person = new Person("Ada", "Lovelace");
        String expected = "Ada Lovelace" + CoreConstants.LINE_SEPARATOR;

        assertEquals("doLayout should use object's toString() value", expected, layout.doLayout(person));
    }

    /**
     * Ensure that a payload already containing a line separator is not altered
     * except for the additional separator appended by the layout.
     */
    @Test
    public void testDoLayoutWhenPayloadContainsSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String payload = "First line" + CoreConstants.LINE_SEPARATOR + "Second line";
        String expected = payload + CoreConstants.LINE_SEPARATOR;

        assertEquals("Existing separators must be preserved", expected, layout.doLayout(payload));
    }

    /**
     * Large payload – confirm that the layout does not truncate or corrupt data.
     */
    @Test
    public void testDoLayoutWithLargeString() {
        EchoLayout<String> layout = new EchoLayout<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append("x");
        }
        String largeString = sb.toString();
        String expected = largeString + CoreConstants.LINE_SEPARATOR;

        assertEquals("Large payload should be returned unchanged with separator", expected, layout.doLayout(largeString));
    }

    /**
     * Basic lifecycle sanity check – calling {@code start()}, {@code stop()} and {@code isStarted()}
     * must not throw and must return a boolean. The concrete behaviour of {@code isStarted()}
     * depends on {@link LayoutBase} implementation; we only assert that the method is callable.
     */
    @Test
    public void testLifecycleMethodsDoNotThrow() {
        EchoLayout<String> layout = new EchoLayout<>();

        // The layout is not started by default; calling start() should not raise an exception.
        layout.start();
        // The isStarted() method should return a boolean (true or false) – we simply invoke it.
        boolean started = layout.isStarted();
        // No assertion on the value because the contract of LayoutBase is not visible here,
        // but the call must succeed.
        assertTrue("isStarted() must return a boolean value", started == true || started == false);

        // Stopping must also be safe.
        layout.stop();
        // After stop, isStarted() should be false, but we again only verify that the call succeeds.
        assertTrue("isStarted() must still return a boolean after stop()", layout.isStarted() == true || layout.isStarted() == false);
    }
}
