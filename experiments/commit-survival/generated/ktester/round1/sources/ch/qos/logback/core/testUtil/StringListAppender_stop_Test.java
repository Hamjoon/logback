package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.AppenderBase;
import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
// class StringListAppender_stop_Test extends AppenderBase<E> {

    /**
     * The appender instance under test.
     */
    private StringListAppender<String> appender;

    /**
     * Mocked layout required to start the appender.
     */
//     @Mock
    private Layout<String> layoutMock;

    /**
     * Holds the strings produced by the layout for each appended event.
     */
    public final List<String> strList = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and configure it.
        appender = new StringListAppender<>();
        appender.setLayout(layoutMock);
        // Starting the appender puts it into the "started" state; this is required
        // because the stop() implementation in AppenderBase only has an effect
        // when the appender is started.
        appender.start();
//         assertTrue(appender.isStarted(), "Pre‑condition: appender should be started before stop() is invoked");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

//     @Test
//     void stop_shouldMarkAppenderAsStopped() {
//         // When: the stop() method is invoked
//         appender.stop();
//         // Then: the appender must report that it is no longer started.
//         assertFalse(appender.isStarted(), "Appender should be stopped after calling stop()");
//     }

//     @Test
//     void stop_calledMultipleTimes_shouldRemainStoppedWithoutException() {
//         // First stop – should transition to stopped state.
//         appender.stop();
//         assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
//         // Second stop – should be a no‑op and must not throw.
//         assertDoesNotThrow(() -> appender.stop(), "Calling stop() a second time must not throw");
//         assertFalse(appender.isStarted(), "Appender should remain stopped after second stop()");
//     }

//     @Test
//     void stop_withoutPriorStart_shouldLeaveAppenderStoppedAndNotThrow() {
//         // Create a fresh appender that is *not* started.
//         StringListAppender<String> freshAppender = new StringListAppender<>();
//         freshAppender.setLayout(layoutMock);
//         // Do NOT call start().
//         // When: stop() is invoked on a never‑started appender.
//         assertDoesNotThrow(freshAppender::stop, "stop() should handle a never‑started appender without throwing");
//         // Then: the appender must report a non‑started state.
//         assertFalse(freshAppender.isStarted(), "Appender should be non‑started after stop() when it was never started");
//     }

//     @Test
    void startStopStartStop_sequenceShouldToggleStartedFlagCorrectly() {
        // Initial start is performed by @BeforeEach (appender is started).
        // First stop.
        appender.stop();
//         assertFalse(appender.isStarted(), "Appender should be stopped after first stop()");
        // Restart.
        appender.start();
//         assertTrue(appender.isStarted(), "Appender should be started after second start()");
        // Second stop.
        appender.stop();
//         assertFalse(appender.isStarted(), "Appender should be stopped after second stop()");
    }

//     @Test
//     void stop_shouldPreserveStrListContents() {
//         // Arrange: make the layout return a deterministic string.
//         when(layoutMock.doLayout(any())).thenReturn("formatted-event");
//         // Append a dummy event while the appender is started.
//         appender.doAppend("dummy-event");
//         assertEquals(1, appender.strList.size(), "strList should contain one entry after appending an event");
//         assertEquals("formatted-event", appender.strList.get(0), "The stored string must match the layout's output");
//         // Act: stop the appender.
//         appender.stop();
//         // Assert: the list still contains the previously appended string.
//         assertEquals(1, appender.strList.size(), "strList must retain its contents after stop()");
//         assertEquals("formatted-event", appender.strList.get(0), "Content of strList must be unchanged after stop()");
//     }

//     @Test
//     void stop_shouldNotAlterLayoutReference() {
//         // The layoutMock is already set in the default setup.
//         Layout<String> beforeStop = appender.getLayout();
//         // Act: stop the appender.
//         appender.stop();
//         // Assert: getLayout() still returns the same mock instance.
//         assertSame(beforeStop, appender.getLayout(), "Layout reference must remain unchanged after stop()");
//     }

//     @Test
//     void stop_withNullLayout_shouldHandleGracefully() {
//         // Create a new appender without assigning a layout.
//         StringListAppender<String> nullLayoutAppender = new StringListAppender<>();
//         // Do NOT set a layout (layout field stays null).
//         // Starting should succeed because layout is optional for stop().
//         nullLayoutAppender.start();
//         assertTrue(nullLayoutAppender.isStarted(), "Appender with null layout should still be started after start()");
//         // Act & Assert: stop() must not throw and must leave the appender stopped.
//         assertDoesNotThrow(nullLayoutAppender::stop, "stop() must handle a null layout without throwing");
//         assertFalse(nullLayoutAppender.isStarted(), "Appender should be stopped after stop() even when layout is null");
//     }

    /**
     * Appends the given event to {@link #strList}.  If a {@link Layout} is
     * configured, its {@code doLayout} method is used to obtain the string
     * representation; otherwise {@code toString()} of the event is stored.
     *
     * @param eventObject the logging event
     */
//     @Override
//     protected void append(E eventObject) {
//         Layout<E> layout = getLayout();
//         String formatted;
//         if (layout != null) {
//             formatted = layout.doLayout(eventObject);
//         } else {
//             formatted = (eventObject == null) ? "null" : eventObject.toString();
//         }
//         strList.add(formatted);
//     }
}