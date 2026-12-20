package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getTimestamp_Test {

    /**
     * Supplies a range of possible {@code origin} values, including {@code null},
     * a plain object, and a mock.
     *
     * @return a stream of origin objects
     */
    static Stream<Object> originProvider() {
        return Stream.of(null, new Object(), // Using a simple mock to demonstrate interaction with Mockito,
        // even though the mock is not used by StatusBase.
        org.mockito.Mockito.mock(Object.class));
    }

    /**
     * Verifies that the timestamp is set during construction and lies between
     * the moments captured before and after the object creation.
     */
    @Test
    void timestampIsSetOnConstruction() {
        // Capture time just before construction.
        long before = System.currentTimeMillis();
        // Create a concrete StatusBase instance.
        InfoStatus status = new InfoStatus("test message", this);
        // Capture time just after construction.
        long after = System.currentTimeMillis();
        long ts = status.getTimestamp();
        assertTrue(ts >= before, "Timestamp should be greater than or equal to the time before construction");
        assertTrue(ts <= after, "Timestamp should be less than or equal to the time after construction");
    }

    /**
     * Ensures that the timestamp value does not change after the object has been
     * created.
     */
    @Test
    void timestampIsImmutable() throws InterruptedException {
        InfoStatus status = new InfoStatus("immutable test", this);
        long initial = status.getTimestamp();
        // Introduce a short delay to guarantee that system time advances.
        Thread.sleep(10);
        long later = status.getTimestamp();
        assertEquals(initial, later, "Timestamp should remain unchanged after object creation");
    }

    /**
     * Checks that a subclass that does not add any extra behaviour still returns
     * a valid timestamp. This also serves as a sanity check that the abstract
     * class can be instantiated via an anonymous subclass.
     */
    @Test
    void timestampWithAnonymousSubclass() {
        long before = System.currentTimeMillis();
        // Anonymous subclass of the abstract class.
        StatusBase anonymous = new StatusBase(Status.INFO, "anon", this) {
        };
        long after = System.currentTimeMillis();
        long ts = anonymous.getTimestamp();
        assertTrue(ts >= before && ts <= after, "Timestamp of anonymous subclass should be within construction window");
    }

    /**
     * Creates two instances one after another and asserts that the second
     * instance's timestamp is greater than or equal to the first one's.
     * This confirms that timestamps are monotonic with respect to creation order.
     */
    @Test
    void timestampsAreMonotonicAcrossInstances() {
        InfoStatus first = new InfoStatus("first", this);
        // Small pause to increase the chance of a different system time.
        try {
            Thread.sleep(5);
        } catch (InterruptedException ignored) {
        }
        InfoStatus second = new InfoStatus("second", this);
        assertTrue(second.getTimestamp() >= first.getTimestamp(), "Timestamp of later instance should be >= timestamp of earlier instance");
    }

    /**
     * Parameterized test that verifies {@link StatusBase#getTimestamp()} works
     * correctly irrespective of the {@code origin} argument supplied to the
     * constructor. The timestamp itself is not dependent on the origin, but the
     * test guards against accidental coupling.
     *
     * @param origin the origin object passed to the constructor
     */
    @ParameterizedTest
    @MethodSource("originProvider")
    void timestampWithVariousOrigins(Object origin) {
        long before = System.currentTimeMillis();
        InfoStatus status = new InfoStatus("msg", origin);
        long after = System.currentTimeMillis();
        long ts = status.getTimestamp();
        assertTrue(ts >= before && ts <= after, "Timestamp should be within construction window regardless of origin");
    }
}
