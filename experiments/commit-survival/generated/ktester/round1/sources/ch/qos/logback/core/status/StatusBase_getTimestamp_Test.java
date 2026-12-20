package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.params.provider.Arguments;
// <-- added import for Consumer
import java.util.function.Consumer;

@ExtendWith(MockitoExtension.class)
class StatusBase_getTimestamp_Test {

    /**
     * Instance under test – a concrete subclass of {@link StatusBase}.
     */
    private InfoStatus status;

    /**
     * The moment just before the {@link #status} instance is created.
     */
    private long beforeCreation;

    @BeforeEach
    void setupBeforeEach() {
        // Capture the time right before constructing the object.
        beforeCreation = System.currentTimeMillis();
        // Use the test class itself as the origin (any non‑null object works).
        status = new InfoStatus("test-message", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help the garbage collector; not strictly necessary.
        status = null;
    }

    private static void setTimestamp(InfoStatus s, long value) {
        try {
            Field f = StatusBase.class.getDeclaredField("timestamp");
            f.setAccessible(true);
            f.setLong(s, value);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to set timestamp via reflection", e);
        }
    }

    private static Stream<Arguments> timestampRetrievalProvider() {
        return Stream.of(// default instance – no explicit timestamp assignment
        arguments((Consumer<InfoStatus>) s -> {
        }, 0L, "Default timestamp should be 0"), // set to a known positive epoch millisecond value
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, 1622547800000L), 1622547800000L, "Positive epoch timestamp set via reflection"), // set to a negative number (corrupted timestamp)
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, -123456789L), -123456789L, "Negative timestamp set via reflection"));
    }

    private static Stream<Arguments> timestampEdgeCasesProvider() {
        return Stream.of(// Long.MAX_VALUE
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, Long.MAX_VALUE), Long.MAX_VALUE, "Timestamp set to Long.MAX_VALUE"), // Long.MIN_VALUE
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, Long.MIN_VALUE), Long.MIN_VALUE, "Timestamp set to Long.MIN_VALUE"), // Explicit zero
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, 0L), 0L, "Explicitly set timestamp to 0"), // Repeated calls must return the same positive epoch value
        arguments((Consumer<InfoStatus>) s -> setTimestamp(s, 1622547800000L), 1622547800000L, "Repeated getTimestamp calls return identical value"), // Adding a child must not alter the timestamp
        arguments((Consumer<InfoStatus>) s -> {
            setTimestamp(s, 1622547800000L);
            s.add(new InfoStatus("child", s));
        }, 1622547800000L, "Timestamp unchanged after adding a child status"));
    }

    @Test
    @DisplayName("Timestamp is set during construction and lies within creation window")
    void timestampIsSetWithinCreationWindow() {
        long afterCreation = System.currentTimeMillis();
        long ts = status.getTimestamp();
        // The timestamp must be between the two captured instants.
        assertTrue(ts >= beforeCreation && ts <= afterCreation, () -> "Timestamp (" + ts + ") not within expected range [" + beforeCreation + ", " + afterCreation + "]");
    }

    @Test
    @DisplayName("Subsequent calls to getTimestamp return the same value")
    void timestampIsStable() {
        long first = status.getTimestamp();
        long second = status.getTimestamp();
        long third = status.getTimestamp();
        assertEquals(first, second, "Timestamp changed between calls");
        assertEquals(second, third, "Timestamp changed between calls");
    }

    @Test
    @DisplayName("Each instance receives its own timestamp")
    void eachInstanceHasOwnTimestamp() throws InterruptedException {
        // Create a second instance after a short pause.
        Thread.sleep(5);
        InfoStatus secondStatus = new InfoStatus("second", this);
        long ts1 = status.getTimestamp();
        long ts2 = secondStatus.getTimestamp();
        assertNotEquals(ts1, ts2, "Two different instances should not share the same timestamp");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timestampRetrievalProvider")
    @DisplayName("Timestamp Retrieval group")
    void timestampRetrievalTests(Consumer<InfoStatus> preparer, long expected, String description) {
        // Arrange – create a fresh instance and apply the preparer.
        InfoStatus s = new InfoStatus("msg", this);
        preparer.accept(s);
        // Act – retrieve the timestamp.
        long actual = s.getTimestamp();
        // Assert – the value must match the expected one.
        assertEquals(expected, actual, () -> "Failed case: " + description + " – expected " + expected + " but got " + actual);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("timestampEdgeCasesProvider")
    @DisplayName("Timestamp Edge Cases group")
    void timestampEdgeCasesTests(Consumer<InfoStatus> preparer, long expected, String description) {
        // Arrange – fresh instance and preparation.
        InfoStatus s = new InfoStatus("edge", this);
        preparer.accept(s);
        // Act – retrieve the timestamp twice to also verify stability.
        long first = s.getTimestamp();
        long second = s.getTimestamp();
        // Assert – both calls must return the same expected value.
        assertEquals(expected, first, () -> "First call failed for case: " + description);
        assertEquals(expected, second, () -> "Second call failed for case: " + description);
    }
}
