package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_stop_Test {

    private TestLayout layout;

    /**
     * Simple concrete subclass used only for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // not needed for these tests
            return null;
        }

        @Override
        public String getContentType() {
            return "text/plain";
        }

        @Override
        public void start() {
            // Mimic a realistic start implementation: set the flag to true
            this.started = true;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure each test runs with a fresh instance.
        layout = null;
    }

    @Test
    void stopShouldSetStartedToFalseWhenPreviouslyStarted() {
        // given: layout has been started
        layout.start();
        assertTrue(layout.isStarted(), "Pre‑condition: layout must be started");
        // when: stop is invoked
        layout.stop();
        // then: the started flag must be false
        assertFalse(layout.isStarted(), "stop() should set started to false");
    }

    @Test
    void stopShouldLeaveStartedFalseWhenAlreadyFalse() {
        // given: layout has never been started (started defaults to false)
        assertFalse(layout.isStarted(), "Pre‑condition: layout must not be started");
        // when: stop is invoked
        layout.stop();
        // then: the flag remains false
        assertFalse(layout.isStarted(), "stop() should keep started false when it was already false");
    }

    @Test
    void stopShouldNotModifyHeaderAndFooterFields() {
        // given: distinct non‑null values for all string fields
        String header = "FILE_HEADER";
        String footer = "FILE_FOOTER";
        String presHeader = "PRES_HEADER";
        String presFooter = "PRES_FOOTER";
        // The fields have package‑private visibility, so we can set them directly.
        layout.fileHeader = header;
        layout.fileFooter = footer;
        layout.presentationHeader = presHeader;
        layout.presentationFooter = presFooter;
        // also start the layout to ensure stop() is exercised in a realistic state
        layout.start();
        assertTrue(layout.isStarted(), "Pre‑condition: layout must be started");
        // when: stop is invoked
        layout.stop();
        // then: none of the string fields have changed
        assertEquals(header, layout.fileHeader, "fileHeader must remain unchanged after stop()");
        assertEquals(footer, layout.fileFooter, "fileFooter must remain unchanged after stop()");
        assertEquals(presHeader, layout.presentationHeader, "presentationHeader must remain unchanged after stop()");
        assertEquals(presFooter, layout.presentationFooter, "presentationFooter must remain unchanged after stop()");
        // and the started flag is false (already verified in other tests, but we assert here as well)
        assertFalse(layout.isStarted(), "started flag must be false after stop()");
    }
}
