package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoLayoutTest {

    /**
     * Typical use‑case: a non‑empty String is passed to {@code doLayout}.
     * The result must be the original string followed by the platform line separator.
     */
    @Test
    public void testDoLayoutWithNonEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, Logback!";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout should append LINE_SEPARATOR", expected, layout.doLayout(input));
    }

    /**
     * Edge case: an empty string should still be followed by the line separator.
     */
    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR;
        assertEquals("Empty input must result in only LINE_SEPARATOR", expected, layout.doLayout(input));
    }

    /**
     * Edge case: {@code null} is a legal argument because string concatenation
     * in Java converts {@code null} to the literal "null". The layout must therefore
     * return the string "null" plus the line separator.
     */
    @Test
    public void testDoLayoutWithNull() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertEquals("null input should be converted to \"null\" string", expected, layout.doLayout(null));
    }

    /**
     * Verify that objects with a custom {@code toString()} implementation are
     * rendered correctly.
     */
    @Test
    public void testDoLayoutWithCustomObject() {
        EchoLayout<Object> layout = new EchoLayout<>();
        Person person = new Person("Alice");
        String expected = person.toString() + CoreConstants.LINE_SEPARATOR;
        assertEquals("Custom object's toString() should be used", expected, layout.doLayout(person));
    }

    /**
     * The {@code LayoutBase} lifecycle (start/stop) must not influence the
     * behaviour of {@code doLayout}. This test starts and stops the layout and
     * then asserts that the output is unchanged.
     */
    @Test
    public void testDoLayoutUnaffectedByLifecycle() {
        EchoLayout<String> layout = new EchoLayout<>();
        layout.start();   // from LayoutBase / LifeCycle
        layout.stop();    // from LayoutBase / LifeCycle

        String input = "Lifecycle test";
        String expected = input + CoreConstants.LINE_SEPARATOR;
        assertEquals("doLayout must be independent of lifecycle state", expected, layout.doLayout(input));
    }

    /**
     * The default header/footer methods inherited from {@code LayoutBase}
     * return {@code null} until a user explicitly sets them. This sanity check
     * ensures the inherited contract is honoured.
     */
    @Test
    public void testDefaultHeadersAndFootersAreNull() {
        EchoLayout<String> layout = new EchoLayout<>();

        assertNull("File header should be null by default", layout.getFileHeader());
        assertNull("File footer should be null by default", layout.getFileFooter());
        assertNull("Presentation header should be null by default", layout.getPresentationHeader());
        assertNull("Presentation footer should be null by default", layout.getPresentationFooter());
        assertNull("Content type should be null by default", layout.getContentType());
    }

    /** Simple POJO used in {@link #testDoLayoutWithCustomObject()} */
    private static final class Person {
        private final String name;

        Person(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "Person:" + name;
        }
    }
}
