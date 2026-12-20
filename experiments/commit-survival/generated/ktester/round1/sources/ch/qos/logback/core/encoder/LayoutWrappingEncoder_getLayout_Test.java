package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getLayout_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    /**
     * Minimal concrete Layout that stores a name – used for simple equality checks.
     */
    private static class SimpleLayout extends LayoutBase<String> {

        private final String name;

        SimpleLayout(String name) {
            this.name = name;
        }

        @Override
        public String doLayout(String event) {
            // No real formatting needed for these tests
            return name + ":" + event;
        }
    }

    /**
     * Layout with mutable state to verify that callers receive a direct reference.
     */
    private static class MutableLayout extends LayoutBase<String> {

        private String name;

        MutableLayout(String name) {
            this.name = name;
        }

        void setName(String name) {
            this.name = name;
        }

        String getName() {
            return name;
        }

        @Override
        public String doLayout(String event) {
            return name + ":" + event;
        }
    }

    /**
     * A concrete subclass of {@link Layout} used to ensure type preservation.
     */
    private static class CustomLayout extends LayoutBase<String> {

        @Override
        public String doLayout(String event) {
            return "custom:" + event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger suites
        encoder = null;
    }

    @Test
    void getLayout_returnsNullWhenNeverSet() {
        // GIVEN – a newly created encoder (setup in @BeforeEach)
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertNull(result, "Layout should be null when it has not been set");
    }

    @Test
    void getLayout_returnsLayoutPreviouslySet() {
        // GIVEN
        encoder.setLayout(mockLayout);
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertSame(mockLayout, result, "getLayout() must return the exact Layout instance that was set via setLayout()");
    }

    @Test
    void getLayout_returnsNullAfterSettingNull() {
        // GIVEN
        // set a non‑null value first
        encoder.setLayout(mockLayout);
        // now explicitly clear it
        encoder.setLayout(null);
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertNull(result, "Layout should be null after being set to null");
    }

    @Test
    void getLayout_reflectsMostRecentLayoutWhenReplaced() {
        // GIVEN
        Layout<String> first = new SimpleLayout("first");
        Layout<String> second = new SimpleLayout("second");
        encoder.setLayout(first);
        // WHEN – replace with a second layout
        encoder.setLayout(second);
        // THEN
        assertSame(second, encoder.getLayout(), "After a second setLayout call, getLayout() must return the newest layout");
    }

    @Test
    void getLayout_observesMutationsOnReturnedLayoutInstance() {
        // GIVEN
        MutableLayout mutable = new MutableLayout("initial");
        encoder.setLayout(mutable);
        // WHEN – obtain the layout and mutate it
        Layout<String> obtained = encoder.getLayout();
        assertTrue(obtained instanceof MutableLayout, "Returned layout should be our MutableLayout");
        ((MutableLayout) obtained).setName("modified");
        // THEN – a subsequent call must see the same (mutated) instance
        Layout<String> again = encoder.getLayout();
        assertSame(mutable, again, "Subsequent getLayout() must return the same instance");
        assertEquals("modified", ((MutableLayout) again).getName(), "Mutations performed on the retrieved instance must be visible later");
    }

    @Test
    void getLayout_isUnaffectedByStart() {
        // GIVEN
        Layout<String> layout = new SimpleLayout("started");
        encoder.setLayout(layout);
        // WHEN
        // start should not replace or clear the layout
        encoder.start();
        // THEN
        assertSame(layout, encoder.getLayout(), "Calling start() must not change the layout reference");
    }

    @Test
    void getLayout_isUnaffectedByStop() {
        // GIVEN
        Layout<String> layout = new SimpleLayout("stopped");
        encoder.setLayout(layout);
        // normal lifecycle
        encoder.start();
        // WHEN
        // stop should also leave the layout untouched
        encoder.stop();
        // THEN
        assertSame(layout, encoder.getLayout(), "Calling stop() must not change the layout reference");
    }

    @Test
    void getLayout_idempotentAcrossMultipleCalls() {
        // GIVEN
        Layout<String> layout = new SimpleLayout("idempotent");
        encoder.setLayout(layout);
        // WHEN / THEN – call getLayout several times and verify the same reference each time
        for (int i = 0; i < 5; i++) {
            assertSame(layout, encoder.getLayout(), "Repeated getLayout() calls must return the same instance");
        }
    }

    @Test
    void getLayout_preservesSubclassType() {
        // GIVEN
        CustomLayout custom = new CustomLayout();
        encoder.setLayout(custom);
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertSame(custom, result, "The exact subclass instance must be returned");
        assertTrue(result instanceof CustomLayout, "Returned layout should be an instance of CustomLayout");
    }
}
