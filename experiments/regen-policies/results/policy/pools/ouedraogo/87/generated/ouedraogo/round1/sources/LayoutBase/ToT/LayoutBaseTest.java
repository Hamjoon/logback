package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start / stop / isStarted)</li>
 *   <li>Context handling (set/get – limited to {@code null} because a concrete {@link Context}
 *       implementation is not part of the allowed API)</li>
 *   <li>All header/footer setters and getters, including typical values, empty strings,
 *       {@code null} and a very long string.</li>
 *   <li>Constant content type</li>
 *   <li>Concrete {@code doLayout} behaviour via a minimal concrete subclass.</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used and no additional library classes are
 * instantiated beyond those listed in the problem statement.
 */
public class LayoutBaseTest {

    /**
     * Minimal concrete implementation of {@link LayoutBase} required to instantiate the
     * abstract class. The {@code doLayout} method simply returns the supplied event
     * string concatenated with a constant suffix – this makes the behaviour easy to
     * assert while keeping the implementation trivial.
     */
    private static class MinimalLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            return event == null ? "null-event" : event + "-layout";
        }
    }

    /** Helper to create a fresh layout instance for each test. */
    private LayoutBase<String> newLayout() {
        return new MinimalLayout();
    }

    /* -------------------------------------------------------------
     * Life‑cycle tests
     * ------------------------------------------------------------- */

    @Test
    public void testStartStopIsStarted() {
        LayoutBase<String> layout = newLayout();

        // Initially not started
        assertFalse("Layout should be stopped initially", layout.isStarted());

        // After start() it must be started
        layout.start();
        assertTrue("Layout should be started after start()", layout.isStarted());

        // Calling start() again must leave it started (idempotent)
        layout.start();
        assertTrue("Layout should stay started after a second start()", layout.isStarted());

        // After stop() it must be stopped
        layout.stop();
        assertFalse("Layout should be stopped after stop()", layout.isStarted());

        // Multiple stops are also idempotent
        layout.stop();
        assertFalse("Layout should stay stopped after a second stop()", layout.isStarted());
    }

    /* -------------------------------------------------------------
     * Context handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testSetGetContextWithNull() {
        LayoutBase<String> layout = newLayout();

        // The API allows a null context; we verify the getter reflects the setter.
        layout.setContext(null);
        assertNull("Context should be null after setting null", layout.getContext());

        // Re‑setting with null again must still return null
        layout.setContext(null);
        assertNull("Context should remain null after resetting with null", layout.getContext());
    }

    /* -------------------------------------------------------------
     * Header / footer accessor tests
     * ------------------------------------------------------------- */

    @Test
    public void testFileHeaderSetGet() {
        LayoutBase<String> layout = newLayout();

        // Null value
        layout.setFileHeader(null);
        assertNull("File header should be null after setting null", layout.getFileHeader());

        // Empty string
        layout.setFileHeader("");
        assertEquals("File header should be empty string", "", layout.getFileHeader());

        // Typical value
        String header = "=== FILE HEADER ===";
        layout.setFileHeader(header);
        assertEquals("File header should match the set value", header, layout.getFileHeader());

        // Very long string
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String longHeader = sb.toString();
        layout.setFileHeader(longHeader);
        assertEquals("File header should handle long strings", longHeader, layout.getFileHeader());
    }

    @Test
    public void testFileFooterSetGet() {
        LayoutBase<String> layout = newLayout();

        layout.setFileFooter(null);
        assertNull(layout.getFileFooter());

        layout.setFileFooter("");
        assertEquals("", layout.getFileFooter());

        String footer = "--- FILE FOOTER ---";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());
    }

    @Test
    public void testPresentationHeaderSetGet() {
        LayoutBase<String> layout = newLayout();

        layout.setPresentationHeader(null);
        assertNull(layout.getPresentationHeader());

        layout.setPresentationHeader("");
        assertEquals("", layout.getPresentationHeader());

        String presHeader = ">>> PRESENTATION HEADER <<<";
        layout.setPresentationHeader(presHeader);
        assertEquals(presHeader, layout.getPresentationHeader());
    }

    @Test
    public void testPresentationFooterSetGet() {
        LayoutBase<String> layout = newLayout();

        layout.setPresentationFooter(null);
        assertNull(layout.getPresentationFooter());

        layout.setPresentationFooter("");
        assertEquals("", layout.getPresentationFooter());

        String presFooter = "<<< PRESENTATION FOOTER >>>";
        layout.setPresentationFooter(presFooter);
        assertEquals(presFooter, layout.getPresentationFooter());
    }

    /* -------------------------------------------------------------
     * Content type test
     * ------------------------------------------------------------- */

    @Test
    public void testGetContentType() {
        LayoutBase<String> layout = newLayout();
        assertEquals("Content type must be 'text/plain'", "text/plain", layout.getContentType());
    }

    /* -------------------------------------------------------------
     * doLayout test – concrete behaviour of the minimal subclass
     * ------------------------------------------------------------- */

    @Test
    public void testDoLayoutTypical() {
        MinimalLayout layout = new MinimalLayout();

        String event = "sample-event";
        String expected = "sample-event-layout";
        assertEquals("doLayout should concatenate suffix", expected, layout.doLayout(event));
    }

    @Test
    public void testDoLayoutWithNullEvent() {
        MinimalLayout layout = new MinimalLayout();

        // According to our minimal implementation, null is converted to the literal "null-event"
        assertEquals("null-event", layout.doLayout(null));
    }

    @Test
    public void testDoLayoutEmptyString() {
        MinimalLayout layout = new MinimalLayout();

        assertEquals("-layout", layout.doLayout(""));
    }
}
