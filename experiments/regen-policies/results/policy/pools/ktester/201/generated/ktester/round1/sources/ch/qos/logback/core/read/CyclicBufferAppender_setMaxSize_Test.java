package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_setMaxSize_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it so that
        // append() and other lifecycle methods can be used.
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

    /**
     * Supplies the test data defined in the JSON test cases.
     *
     * @return a stream of {@link Arguments} where each argument contains:
     *         <ul>
     *           <li>the value passed to {@code setMaxSize}</li>
     *           <li>the expected value returned by {@code getMaxSize}</li>
     *         </ul>
     */
    private static Stream<Arguments> provideMaxSizeValues() {
        return Stream.of(// default unchanged (setting to the default value)
        Arguments.of(512, 512), // larger positive value
        Arguments.of(1024, 1024), // zero is accepted
        Arguments.of(0, 0), // negative values are accepted (no validation)
        Arguments.of(-1, -1), // extreme positive value (Integer.MAX_VALUE)
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // smallest positive value
        Arguments.of(1, 1), // just below default
        Arguments.of(511, 511), // just above default
        Arguments.of(513, 513), // extreme negative value (Integer.MIN_VALUE)
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void setMaxSizeUpdatesReportedValue() {
        // Default max size defined in the class is 512.
        assertEquals(512, appender.getMaxSize(), "Default max size should be 512 before any change.");
        // Change the size.
        appender.setMaxSize(10);
        assertEquals(10, appender.getMaxSize(), "setMaxSize should update the value returned by getMaxSize().");
    }

    @Test
    void bufferHonoursNewMaxSizeAfterSettingIt() {
        // Reduce the buffer size to a small number.
        appender.setMaxSize(3);
        // Restart the appender so that the internal cyclic buffer is recreated
        // with the new maxSize. This mirrors the behaviour of Logback where the
        // buffer size is taken into account during start().
        appender.stop();
        appender.start();
        assertEquals(3, appender.getMaxSize(), "The buffer max size should be set to 3.");
        // Append more elements than the new max size.
        appender.append("event-1");
        appender.append("event-2");
        appender.append("event-3");
        // this should push out "event-1"
        appender.append("event-4");
        // The buffer length must never exceed the configured max size.
        assertEquals(3, appender.getLength(), "Buffer length must respect the configured max size.");
        // Verify that the oldest element was discarded.
        assertEquals("event-2", appender.get(0), "The oldest retained element should be 'event-2'.");
        assertEquals("event-3", appender.get(1), "The second element should be 'event-3'.");
        assertEquals("event-4", appender.get(2), "The newest element should be 'event-4'.");
    }

    @Test
    void increasingMaxSizeAllowsMoreElements() {
        // Start with a small buffer.
        appender.setMaxSize(2);
        appender.append("a");
        appender.append("b");
        assertEquals(2, appender.getLength());
        // Increase the max size.
        appender.setMaxSize(5);
        assertEquals(5, appender.getMaxSize());
        // Append additional elements; now the buffer should grow up to the new limit.
        appender.append("c");
        appender.append("d");
        appender.append("e");
        assertEquals(5, appender.getLength(), "After increasing max size, buffer should grow up to the new limit.");
        // Verify the order of retained elements.
        assertEquals("a", appender.get(0));
        assertEquals("b", appender.get(1));
        assertEquals("c", appender.get(2));
        assertEquals("d", appender.get(3));
        assertEquals("e", appender.get(4));
    }

    /**
     * Ensures that when {@code setMaxSize} is called more than once, the
     * last invocation determines the effective size.
     */
    @Test
    void setMaxSizeMultipleCalls_LastValueWins() {
        // First call
        appender.setMaxSize(100);
        assertEquals(100, appender.getMaxSize(), "After first setMaxSize(100) the getter should return 100.");
        // Second call overrides the first
        appender.setMaxSize(200);
        assertEquals(200, appender.getMaxSize(), "After second setMaxSize(200) the getter should return 200, overriding the previous value.");
    }

    @Test
    void setMaxSizeUpdatesReportedValue_Simple() {
        // Default max size defined in the class is 512.
        assertEquals(512, appender.getMaxSize(), "Default max size should be 512 before any change.");
        // Change the size.
        appender.setMaxSize(10);
        assertEquals(10, appender.getMaxSize(), "setMaxSize should update the value returned by getMaxSize().");
    }
}
