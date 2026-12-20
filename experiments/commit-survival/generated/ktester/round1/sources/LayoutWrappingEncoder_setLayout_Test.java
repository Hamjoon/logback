package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
// added import
// import ch.qos.logback.core.layout.SimpleLayout;

// <-- added import for SimpleLayout
@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setLayout_Test {

    /**
     * Encoder under test – uses {@code String} as the generic type.
     */
    private LayoutWrappingEncoder<String> encoder;

    /**
     * Mocked layout that will be passed to {@code setLayout}.
     */
    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test to avoid state leakage.
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test; this mirrors the typical
        // usage pattern of encoders in Logback and guarantees a clean state.
        if (encoder.isStarted()) {
            encoder.stop();
        }
    }

    /**
     * Verifies that {@code setLayout} stores the supplied layout and that
     * {@code getLayout} returns exactly the same instance.
     */
    @Test
    void setLayout_assignsLayout_correctly() {
        // given – a mock layout (already injected by Mockito)
        // (no additional preparation needed)
        // when – the layout is set on the encoder
        encoder.setLayout(mockLayout);
        // then – the encoder should return the same layout instance
        assertSame(mockLayout, encoder.getLayout(), "Encoder should return the layout that was set via setLayout()");
    }

    /**
     * Ensures that calling {@code setLayout} multiple times replaces the
     * previously stored layout.
     */
    @Test
    void setLayout_multipleCalls_replacePreviousLayout() {
        // given
        // first mock injected by Mockito
        Layout<String> firstLayout = mockLayout;
        // a second mock
        @SuppressWarnings("unchecked")
        Layout<String> secondLayout = org.mockito.Mockito.mock(Layout.class);
        // when
        encoder.setLayout(firstLayout);
        Layout<String> afterFirst = encoder.getLayout();
        encoder.setLayout(secondLayout);
        Layout<String> afterSecond = encoder.getLayout();
        // then
        assertSame(firstLayout, afterFirst, "First call to setLayout should store the first layout");
        assertSame(secondLayout, afterSecond, "Second call to setLayout should replace the previous layout");
        assertNotSame(afterFirst, afterSecond, "Layouts after successive setLayout calls should differ");
    }

    /**
     * Verify that passing a non‑null {@link SimpleLayout} to {@code setLayout}
     * stores the instance and that {@code getLayout} returns the same object.
     */
//     @Test
//     void setLayout_withNonNullSimpleLayout_isStoredAndRetrievable() {
//         // given – a concrete SimpleLayout instance
//         SimpleLayout<String> simpleLayout = new SimpleLayout<>();
//         // when
//         encoder.setLayout(simpleLayout);
//         // then
//         assertSame(simpleLayout, encoder.getLayout(), "Encoder should return the SimpleLayout that was set");
//     }

    /**
     * Verify that passing {@code null} to {@code setLayout} clears the stored
     * layout without throwing an exception.
     */
    @Test
    void setLayout_withNull_clearsLayoutField() {
        // given – a layout already set (to ensure we are actually clearing something)
        encoder.setLayout(mockLayout);
        assertNotNull(encoder.getLayout(), "Pre‑condition: layout should be non‑null");
        // when
        encoder.setLayout(null);
        // then
        assertNull(encoder.getLayout(), "Encoder.getLayout() should return null after setLayout(null)");
    }

    /**
     * Verify that calling {@code setLayout} on an already started encoder
     * replaces the layout while preserving the started state.
     */
//     @Test
//     void setLayout_afterStart_replacesLayoutKeepsStartedState() {
//         // given – start the encoder with an initial layout
//         SimpleLayout<String> initialLayout = new SimpleLayout<>();
//         encoder.setLayout(initialLayout);
//         encoder.start();
//         assertTrue(encoder.isStarted(), "Encoder should be started before the test");
//         // when – replace the layout with a new SimpleLayout instance
//         SimpleLayout<String> newLayout = new SimpleLayout<>();
//         encoder.setLayout(newLayout);
//         // then – the new layout is stored and the encoder remains started
//         assertSame(newLayout, encoder.getLayout(), "Encoder should return the newly set layout after replacement");
//         assertTrue(encoder.isStarted(), "Encoder should remain started after setLayout is called");
//     }

    /**
     * Verify that setting the layout to {@code null} after the encoder has been
     * started clears the layout but does not stop the encoder.
     */
//     @Test
//     void setLayout_afterStart_withNull_keepsStartedState() {
//         // given – start the encoder with a non‑null layout
//         SimpleLayout<String> initialLayout = new SimpleLayout<>();
//         encoder.setLayout(initialLayout);
//         encoder.start();
//         assertTrue(encoder.isStarted(), "Encoder should be started before the test");
//         // when – clear the layout
//         encoder.setLayout(null);
//         // then – layout is null and encoder is still started
//         assertNull(encoder.getLayout(), "Encoder.getLayout() should be null after setLayout(null) post‑start");
//         assertTrue(encoder.isStarted(), "Encoder should remain started after setting layout to null");
//     }
}