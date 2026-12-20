package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringListAppender_start_Test {

    private StringListAppender<String> appender;

    @Mock
    private Layout<String> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        appender = new StringListAppender<>();
        // Populate the list with a dummy value to verify that start() clears it
        appender.strList.add("dummy");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void start_clearsListAndDoesNotStartWhenLayoutIsNull() {
        // Given
        // layout is null
        appender.setLayout(null);
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "The internal list should be cleared");
        assertFalse(appender.isStarted(), "Appender should not be started when layout is null");
    }

    @Test
    void start_clearsListAndDoesNotStartWhenLayoutNotStarted() {
        // Given
        // mockLayout.isStarted() returns false by default
        appender.setLayout(mockLayout);
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "The internal list should be cleared");
        assertFalse(appender.isStarted(), "Appender should not be started when layout is not started");
    }

    @Test
    void start_clearsListAndStartsWhenLayoutIsStarted() {
        // Given
        // Configure the mock layout to appear as started
        org.mockito.Mockito.when(mockLayout.isStarted()).thenReturn(true);
        appender.setLayout(mockLayout);
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "The internal list should be cleared");
        assertTrue(appender.isStarted(), "Appender should be started when layout is started");
    }

    /**
     * If {@code strList} is {@code null} before invoking {@code start()},
     * a {@link NullPointerException} should be thrown because the method
     * attempts to call {@code clear()} on the field.
     */
    @Test
    void start_throwsNPE_whenStrListIsNull() {
        // Given
        // break the internal list
        appender.strList = null;
        // layout does not matter for this case
        appender.setLayout(null);
        // When / Then
        assertThrows(NullPointerException.class, () -> appender.start(), "Calling start() with a null strList should throw NullPointerException");
    }

    /**
     * Repeated calls to {@code start()} must clear the list each time and
     * leave the appender in the same state (started / not started) dictated
     * by the layout's {@code isStarted()} value.
     */
    @ParameterizedTest(name = "[{index}] layoutStarted={0} → expectedStarted={1}")
    @CsvSource({ "true, true", "false, false" })
    void start_repeatedCalls_clearsListEachTime_andKeepsExpectedState(boolean layoutStarted, boolean expectedStarted) {
        // Arrange
        when(mockLayout.isStarted()).thenReturn(layoutStarted);
        appender.setLayout(mockLayout);
        // ---- first call ---------------------------------------------------
        appender.start();
        assertTrue(appender.strList.isEmpty(), "First start must clear the list");
        assertEquals(expectedStarted, appender.isStarted(), "First start – started flag does not match expectation");
        // Populate the list again to verify that the second call also clears it
        appender.strList.add("again");
        // ---- second call --------------------------------------------------
        appender.start();
        assertTrue(appender.strList.isEmpty(), "Second start must also clear the list");
        assertEquals(expectedStarted, appender.isStarted(), "Second start – started flag does not match expectation");
    }

    /**
     * When the layout is {@code null} but the internal list already contains
     * elements, {@code start()} must still clear the list and keep the appender
     * stopped.
     */
    @Test
    void start_clearsExistingListWhenLayoutIsNull_evenIfAlreadyPopulated() {
        // Given
        appender.strList.clear();
        appender.strList.add("one");
        appender.strList.add("two");
        appender.setLayout(null);
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "List must be empty after start with null layout");
        assertFalse(appender.isStarted(), "Appender must remain not started with null layout");
    }

    /**
     * When the layout is started and the internal list already contains
     * elements, {@code start()} must clear the list and start the appender.
     */
    @Test
    void start_clearsExistingListWhenLayoutIsStarted_evenIfAlreadyPopulated() {
        // Given
        appender.strList.clear();
        appender.strList.add("a");
        appender.strList.add("b");
        when(mockLayout.isStarted()).thenReturn(true);
        appender.setLayout(mockLayout);
        // When
        appender.start();
        // Then
        assertTrue(appender.strList.isEmpty(), "List must be cleared when layout is started");
        assertTrue(appender.isStarted(), "Appender must be started when layout is started");
    }
}
