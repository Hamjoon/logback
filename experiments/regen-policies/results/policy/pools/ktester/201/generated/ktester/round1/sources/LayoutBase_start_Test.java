package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutBase_start_Test {

    private TestLayout layout;

    /**
     * A simple concrete subclass of {@link LayoutBase} used only for testing.
     */
    private static class TestLayout extends LayoutBase<String> {

        // No additional behaviour needed for the start() test.
        @Override
        public String doLayout(String event) {
            return null;
        }

        @Override
        public void start() {
            super.start();
        }
    }

    /**
     * Another concrete subclass that does *not* override {@code start()}.
     */
    private static class PlainLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            return null;
        }
        // No start() override – we rely on LayoutBase.start()
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        layout = new TestLayout();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the layout if it was started – good practice,
        // although the current start() implementation does not allocate resources.
        if (layout.isStarted()) {
            layout.stop();
        }
    }

    @Test
    @DisplayName("start() should set started flag to true")
    void startSetsStartedFlag() {
        // Given: a freshly created layout (started == false)
        assertFalse(layout.isStarted(), "Precondition: layout must not be started");
        // When: start() is invoked
        layout.start();
        // Then: the started flag must be true
        assertTrue(layout.isStarted(), "Layout should be marked as started after start()");
    }

    @Test
    @DisplayName("start() called multiple times keeps started flag true")
    void startIdempotent() {
        // Given: layout not started
        assertFalse(layout.isStarted());
        // When: start() is called twice
        layout.start();
        // second call should not unset the flag
        layout.start();
        // Then: started flag remains true
        assertTrue(layout.isStarted(), "Layout should stay started after repeated start() calls");
    }

    @Test
    @DisplayName("Other fields retain values after start()")
    void fieldsUnchangedAfterStart() {
        // Arrange – set each property to a distinct non‑null value
        layout.setFileHeader("FILE_HDR");
        layout.setFileFooter("FILE_FTR");
        layout.setPresentationHeader("PRES_HDR");
        layout.setPresentationFooter("PRES_FTR");
        // Act
        layout.start();
        // Assert – getters must return exactly what was set before start()
        assertEquals("FILE_HDR", layout.getFileHeader());
        assertEquals("FILE_FTR", layout.getFileFooter());
        assertEquals("PRES_HDR", layout.getPresentationHeader());
        assertEquals("PRES_FTR", layout.getPresentationFooter());
    }

    @Test
    @DisplayName("start() with non‑null fileHeader retains the header")
    void startWithFileHeaderSet() {
        layout.setFileHeader("customHeader");
        layout.start();
        assertTrue(layout.isStarted(), "Layout must be started");
        assertEquals("customHeader", layout.getFileHeader(), "fileHeader must remain unchanged");
    }

    @Test
    @DisplayName("start() with null fileFooter does not throw")
    void startWithNullFileFooter() {
        // explicit null
        layout.setFileFooter(null);
        layout.start();
        assertTrue(layout.isStarted(), "Layout must be started even if fileFooter is null");
        assertNull(layout.getFileFooter(), "fileFooter should stay null");
    }

    @Test
    @DisplayName("start() with empty presentationHeader retains empty string")
    void startWithEmptyPresentationHeader() {
        layout.setPresentationHeader("");
        layout.start();
        assertTrue(layout.isStarted());
        assertEquals("", layout.getPresentationHeader(), "Empty string must be preserved");
    }

    @Test
    @DisplayName("All header/footer properties retain values after multiple start() calls")
    void multipleStartsPreserveAllProperties() {
        layout.setFileHeader("FH");
        layout.setFileFooter("FF");
        layout.setPresentationHeader("PH");
        layout.setPresentationFooter("PF");
        layout.start();
        // second call
        layout.start();
        assertAll("verify all properties unchanged after two starts", () -> assertEquals("FH", layout.getFileHeader()), () -> assertEquals("FF", layout.getFileFooter()), () -> assertEquals("PH", layout.getPresentationHeader()), () -> assertEquals("PF", layout.getPresentationFooter()));
    }

    @Test
    @DisplayName("getContext() returns the same instance before and after start()")
    void contextReferenceUnchanged() {
        // Mock a Context (the actual type is ch.qos.logback.core.Context)
        Context mockContext = mock(Context.class);
        layout.setContext(mockContext);
        Context before = layout.getContext();
        layout.start();
        Context after = layout.getContext();
        assertSame(before, after, "Context reference must not change after start()");
    }

    @Test
    @DisplayName("No exception when start() is invoked on subclass that does not override it")
    void startOnPlainSubclassNoException() {
        PlainLayout plain = new PlainLayout();
        assertFalse(plain.isStarted(), "Precondition");
        // The call should succeed without throwing any exception
        assertDoesNotThrow(plain::start, "Calling start() on a subclass without override must not throw");
        assertTrue(plain.isStarted(), "Layout should be started after start()");
    }
}
