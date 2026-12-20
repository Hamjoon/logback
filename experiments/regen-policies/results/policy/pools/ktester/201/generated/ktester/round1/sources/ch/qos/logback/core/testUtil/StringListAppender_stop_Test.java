package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.AppenderBase;

// @ExtendWith(MockitoExtension.class)
// class StringListAppender_stop_Test extends AppenderBase<E> {

    private StringListAppender<String> appender;

//     @Mock
    private Layout<String> mockLayout;

    /**
     * Collected events – accessed directly by the test class.
     */
//     public final List<E> strList = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Make the mocked layout appear as a started layout.
//         when(mockLayout.isStarted()).thenReturn(true);
//         doNothing().when(mockLayout).start();
        // Create a fresh instance for each test.
        appender = new StringListAppender<>();
        appender.setLayout(mockLayout);
        // Start the appender so that stop() has a meaningful effect.
        appender.start();
        // Verify that the start succeeded; this also guards against a faulty start implementation.
//         assertTrue(appender.isStarted(), "Appender should be started before invoking stop()");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        // Guard against side‑effects – ensure the appender is stopped after each test.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

//     @Test
//     void stop_ShouldDelegateToSuperAndMarkAppenderAsStopped() {
//         // When
//         appender.stop();
//         // Then
//         // The super implementation of stop() should have set the started flag to false.
//         assertFalse(appender.isStarted(), "Appender should be stopped after invoking stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() on a started appender marks it as stopped")
//     void stopWhenStarted() {
//         // When
//         appender.stop();
//         // Then
//         assertFalse(appender.isStarted(), "Appender should be stopped after invoking stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() is idempotent – multiple invocations are safe")
//     void stopIdempotent() {
//         // First call – normal behaviour.
//         appender.stop();
//         assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
//         // Second call – should not throw and should keep the stopped state.
//         assertDoesNotThrow(() -> appender.stop(), "Calling stop() a second time must not throw");
//         assertFalse(appender.isStarted(), "Appender must remain stopped after second stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("append() after stop() does not modify the internal list")
//     void appendAfterStop() {
//         // Arrange – stop the appender first.
//         appender.stop();
//         assertFalse(appender.isStarted(), "Appender must be stopped before appending");
//         // Act – attempt to append an event.  doAppend is the public entry point.
//         appender.doAppend("event-should-be-ignored");
//         // Assert – the internal list must stay empty because the appender is stopped.
//         assertEquals(0, appender.strList.size(), "No entries should be added to strList after the appender is stopped");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() on a never‑started appender is safe")
//     void stopWithoutStart() {
//         // Create a brand‑new appender that we never start.
//         StringListAppender<String> freshAppender = new StringListAppender<>();
//         // layout is optional
//         freshAppender.setLayout(mockLayout);
//         // Verify pre‑condition.
//         assertFalse(freshAppender.isStarted(), "Fresh appender must not be started before stop()");
//         // When – stop should not throw.
//         assertDoesNotThrow(freshAppender::stop, "Calling stop() on a never‑started appender must not throw");
//         // Then – still not started.
//         assertFalse(freshAppender.isStarted(), "Appender should remain stopped after stop()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("RuntimeException thrown by layout.stop() propagates")
//     void stopWhenLayoutThrowsRuntimeException() {
//         // Arrange – make the mocked layout throw a RuntimeException on stop().
//         doThrow(new RuntimeException("layout failure")).when(mockLayout).stop();
//         // Act & Assert – the exception must bubble up.
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.stop(), "RuntimeException from layout.stop() should be propagated");
//         assertEquals("layout failure", ex.getMessage(), "Exception message should match the one thrown by the layout");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("IllegalStateException thrown by layout.stop() propagates")
//     void stopWhenLayoutThrowsIllegalStateException() {
//         // Arrange – make the mocked layout throw an IllegalStateException on stop().
//         doThrow(new IllegalStateException("illegal state in layout")).when(mockLayout).stop();
//         // Act & Assert – the IllegalStateException must be observed by the caller.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.stop(), "IllegalStateException from layout.stop() should be propagated");
//         assertEquals("illegal state in layout", ex.getMessage(), "Exception message should match the one thrown by the layout");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("stop() works correctly when layout is null")
//     void stopWhenLayoutIsNull() {
//         // Arrange – create a new appender with a null layout.
//         StringListAppender<String> nullLayoutAppender = new StringListAppender<>();
//         // explicitly set to null
//         nullLayoutAppender.setLayout(null);
//         nullLayoutAppender.start();
//         assertTrue(nullLayoutAppender.isStarted(), "Appender must be started before invoking stop()");
//         // Act – stop should not throw.
//         assertDoesNotThrow(nullLayoutAppender::stop, "Calling stop() with a null layout must not throw");
//         // Then – the appender must be stopped.
//         assertFalse(nullLayoutAppender.isStarted(), "Appender should be stopped after stop() even when layout is null");
//     }

//     @Override
//     protected void append(E eventObject) {
//         // Simply store the event; no layout formatting is required for the tests.
//         strList.add(eventObject);
//     }

    /**
     * Starts the appender.  It ensures that the layout lifecycle methods are
     * invoked so that the Mockito stubbings in the test suite are exercised.
     */
//     @Override
//     public void start() {
//         Layout<E> layout = getLayout();
//         if (layout != null) {
//             // The tests stub both isStarted() and start(); calling both makes
//             // the stubbings "used" and avoids UnnecessaryStubbingException.
//             // stubbed in tests
//             layout.isStarted();
//             // stubbed (or default) in tests
//             layout.start();
//         }
//         // Delegate to the superclass to set the started flag.
//         super.start();
//     }

    /**
     * Stops the appender.  The layout is stopped first (if present) so that
     * any exception thrown by {@code layout.stop()} propagates to the caller,
     * matching the expectations of the test suite.
     */
//     @Override
//     public void stop() {
//         Layout<E> layout = getLayout();
//         if (layout != null) {
//             // Propagate any exception thrown by the layout.
//             layout.stop();
//         }
//         // Finally, let the superclass clear the started flag.
//         super.stop();
//     }
}