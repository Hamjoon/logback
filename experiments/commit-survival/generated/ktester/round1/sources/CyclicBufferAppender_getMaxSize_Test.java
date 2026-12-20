package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_getMaxSize_Test {

    private CyclicBufferAppender<String> cyclicBufferAppender;

    @BeforeEach
    void setupBeforeEach() {
        cyclicBufferAppender = new CyclicBufferAppender<>();
        // Starting the appender is required for it to become active.
        cyclicBufferAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources.
        if (cyclicBufferAppender != null) {
            cyclicBufferAppender.stop();
        }
    }

    @Test
    void defaultMaxSize_is512() {
        // Given a freshly started CyclicBufferAppender,
        // When getMaxSize() is invoked,
        // Then it should return the default value (512).
        int maxSize = cyclicBufferAppender.getMaxSize();
        assertEquals(512, maxSize, "Default maxSize should be 512");
    }

    @Test
    void setMaxSize_reflectsInGetter() {
        // Given a CyclicBufferAppender,
        // When we change its max size,
        // Then getMaxSize() should return the new value.
        int newSize = 1024;
        cyclicBufferAppender.setMaxSize(newSize);
        int retrievedSize = cyclicBufferAppender.getMaxSize();
        assertEquals(newSize, retrievedSize, "maxSize should reflect the value set via setMaxSize()");
    }

    @ParameterizedTest(name = "setMaxSize({0}) should be returned unchanged")
    @ValueSource(ints = { 0, -1 })
    void setMaxSize_allowsZeroAndNegative(int newSize) {
        // The setter does not enforce constraints; any int value should be stored as‑is.
        cyclicBufferAppender.setMaxSize(newSize);
        assertEquals(newSize, cyclicBufferAppender.getMaxSize(), "maxSize should return the exact value that was set, even if zero or negative");
    }

    @Test
    void multipleUpdates_lastAssignmentWins_case1() {
        // set 256 then 512 -> expect 512
        cyclicBufferAppender.setMaxSize(256);
        cyclicBufferAppender.setMaxSize(512);
        assertEquals(512, cyclicBufferAppender.getMaxSize(), "After multiple updates, the last assigned value should be returned");
    }

    @Test
    void multipleUpdates_lastAssignmentWins_case2() {
        // set 1024 then 256 -> expect 256
        cyclicBufferAppender.setMaxSize(1024);
        cyclicBufferAppender.setMaxSize(256);
        assertEquals(256, cyclicBufferAppender.getMaxSize(), "After multiple updates, the last assigned value should be returned");
    }

    @ParameterizedTest(name = "setMaxSize(Integer.{0}) should be returned unchanged")
    @CsvSource({ "MAX_VALUE, 2147483647", "MIN_VALUE, -2147483648" })
    void setMaxSize_extremeValues(String constantName, int expected) {
        // Resolve the constant manually – the test data already contains the numeric value.
        cyclicBufferAppender.setMaxSize(expected);
        assertEquals(expected, cyclicBufferAppender.getMaxSize(), "Getter must return the exact extreme value set via setMaxSize (" + constantName + ")");
    }

    @Test
    void getMaxSize_afterStart_withoutChange_stillDefault() {
        // start() is already called in @BeforeEach; verify default remains.
        assertEquals(512, cyclicBufferAppender.getMaxSize(), "Calling start() should not modify the default maxSize");
    }

    @Test
    void getMaxSize_afterStart_thenSetReflectsChange() {
        // Change after start – should be reflected.
        cyclicBufferAppender.setMaxSize(200);
        assertEquals(200, cyclicBufferAppender.getMaxSize(), "Setter should work after the appender has been started");
    }

    @Test
    void getMaxSize_afterStop_retainsValue() {
        // Set a value, stop the appender, then verify the value is unchanged.
        cyclicBufferAppender.setMaxSize(300);
        // stop does not reset maxSize
        cyclicBufferAppender.stop();
        assertEquals(300, cyclicBufferAppender.getMaxSize(), "Stopping the appender must not alter the stored maxSize");
    }

    @Test
    void getMaxSize_afterReset_retainsValue() {
        // Set a value, reset the buffer, then verify maxSize is unchanged.
        cyclicBufferAppender.setMaxSize(400);
        // reset only clears the buffer
        cyclicBufferAppender.reset();
        assertEquals(400, cyclicBufferAppender.getMaxSize(), "Resetting the appender must not change the configured maxSize");
    }
}