package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_setMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that the
        // internal CyclicBuffer is initialized.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #testSetMaxSize_SingleCall(int, int)}.
     *
     * Each {@link Arguments} entry corresponds to one JSON test case.
     */
    private static Stream<Arguments> provideSingleSetMaxSizeCases() {
        return Stream.of(// typical positive value
        Arguments.of(1024, 1024), // zero value
        Arguments.of(0, 0), // negative value
        Arguments.of(-1, -1), // maximum int value
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // value after the appender has already been started (default start in @BeforeEach)
        Arguments.of(256, 256), // setting the same value as the default (default is 512)
        Arguments.of(512, 512));
    }

    @Test
    void setMaxSize_updatesInternalMaxSize() {
        // given: a non‑default size
        int newSize = 1024;
        // when: the size is set via the public API
        appender.setMaxSize(newSize);
        // then: the getter should reflect the new value
        assertEquals(newSize, appender.getMaxSize(), "maxSize should be updated to the value passed to setMaxSize");
    }

    @Test
    void setMaxSize_allowsZeroAndNegativeValues() {
        // The implementation does not guard against non‑positive values,
        // so we verify the current behaviour (it simply stores the value).
        int zeroSize = 0;
        appender.setMaxSize(zeroSize);
        assertEquals(zeroSize, appender.getMaxSize(), "maxSize should be set to zero when zero is supplied");
        int negativeSize = -10;
        appender.setMaxSize(negativeSize);
        assertEquals(negativeSize, appender.getMaxSize(), "maxSize should be set to the negative value supplied");
    }

    /**
     * Parameterized test that verifies a single call to {@code setMaxSize}
     * stores the exact value supplied, regardless of its sign or magnitude.
     *
     * The test data originates from the JSON test specification.
     */
    @ParameterizedTest(name = "[{index}] setMaxSize({0}) → expected getMaxSize() = {1}")
    @MethodSource("provideSingleSetMaxSizeCases")
    void testSetMaxSize_SingleCall(int inputSize, int expectedSize) {
        // when: the size is set via the public API
        appender.setMaxSize(inputSize);
        // then: the getter should reflect the new value
        assertEquals(expectedSize, appender.getMaxSize(), () -> "maxSize should be " + expectedSize + " after setMaxSize(" + inputSize + ")");
    }

    /**
     * Verifies that calling {@code setMaxSize} after a {@code reset()}
     * updates the internal field correctly.
     */
    @Test
    void testSetMaxSize_AfterReset() {
        // given: the appender is reset (clears the internal buffer)
        appender.reset();
        // when: a new max size is supplied
        int newSize = 128;
        appender.setMaxSize(newSize);
        // then: the getter reflects the value set after reset
        assertEquals(newSize, appender.getMaxSize(), "maxSize should be updated to the value supplied after reset");
    }

    /**
     * Verifies that a second invocation of {@code setMaxSize} overwrites the
     * previous value.
     */
    @Test
    void testSetMaxSize_Twice_SecondWins() {
        // first call
        appender.setMaxSize(100);
        // second call with a different value
        appender.setMaxSize(200);
        // the last value should be stored
        assertEquals(200, appender.getMaxSize(), "The second call to setMaxSize should overwrite the first value");
    }
}
