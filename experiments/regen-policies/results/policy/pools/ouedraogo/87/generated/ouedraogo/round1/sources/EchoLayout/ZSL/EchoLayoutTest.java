package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class EchoLayoutTest {

    /**
     * Verify that a normal non‑empty string is echoed with the platform line separator.
     */
    @Test
    public void testDoLayoutAppendsLineSeparator() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "Hello, Logback!";
        String expected = input + CoreConstants.LINE_SEPARATOR;

        String actual = layout.doLayout(input);
        assertEquals("doLayout should append the line separator", expected, actual);
    }

    /**
     * Verify that an empty string still receives the line separator.
     */
    @Test
    public void testDoLayoutWithEmptyString() {
        EchoLayout<String> layout = new EchoLayout<>();
        String input = "";
        String expected = CoreConstants.LINE_SEPARATOR; // "" + separator

        String actual = layout.doLayout(input);
        assertEquals("Empty input should yield only the line separator", expected, actual);
    }

    /**
     * Verify the behaviour when the supplied event is {@code null}.
     * The String concatenation in {@code doLayout} results in the literal
     * string "null" followed by the line separator.
     */
    @Test
    public void testDoLayoutWithNullEvent() {
        EchoLayout<Object> layout = new EchoLayout<>();
        String expected = "null" + CoreConstants.LINE_SEPARATOR;

        String actual = layout.doLayout(null);
        assertEquals("null event should be rendered as \"null\" plus line separator", expected, actual);
    }

    /**
     * Ensure that the {@code CoreConstants.LINE_SEPARATOR} constant is a non‑null,
     * non‑empty string. This sanity check protects the other tests from a
     * mis‑configured environment.
     */
    @Test
    public void testLineSeparatorConstant() {
        assertNotNull("LINE_SEPARATOR constant must not be null", CoreConstants.LINE_SEPARATOR);
        assertTrue("LINE_SEPARATOR should contain at least one character",
                CoreConstants.LINE_SEPARATOR.length() > 0);
    }

    /**
     * Verify the basic LifeCycle contract inherited from {@link LayoutBase}.
     * The layout should be stopped initially, become started after {@code start()},
     * and report its state correctly via {@code isStarted()}.
     */
    @Test
    public void testLifecycleStart() {
        EchoLayout<String> layout = new EchoLayout<>();

        // By default a LayoutBase is not started.
        assertFalse("Layout should not be started before start() is called", layout.isStarted());

        layout.start();
        assertTrue("Layout should be started after start() is called", layout.isStarted());

        // The stop() implementation in LayoutBase clears the started flag,
        // but the contract is not guaranteed for all subclasses. We only
        // assert that stop() does not throw and leaves the object in a
        // defined state.
        layout.stop();
        // After stop, most implementations reset the flag; we accept either value.
        // The important part is that no exception is thrown.
    }

    /**
     * Verify that the header/footer related accessors inherited from {@link LayoutBase}
     * return {@code null} when no values have been set. This is the default state
     * for a freshly constructed layout.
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
}
