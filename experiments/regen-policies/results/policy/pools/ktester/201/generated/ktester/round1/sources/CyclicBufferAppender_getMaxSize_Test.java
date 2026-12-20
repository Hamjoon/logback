package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class CyclicBufferAppender_getMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it so that the internal
        // CyclicBuffer is instantiated.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any internal resources.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> zeroAndNegativeProvider() {
        return Stream.of(// zero edge case
        Arguments.of(0), // negative edge case
        Arguments.of(-10));
    }

    private static Stream<Arguments> extremeIntValuesProvider() {
        return Stream.of(// 2147483647
        Arguments.of(Integer.MAX_VALUE), // -2147483648
        Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void defaultMaxSizeIs512() {
        // given – the appender has just been started (default maxSize = 512)
        // when
        int maxSize = appender.getMaxSize();
        // then
        assertEquals(512, maxSize, "The default max size of a newly created CyclicBufferAppender should be 512");
    }

    @Test
    void setMaxSizeChangesValueReturnedByGetMaxSize() {
        // given
        int newSize = 1024;
        // when
        appender.setMaxSize(newSize);
        int retrievedSize = appender.getMaxSize();
        // then
        assertEquals(newSize, retrievedSize, "After calling setMaxSize, getMaxSize should return the newly set value");
    }

    @ParameterizedTest(name = "[{index}] setMaxSize({0}) → getMaxSize() = {0}")
    @MethodSource("zeroAndNegativeProvider")
    void zeroOrNegativeMaxSize(int input) {
        // given
        appender.setMaxSize(input);
        // when
        int result = appender.getMaxSize();
        // then
        assertEquals(input, result, "getMaxSize should return the exact value that was set, even if it is zero or negative");
    }

    @ParameterizedTest(name = "[{index}] setMaxSize({0}) → getMaxSize() = {0}")
    @MethodSource("extremeIntValuesProvider")
    void extremeIntValues(int extremeValue) {
        // given
        appender.setMaxSize(extremeValue);
        // when
        int result = appender.getMaxSize();
        // then
        assertEquals(extremeValue, result, "The getter must faithfully return Integer.MAX_VALUE / Integer.MIN_VALUE when set");
    }

    @Test
    void maxSizeRemainsAfterStart() {
        // given
        int newSize = 256;
        appender.setMaxSize(newSize);
        // when – start is called again (should be a no‑op regarding maxSize)
        appender.start();
        int result = appender.getMaxSize();
        // then
        assertEquals(newSize, result, "Calling start() must not modify the previously set maxSize");
    }

    @Test
    void maxSizeRemainsAfterStop() {
        // given
        int newSize = 128;
        appender.setMaxSize(newSize);
        // when – stop the appender
        appender.stop();
        int result = appender.getMaxSize();
        // then
        assertEquals(newSize, result, "Calling stop() must not modify the previously set maxSize");
    }

    @Test
    void maxSizeRemainsAfterReset() {
        // given
        int newSize = 512;
        appender.setMaxSize(newSize);
        // when – reset clears the buffer but should not affect maxSize
        appender.reset();
        int result = appender.getMaxSize();
        // then
        assertEquals(newSize, result, "reset() should not alter the maxSize field");
    }

    @Test
    void multipleSetMaxSizeCallsLastOneWins() {
        // given – first assignment
        appender.setMaxSize(64);
        // when – second (overriding) assignment
        appender.setMaxSize(256);
        int result = appender.getMaxSize();
        // then
        assertEquals(256, result, "The most recent setMaxSize call should determine the value returned by getMaxSize");
    }

    @Test
    void setMaxSizeAfterStartReflectsLatestValue() {
        // given – initial size
        appender.setMaxSize(100);
        // when – start (already started, but we invoke explicitly to simulate a lifecycle transition)
        appender.start();
        // then – change size again
        appender.setMaxSize(200);
        int result = appender.getMaxSize();
        // then
        assertEquals(200, result, "After a start() call, a subsequent setMaxSize must be reflected by getMaxSize");
    }
}
