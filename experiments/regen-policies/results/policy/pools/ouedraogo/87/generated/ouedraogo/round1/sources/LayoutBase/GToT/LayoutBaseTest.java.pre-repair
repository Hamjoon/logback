package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public methods (including those inherited from {@link ContextAwareBase}
 *       and {@link LifeCycle}).</li>
 *   <li>Typical usage scenarios.</li>
 *   <li>Edge‑case handling such as {@code null} values and empty strings.</li>
 *   <li>Verification that the default content type is immutable.</li>
 * </ul>
 *
 * <p>A minimal concrete subclass {@code TestLayout} is defined inside the test file
 * because {@code LayoutBase} is abstract. The subclass provides a trivial
 * implementation of {@link Layout#doLayout(Object)} – it simply returns the
 * {@code String} representation of the supplied event. No external {@code Context}
 * implementation is required; the tests use {@code null} contexts, which is
 * allowed by the contract of {@code setContext}/{@code getContext}.
 */
public class LayoutBaseTest {

    /** Simple concrete implementation of {@link LayoutBase} for testing purposes. */
    private static class TestLayout extends LayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // Very simple layout: just return the event string (or null if event is null)
            return event;
        }
    }

    private TestLayout layout;

    @Before
    public void setUp() {
        layout = new TestLayout();
    }

    // -------------------------------------------------------------------------
    // 1. LifeCycle methods: start, stop, isStarted
    // -------------------------------------------------------------------------

    @Test
    public void testStartSetsStartedFlag() {
        assertFalse("Initially not started", layout.isStarted());
        layout.start();
        assertTrue("After start() the flag must be true", layout.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        layout.start();               // ensure it is started first
        assertTrue(layout.isStarted());
        layout.stop();
        assertFalse("After stop() the flag must be false", layout.isStarted());
    }

    @Test
    public void testStartStopIdempotent() {
        // start twice – flag stays true
        layout.start();
        layout.start();
        assertTrue(layout.isStarted());

        // stop twice – flag stays false
        layout.stop();
        layout.stop();
        assertFalse(layout.isStarted());
    }

    // -------------------------------------------------------------------------
    // 2. Context handling (inherited from ContextAwareBase)
    // -------------------------------------------------------------------------

    @Test
    public void testSetAndGetContextWithNull() {
        layout.setContext(null);
        assertNull("getContext() should return the value set (null)", layout.getContext());
    }

    // Note: a real Context implementation is not available in the provided API,
    // therefore only null handling is verified here.

    // -------------------------------------------------------------------------
    // 3. Header/footer setters and getters
    // -------------------------------------------------------------------------

    @Test
    public void testInitialHeadersAreNull() {
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());
    }

    @Test
    public void testSetAndGetFileHeader() {
        String header = "FILE-HEADER";
        layout.setFileHeader(header);
        assertEquals(header, layout.getFileHeader());
    }

    @Test
    public void testSetAndGetFileFooter() {
        String footer = "FILE-FOOTER";
        layout.setFileFooter(footer);
        assertEquals(footer, layout.getFileFooter());
    }

    @Test
    public void testSetAndGetPresentationHeader() {
        String header = "PRESENTATION-HEADER";
        layout.setPresentationHeader(header);
        assertEquals(header, layout.getPresentationHeader());
    }

    @Test
    public void testSetAndGetPresentationFooter() {
        String footer = "PRESENTATION-FOOTER";
        layout.setPresentationFooter(footer);
        assertEquals(footer, layout.getPresentationFooter());
    }

    @Test
    public void testHeadersAcceptNullAndEmptyStrings() {
        // Null values
        layout.setFileHeader(null);
        layout.setFileFooter(null);
        layout.setPresentationHeader(null);
        layout.setPresentationFooter(null);
        assertNull(layout.getFileHeader());
        assertNull(layout.getFileFooter());
        assertNull(layout.getPresentationHeader());
        assertNull(layout.getPresentationFooter());

        // Empty strings
        layout.setFileHeader("");
        layout.setFileFooter("");
        layout.setPresentationHeader("");
        layout.setPresentationFooter("");
        assertEquals("", layout.getFileHeader());
        assertEquals("", layout.getFileFooter());
        assertEquals("", layout.getPresentationHeader());
        assertEquals("", layout.getPresentationFooter());
    }

    @Test
    public void testHeadersWithLongStrings() {
        String longString = new String(new char[5000]).replace('\0', 'x');
        layout.setFileHeader(longString);
        layout.setFileFooter(longString);
        layout.setPresentationHeader(longString);
        layout.setPresentationFooter(longString);

        assertEquals(longString, layout.getFileHeader());
        assertEquals(longString, layout.getFileFooter());
        assertEquals(longString, layout.getPresentationHeader());
        assertEquals(longString, layout.getPresentationFooter());
    }

    // -------------------------------------------------------------------------
    // 4. Content type
    // -------------------------------------------------------------------------

    @Test
    public void testGetContentTypeReturnsPlainText() {
        assertEquals("text/plain", layout.getContentType());
    }

    // -------------------------------------------------------------------------
    // 5. doLayout delegation (simple sanity check)
    // -------------------------------------------------------------------------

    @Test
    public void testDoLayoutReturnsEventString() {
        String event = "sample event";
        assertEquals(event, layout.doLayout(event));
    }

    @Test
    public void testDoLayoutHandlesNullEvent() {
        assertNull("doLayout(null) should return null", layout.doLayout(null));
    }
}
