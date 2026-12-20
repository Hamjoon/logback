package ch.qos.logback.core.layout;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class EchoLayoutTest {

    private EchoLayout<Object> layout;

    @Before
    public void setUp() {
        layout = new EchoLayout<>();
    }

    /**
     * Verify that a normal String is echoed with the platform line separator.
     */
    @Test
    public void doLayout_withString_returnsStringPlusLineSeparator() {
        String input = "hello world";
        String result = layout.doLayout(input);
        assertThat(result, is(equalTo(input + CoreConstants.LINE_SEPARATOR)));
    }

    /**
     * Verify that a non‑String object is converted using its {@code toString()}
     * implementation and the line separator is appended.
     */
    @Test
    public void doLayout_withInteger_returnsToStringPlusLineSeparator() {
        Integer input = 42;
        String result = layout.doLayout(input);
        assertThat(result, is(equalTo(input.toString() + CoreConstants.LINE_SEPARATOR)));
    }

    /**
     * Verify that a custom object whose {@code toString()} returns a specific
     * value is handled correctly.
     */
    @Test
    public void doLayout_withCustomObject_usesCustomToString() {
        class Custom {
            @Override
            public String toString() {
                return "custom-value";
            }
        }
        Custom input = new Custom();
        String result = layout.doLayout(input);
        assertThat(result, is(equalTo("custom-value" + CoreConstants.LINE_SEPARATOR)));
    }

    /**
     * Verify that {@code null} is treated as the literal string {@code "null"}
     * (the result of string concatenation with a null reference) and the line
     * separator is still appended.
     */
    @Test
    public void doLayout_withNull_returnsLiteralNullPlusLineSeparator() {
        Object input = null;
        String result = layout.doLayout(input);
        assertThat(result, is(equalTo("null" + CoreConstants.LINE_SEPARATOR)));
    }

    /**
     * The layout implements {@link ch.qos.logback.core.spi.LifeCycle}. By
     * default it is not started. After {@code start()} it should report
     * {@code isStarted()} as {@code true}. After {@code stop()} it should be
     * {@code false} again.
     */
    @Test
    public void lifecycle_startStop_isStartedBehavesAsExpected() {
        assertFalse("Initially not started", layout.isStarted());

        layout.start();
        assertTrue("After start it should be started", layout.isStarted());

        layout.stop();
        assertFalse("After stop it should not be started", layout.isStarted());

        // Re‑starting after a stop should work as well
        layout.start();
        assertTrue("Re‑started layout should be started", layout.isStarted());
    }

    /**
     * Verify that the default header/footer related getters inherited from
     * {@link LayoutBase} return {@code null} when no explicit value has been
     * set. This is the contract of the base class.
     */
    @Test
    public void defaultHeadersAndFooters_areNull() {
        assertNull("File header default", layout.getFileHeader());
        assertNull("File footer default", layout.getFileFooter());
        assertNull("Presentation header default", layout.getPresentationHeader());
        assertNull("Presentation footer default", layout.getPresentationFooter());
        assertNull("Content type default", layout.getContentType());
    }

    /**
     * Setting and then retrieving a file header demonstrates that the
     * inherited setter works correctly. Although not part of EchoLayout's own
     * code, it is useful to confirm that the layout instance behaves as a
     * proper {@link ch.qos.logback.core.Layout}.
     */
    @Test
    public void setAndGetFileHeader_works() {
        String header = "=== LOG START ===";
        layout.setFileHeader(header);
        assertThat(layout.getFileHeader(), is(equalTo(header)));
    }

    /**
     * Setting and then retrieving a presentation footer demonstrates that
     * the inherited setter/getter pair works.
     */
    @Test
    public void setAndGetPresentationFooter_works() {
        String footer = "=== LOG END ===";
        layout.setPresentationFooter(footer);
        assertThat(layout.getPresentationFooter(), is(equalTo(footer)));
    }
}
