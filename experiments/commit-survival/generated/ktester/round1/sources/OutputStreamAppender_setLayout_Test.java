package ch.qos.logback.core;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setLayout_Test {

    /**
     * Shared context for all tests
     */
    private static ContextBase context;

    /**
     * Mocked layout that will be supplied to the appender
     */
    @Mock
    private Layout<Object> mockLayout;

    /**
     * The appender under test – we use a spy so that we can verify protected calls
     */
    private OutputStreamAppender<Object> spyAppender;

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh context (and therefore a fresh StatusManager) for every test
        context = new ContextBase();
        // Create a real appender, then spy on it
        OutputStreamAppender<Object> realAppender = new OutputStreamAppender<>();
        realAppender.setContext(context);
        spyAppender = spy(realAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests
        clearInvocations(spyAppender);
    }

    /**
     * Verifies that {@code setLayout(Layout)} creates a {@link LayoutWrappingEncoder},
     * assigns the supplied layout to it, sets the same context on the encoder,
     * and finally stores the encoder in the appender.
     */
    @Test
    void testSetLayoutWrapsLayoutInEncoderAndSetsContext() {
        // Act
        spyAppender.setLayout(mockLayout);
        // Assert – encoder must be a LayoutWrappingEncoder
        Encoder<Object> encoder = spyAppender.getEncoder();
        assertNotNull(encoder, "Encoder should not be null after setLayout");
        assertTrue(encoder instanceof LayoutWrappingEncoder, "Encoder should be an instance of LayoutWrappingEncoder");
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        // The layout inside the encoder must be the one we passed
        assertSame(mockLayout, lwe.getLayout(), "LayoutWrappingEncoder should contain the layout supplied to setLayout");
        // The encoder must have the same context as the appender
        assertSame(context, lwe.getContext(), "LayoutWrappingEncoder should inherit the appender's context");
    }

    /**
     * Verifies that three warning messages are emitted when {@code setLayout} is called.
     * The messages are defined in the source code of {@code setLayout}.
     */
    @Test
    void testSetLayoutAddsWarnings() {
        // Act
        spyAppender.setLayout(mockLayout);
        // Verify that the protected addWarn method was called three times with the expected substrings
        verify(spyAppender, times(3)).addWarn(argThat(msg -> msg.contains("no longer admits a layout") || msg.contains("wrapping your layout in LayoutWrappingEncoder") || msg.contains("See also " + CoreConstants.CODES_URL)));
        // Additionally, inspect the StatusManager to ensure the warnings are recorded there
        StatusManager sm = spyAppender.getStatusManager();
        assertNotNull(sm, "StatusManager should be present");
        List<Status> statusList = sm.getCopyOfStatusList();
        assertEquals(3, statusList.size(), "Exactly three status entries should have been added");
        // Check each status is a WARN and contains the expected fragments
        boolean layoutWarnFound = false;
        boolean wrappingWarnFound = false;
        boolean urlWarnFound = false;
        for (Status s : statusList) {
            assertEquals(Status.WARN, s.getLevel(), "All statuses should be WARN level");
            String msg = s.getMessage();
            if (msg.contains("no longer admits a layout")) {
                layoutWarnFound = true;
            } else if (msg.contains("wrapping your layout in LayoutWrappingEncoder")) {
                wrappingWarnFound = true;
            } else if (msg.contains("See also " + CoreConstants.CODES_URL)) {
                urlWarnFound = true;
            }
        }
        assertTrue(layoutWarnFound, "Warning about layout not being admitted should be present");
        assertTrue(wrappingWarnFound, "Warning about wrapping layout should be present");
        assertTrue(urlWarnFound, "Warning with CODES_URL should be present");
    }

    @Test
    void testSetLayoutWithNullLayout() {
        // Act – supply null layout
        spyAppender.setLayout(null);
        // Encoder must still be a LayoutWrappingEncoder
        Encoder<Object> encoder = spyAppender.getEncoder();
        assertNotNull(encoder);
        assertTrue(encoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        // Layout inside encoder should be null
        assertNull(lwe.getLayout(), "Layout should be null when null is supplied");
        // Context should be propagated
        assertSame(context, lwe.getContext());
        // Verify three warnings as in the normal case
        verify(spyAppender, times(3)).addWarn(anyString());
        assertEquals(3, spyAppender.getStatusManager().getCopyOfStatusList().size(), "Three warnings must be recorded even for null layout");
    }

    @Test
    void testSetLayoutReplacesExistingEncoder() {
        // Arrange – set a dummy encoder first
        @SuppressWarnings("unchecked")
        Encoder<Object> dummyEncoder = mock(Encoder.class);
        spyAppender.setEncoder(dummyEncoder);
        assertSame(dummyEncoder, spyAppender.getEncoder(), "Pre‑condition: dummy encoder set");
        // Act – call setLayout
        spyAppender.setLayout(mockLayout);
        // Assert – a new LayoutWrappingEncoder replaces the old one
        Encoder<Object> newEncoder = spyAppender.getEncoder();
        assertNotNull(newEncoder);
        assertTrue(newEncoder instanceof LayoutWrappingEncoder);
        assertNotSame(dummyEncoder, newEncoder, "Encoder should be replaced by a new instance");
    }

    @Test
    void testSetLayoutWhenAppenderHasNoContext() {
        // Create an appender without calling setContext()
        OutputStreamAppender<Object> appenderNoCtx = new OutputStreamAppender<>();
        OutputStreamAppender<Object> spyNoCtx = spy(appenderNoCtx);
        // Act
        spyNoCtx.setLayout(mockLayout);
        // Encoder must be created and its context must be null
        Encoder<Object> encoder = spyNoCtx.getEncoder();
        assertNotNull(encoder);
        assertTrue(encoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        assertNull(lwe.getContext(), "Encoder context should be null when appender context is null");
        // Verify warnings are still added
        verify(spyNoCtx, times(3)).addWarn(anyString());
    }

    @Test
    void testSetLayoutCalledTwiceWithDifferentLayouts() {
        // First call
        Layout<Object> firstLayout = mock(Layout.class);
        spyAppender.setLayout(firstLayout);
        Encoder<Object> firstEncoder = spyAppender.getEncoder();
        assertTrue(firstEncoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lweFirst = (LayoutWrappingEncoder<Object>) firstEncoder;
        assertSame(firstLayout, lweFirst.getLayout());
        // Capture warning count after first call
        int warningsAfterFirst = spyAppender.getStatusManager().getCopyOfStatusList().size();
        assertEquals(3, warningsAfterFirst, "Three warnings expected after first call");
        // Second call with a different layout
        Layout<Object> secondLayout = mock(Layout.class);
        spyAppender.setLayout(secondLayout);
        Encoder<Object> secondEncoder = spyAppender.getEncoder();
        assertTrue(secondEncoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lweSecond = (LayoutWrappingEncoder<Object>) secondEncoder;
        assertSame(secondLayout, lweSecond.getLayout());
        // Ensure a new encoder instance was created
        assertNotSame(firstEncoder, secondEncoder, "Second call should produce a new encoder instance");
        // Total warnings should be six
        int totalWarnings = spyAppender.getStatusManager().getCopyOfStatusList().size();
        assertEquals(6, totalWarnings, "Six warnings should be recorded after two calls");
    }

    @Test
    void testSetLayoutReplacesExistingLayoutWrappingEncoder() {
        // First call – creates encoder A
        Layout<Object> initialLayout = mock(Layout.class);
        spyAppender.setLayout(initialLayout);
        Encoder<Object> encoderA = spyAppender.getEncoder();
        assertTrue(encoderA instanceof LayoutWrappingEncoder);
        // Second call – should replace with encoder B
        Layout<Object> newLayout = mock(Layout.class);
        spyAppender.setLayout(newLayout);
        Encoder<Object> encoderB = spyAppender.getEncoder();
        assertTrue(encoderB instanceof LayoutWrappingEncoder);
        assertNotSame(encoderA, encoderB, "Encoder should be replaced by a new instance");
        // Verify layout inside new encoder
        LayoutWrappingEncoder<Object> lweB = (LayoutWrappingEncoder<Object>) encoderB;
        assertSame(newLayout, lweB.getLayout());
        // Six warnings total (three per call)
        assertEquals(6, spyAppender.getStatusManager().getCopyOfStatusList().size(), "Six warnings expected after two successive setLayout calls");
    }

    @Test
    void testSetLayoutAfterAppenderStart() {
        // Start the appender
        spyAppender.start();
        assertTrue(spyAppender.isStarted(), "Appender should be in STARTED state before setLayout");
        // Call setLayout while started
        spyAppender.setLayout(mockLayout);
        // Encoder must be replaced as usual
        Encoder<Object> encoder = spyAppender.getEncoder();
        assertTrue(encoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        assertSame(mockLayout, lwe.getLayout());
        // Verify three additional warnings
        assertEquals(3, spyAppender.getStatusManager().getCopyOfStatusList().size(), "Three warnings should be added even when appender is started");
        // Lifecycle state must now be STOPPED (setLayout stops the appender)
        assertFalse(spyAppender.isStarted(), "Appender should be stopped after setLayout");
    }

    @Test
    void testImmediateFlushFlagUnchangedBySetLayout() {
        // Capture the default value (true) and also test a false value
        boolean original = spyAppender.isImmediateFlush();
        assertTrue(original, "Default immediateFlush should be true");
        // Change to false, then call setLayout
        spyAppender.setImmediateFlush(false);
        spyAppender.setLayout(mockLayout);
        assertFalse(spyAppender.isImmediateFlush(), "immediateFlush should stay false after setLayout");
        // Reset to true and verify again
        spyAppender.setImmediateFlush(true);
        spyAppender.setLayout(mockLayout);
        assertTrue(spyAppender.isImmediateFlush(), "immediateFlush should stay true after setLayout");
    }

    @Test
    void testSetLayoutPropagatesExceptionFromEncoderSetLayout() {
        // Use Mockito's mockConstruction to replace the newly created LayoutWrappingEncoder
        try (MockedConstruction<LayoutWrappingEncoder> mocked = mockConstruction(LayoutWrappingEncoder.class, (mock, ctx) -> doThrow(new RuntimeException("layout failure")).when(mock).setLayout(any()))) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyAppender.setLayout(mockLayout), "Exception from LayoutWrappingEncoder#setLayout should propagate");
            assertEquals("layout failure", thrown.getMessage());
            // Because construction failed, encoder should remain null
            assertNull(spyAppender.getEncoder(), "Encoder should stay null when exception occurs");
        }
    }

    @Test
    void testSetLayoutPropagatesIllegalArgumentException() {
        // Same technique, but with a different exception type
        try (MockedConstruction<LayoutWrappingEncoder> mocked = mockConstruction(LayoutWrappingEncoder.class, (mock, ctx) -> doThrow(new IllegalArgumentException("invalid layout")).when(mock).setLayout(any()))) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> spyAppender.setLayout(mockLayout), "IllegalArgumentException should propagate");
            assertEquals("invalid layout", thrown.getMessage());
            assertNull(spyAppender.getEncoder(), "Encoder should remain null after exception");
        }
    }
}
