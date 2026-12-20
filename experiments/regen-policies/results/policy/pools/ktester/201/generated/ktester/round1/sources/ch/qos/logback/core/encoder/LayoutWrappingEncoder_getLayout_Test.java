package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_getLayout_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    private AutoCloseable mocks;

    @Mock
    private Layout<String> // first mock layout
    mockLayout1;

    @Mock
    private Layout<String> // second mock layout (used for replacement test)
    mockLayout2;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and the encoder under test
        mocks = MockitoAnnotations.openMocks(this);
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clean up Mockito resources
        mocks.close();
        encoder = null;
    }

    @Test
    void getLayout_returnsNullWhenNotSet() {
        // GIVEN – encoder has just been created and no layout was set
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertNull(result, "Layout should be null when it has not been set");
    }

    @Test
    void getLayout_returnsSameInstanceAfterSet() {
        // GIVEN – a mock layout is injected into the encoder
        encoder.setLayout(mockLayout1);
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertSame(mockLayout1, result, "getLayout should return the layout that was set via setLayout");
    }

    /**
     * When the layout is replaced by a different instance, {@code getLayout()}
     * must reflect the new instance.
     */
    @Test
    void getLayout_reflectsReplacedLayout() {
        // GIVEN – first layout is set
        encoder.setLayout(mockLayout1);
        // AND – a different layout is set later
        encoder.setLayout(mockLayout2);
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertSame(mockLayout2, result, "After replacing the layout, getLayout should return the new instance");
    }

    /**
     * Calling {@code start()} on the encoder must not alter the stored layout;
     * {@code getLayout()} should still return the layout that was set before {@code start()}.
     */
    @Test
    void getLayout_unchangedAfterStart() {
        // GIVEN – a layout is set
        encoder.setLayout(mockLayout1);
        // AND – the encoder is started
        encoder.start();
        // WHEN
        Layout<String> result = encoder.getLayout();
        // THEN
        assertSame(mockLayout1, result, "Starting the encoder must not change the layout reference");
    }
}
