package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class LayoutBase_start_Test {

    private TestLayout layout;

    @Mock
    private Context // Dependency required by ContextAwareBase (optional for this test)
    mockContext;

    /**
     * A simple concrete subclass used only for testing the base behaviour.
     */
    private static class TestLayout extends LayoutBase<Object> {

        /**
         * Minimal implementation required by {@link LayoutBase}.
         * For the purpose of these tests the actual formatted output is irrelevant,
         * so we simply return an empty string.
         */
        @Override
        public String doLayout(Object event) {
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
        // The base class can hold a Context; we set a mock to ensure no NPE if accessed.
        layout.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps GC in larger test suites.
        layout = null;
    }

    @Test
    @DisplayName("start() should set the started flag to true")
    void startSetsStartedFlag() {
        // Given: a freshly created layout (started == false by default)
        assertFalse(layout.isStarted(), "Pre‑condition: layout must not be started");
        // When: start() is invoked
        layout.start();
        // Then: the layout reports it is started
        assertTrue(layout.isStarted(), "start() should set started to true");
    }

    @Test
    @DisplayName("Calling start() multiple times leaves started flag true")
    void startIdempotent() {
        // Given: layout not started
        assertFalse(layout.isStarted());
        // When: start() is called twice
        layout.start();
        // second call should not revert the flag
        layout.start();
        // Then: started flag remains true
        assertTrue(layout.isStarted(), "started flag must stay true after repeated start() calls");
    }

    @Test
    @DisplayName("Other getters remain unaffected by start()")
    void startDoesNotAlterOtherProperties() {
        // Given: set some header/footer values before start()
        String header = "HEADER";
        String footer = "FOOTER";
        layout.setFileHeader(header);
        layout.setFileFooter(footer);
        // When: start() is invoked
        layout.start();
        // Then: the previously set values are unchanged
        assertEquals(header, layout.getFileHeader(), "fileHeader should remain unchanged");
        assertEquals(footer, layout.getFileFooter(), "fileFooter should remain unchanged");
    }

    @Test
    @DisplayName("Pre‑condition: layout is not started before start()")
    void preconditionNotStarted() {
        assertFalse(layout.isStarted(), "Before invoking start(), the layout must report isStarted() == false");
    }

    @Test
    @DisplayName("Calling start() multiple times leaves started flag true")
    void startIdempotentMultipleCalls() {
        layout.start();
        // second invocation
        layout.start();
        assertTrue(layout.isStarted(), "Repeated calls to start() must keep the started flag true");
    }

    @Test
    @DisplayName("start() does not modify file header/footer")
    void startDoesNotAlterFileHeaderFooter() {
        String fileHeader = "FILE_HDR";
        String fileFooter = "FILE_FTR";
        layout.setFileHeader(fileHeader);
        layout.setFileFooter(fileFooter);
        layout.start();
        assertEquals(fileHeader, layout.getFileHeader(), "fileHeader should remain unchanged after start()");
        assertEquals(fileFooter, layout.getFileFooter(), "fileFooter should remain unchanged after start()");
    }

    @Test
    @DisplayName("start() does not modify presentation header/footer")
    void startDoesNotAlterPresentationHeaderFooter() {
        String presHeader = "PRES_HDR";
        String presFooter = "PRES_FTR";
        layout.setPresentationHeader(presHeader);
        layout.setPresentationFooter(presFooter);
        layout.start();
        assertEquals(presHeader, layout.getPresentationHeader(), "presentationHeader should remain unchanged after start()");
        assertEquals(presFooter, layout.getPresentationFooter(), "presentationFooter should remain unchanged after start()");
    }

    @Test
    @DisplayName("All header/footer fields retain their non‑null values after start()")
    void startPreservesAllHeadersAndFooters() {
        // Set every header/footer to a distinct non‑null value.
        layout.setFileHeader("FILE_HDR");
        layout.setFileFooter("FILE_FTR");
        layout.setPresentationHeader("PRES_HDR");
        layout.setPresentationFooter("PRES_FTR");
        layout.start();
        assertAll("verify all properties are unchanged", () -> assertTrue(layout.isStarted(), "layout must be started"), () -> assertEquals("FILE_HDR", layout.getFileHeader()), () -> assertEquals("FILE_FTR", layout.getFileFooter()), () -> assertEquals("PRES_HDR", layout.getPresentationHeader()), () -> assertEquals("PRES_FTR", layout.getPresentationFooter()));
    }

    @Test
    @DisplayName("stop() resets started flag; a subsequent start() re‑starts the layout")
    void startAfterStopResetsStartedFlag() {
        // First start → started == true
        layout.start();
        assertTrue(layout.isStarted(), "layout should be started after first start()");
        // Stop should clear the flag (LayoutBase.stop() is expected to set started = false)
        layout.stop();
        assertFalse(layout.isStarted(), "layout should not be started after stop()");
        // Second start → started == true again
        layout.start();
        assertTrue(layout.isStarted(), "layout must be started after second start()");
    }

    @Test
    @DisplayName("start() does not affect the Context reference")
    void startDoesNotChangeContext() {
        // Preserve the reference before calling start()
        Context before = layout.getContext();
        layout.start();
        assertSame(before, layout.getContext(), "Context reference must remain unchanged after start()");
        assertTrue(layout.isStarted(), "layout must be started");
    }

    @Test
    @DisplayName("Idempotent start on an already started layout")
    void startIdempotentWhenAlreadyStarted() {
        // Explicitly start the layout first.
        layout.start();
        assertTrue(layout.isStarted(), "pre‑condition: layout must be started");
        // Invoke start() several more times.
        layout.start();
        layout.start();
        layout.start();
        // Verify flag is still true and no side effects on other fields (all are null by default).
        assertTrue(layout.isStarted(), "started flag must stay true after repeated start() calls");
        assertNull(layout.getFileHeader(), "fileHeader should stay null");
        assertNull(layout.getFileFooter(), "fileFooter should stay null");
        assertNull(layout.getPresentationHeader(), "presentationHeader should stay null");
        assertNull(layout.getPresentationFooter(), "presentationFooter should stay null");
    }
}
