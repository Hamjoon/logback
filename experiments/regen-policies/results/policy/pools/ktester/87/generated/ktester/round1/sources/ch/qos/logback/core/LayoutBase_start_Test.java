package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_start_Test {

    private TestLayout layout;

    /**
     * Concrete implementation used only for exercising the {@code start()} method.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // not needed for the current tests
            return null;
        }

        // LayoutBase does not declare getHeader()/getFooter() as abstract methods,
        // so we simply provide implementations without the @Override annotation.
        public String getHeader() {
            // not needed for the current tests
            return null;
        }

        public String getFooter() {
            // not needed for the current tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the garbage collector in large suites.
        layout = null;
    }

    @Test
    @DisplayName("start() should set started flag to true")
    void start_setsStartedFlag() {
        // Given: a newly created LayoutBase (started == false)
        assertFalse(layout.isStarted(), "Layout should not be started before invoking start()");
        // When: start() is called
        layout.start();
        // Then: the started flag must be true
        assertTrue(layout.isStarted(), "Layout should be started after invoking start()");
    }

    @Test
    @DisplayName("start() is idempotent – multiple calls keep started flag true")
    void start_isIdempotent() {
        // Given: layout not started
        assertFalse(layout.isStarted());
        // When: start() is called twice
        layout.start();
        // second call should not reset the flag
        layout.start();
        // Then: started must still be true
        assertTrue(layout.isStarted(), "Layout should remain started after multiple start() calls");
    }

    @Test
    @DisplayName("start() does not modify header/footer fields")
    void start_doesNotAffectOtherFields() {
        // Given: distinct values are set for all optional fields
        String header = "fileHeaderValue";
        String footer = "fileFooterValue";
        String presHeader = "presentationHeaderValue";
        String presFooter = "presentationFooterValue";
        layout.fileHeader = header;
        layout.fileFooter = footer;
        layout.presentationHeader = presHeader;
        layout.presentationFooter = presFooter;
        // Verify pre‑condition: fields hold the assigned values
        assertEquals(header, layout.fileHeader);
        assertEquals(footer, layout.fileFooter);
        assertEquals(presHeader, layout.presentationHeader);
        assertEquals(presFooter, layout.presentationFooter);
        // When: start() is invoked
        layout.start();
        // Then: started flag is true
        assertTrue(layout.isStarted(), "Layout should be started after invoking start()");
        // And: none of the other fields have changed
        assertEquals(header, layout.fileHeader, "fileHeader must remain unchanged after start()");
        assertEquals(footer, layout.fileFooter, "fileFooter must remain unchanged after start()");
        assertEquals(presHeader, layout.presentationHeader, "presentationHeader must remain unchanged after start()");
        assertEquals(presFooter, layout.presentationFooter, "presentationFooter must remain unchanged after start()");
    }
}
