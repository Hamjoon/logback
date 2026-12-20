package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ContextBase_getBirthTime_Test {

    private ContextBase context;

    /**
     * Simple holder class used by the parameterised test above.
     */
    private static class ArgumentsHolder {

        final long delayMs;

        final boolean tolerantEquality;

        ArgumentsHolder(long delayMs, boolean tolerantEquality) {
            this.delayMs = delayMs;
            this.tolerantEquality = tolerantEquality;
        }

        @Override
        public String toString() {
            return "delayMs=" + delayMs + ", tolerantEquality=" + tolerantEquality;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that calls initCollisionMaps().
        // No external dependencies are required for this test.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        context = null;
    }

    /**
     * Helper method to create two {@link ContextBase} instances with an optional
     * delay between their constructions.
     *
     * @param delayMs delay in milliseconds; zero means back‑to‑back construction.
     * @return an array where index 0 is the first instance and index 1 is the second.
     */
    private static ContextBase[] createTwoInstances(long delayMs) throws InterruptedException {
        ContextBase first = new ContextBase();
        if (delayMs > 0) {
            Thread.sleep(delayMs);
        }
        ContextBase second = new ContextBase();
        return new ContextBase[] { first, second };
    }

    /**
     * Parameter source for {@link #testGetBirthTime_MultipleInstancesIndependence}.
     */
    private static Stream<ArgumentsHolder> multipleInstancesProvider() {
        return Stream.of(// With a measurable gap – expect distinct timestamps.
        new ArgumentsHolder(5L, false), // Back‑to‑back – timestamps may be equal or differ by ≤1 ms.
        new ArgumentsHolder(0L, true));
    }

    /**
     * Utility method that force‑sets the private {@code birthTime} field of a
     * {@link ContextBase} instance via reflection.
     *
     * @param target the instance whose field should be modified
     * @param value  the new timestamp value
     */
    private static void setBirthTimeViaReflection(ContextBase target, long value) throws Exception {
        Field field = ContextBase.class.getDeclaredField("birthTime");
        field.setAccessible(true);
        field.setLong(target, value);
    }

    /**
     * Verify that the birth time reported by the context is close to the time
     * when the instance was created. A tolerance of 1 second is generous enough
     * to avoid flaky failures on heavily loaded CI agents.
     */
    @Test
    void birthTimeIsInitializedToCurrentTime() {
        long now = System.currentTimeMillis();
        long birthTime = context.getBirthTime();
        // The birth time should be within 1 000 ms of the current time.
        assertTrue(Math.abs(now - birthTime) <= 1000, () -> "birthTime (" + birthTime + ") should be within 1 s of now (" + now + ")");
    }

    /**
     * Ensure that subsequent calls to {@code getBirthTime()} return the same
     * value, i.e. the timestamp is immutable after construction.
     */
    @Test
    void birthTimeIsImmutable() throws InterruptedException {
        long first = context.getBirthTime();
        // Wait a short period to guarantee that the system clock advances.
        Thread.sleep(200);
        long second = context.getBirthTime();
        assertEquals(first, second, () -> "birthTime should remain constant; first=" + first + ", second=" + second);
    }

    /**
     * {@code testGetBirthTime_InitialValue}
     *
     * When a {@link ContextBase} instance is created, {@code getBirthTime()}
     * should return the timestamp captured at construction, which must be
     * between the time just before the constructor runs and the time
     * immediately after it returns.
     */
    @Test
    void testGetBirthTime_InitialValue() {
        long timeBefore = System.currentTimeMillis();
        // construct after we captured the lower bound
        ContextBase local = new ContextBase();
        long timeAfter = System.currentTimeMillis();
        long birthTime = local.getBirthTime();
        assertTrue(birthTime >= timeBefore && birthTime <= timeAfter, () -> "birthTime (" + birthTime + ") should be between construction bounds [" + timeBefore + ", " + timeAfter + "]");
    }

    /**
     * {@code testGetBirthTime_ImmutableAfterDelay}
     *
     * Capture the value returned by {@code getBirthTime()}, wait a short period
     * (e.g., 10 ms), call {@code getBirthTime()} again and verify that the value
     * has not changed.
     */
    @Test
    void testGetBirthTime_ImmutableAfterDelay() throws InterruptedException {
        long beforeDelay = context.getBirthTime();
        Thread.sleep(10);
        long afterDelay = context.getBirthTime();
        assertEquals(beforeDelay, afterDelay, () -> "birthTime should be immutable; before=" + beforeDelay + ", after=" + afterDelay);
    }

    /**
     * {@code testGetBirthTime_MultipleInstancesIndependence}
     *
     * Two sub‑cases:
     * <ul>
     *   <li>With a small artificial delay (e.g., 5 ms) the two instances should have
     *       different {@code birthTime}s.</li>
     *   <li>Without any intentional delay the timestamps are expected to be equal
     *       or differ by at most 1 ms.</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} – delay={0}ms, tolerantEquality={1}")
    @MethodSource("multipleInstancesProvider")
    void testGetBirthTime_MultipleInstancesIndependence(ArgumentsHolder holder) throws Exception {
        ContextBase[] pair = createTwoInstances(holder.delayMs);
        long t1 = pair[0].getBirthTime();
        long t2 = pair[1].getBirthTime();
        if (holder.tolerantEquality) {
            // Allow a 1 ms tolerance for back‑to‑back constructions.
            assertTrue(Math.abs(t1 - t2) <= 1, () -> "Birth times should be equal or within 1 ms (t1=" + t1 + ", t2=" + t2 + ")");
        } else {
            assertNotEquals(t1, t2, () -> "Birth times should differ when a delay is introduced (t1=" + t1 + ", t2=" + t2 + ")");
        }
    }

    /**
     * {@code testGetBirthTime_ReflectionSetPositive}
     *
     * Use reflection to set the private {@code birthTime} field to a known
     * positive constant (123456789L) and verify that {@code getBirthTime()}
     * returns exactly that constant.
     */
    @Test
    void testGetBirthTime_ReflectionSetPositive() throws Exception {
        setBirthTimeViaReflection(context, 123456789L);
        assertEquals(123456789L, context.getBirthTime(), "Getter should return the value set via reflection (positive constant).");
    }

    /**
     * {@code testGetBirthTime_ReflectionSetNegative}
     *
     * Use reflection to assign a negative value (-1L) to the private
     * {@code birthTime} field and confirm that {@code getBirthTime()} returns -1L.
     */
    @Test
    void testGetBirthTime_ReflectionSetNegative() throws Exception {
        setBirthTimeViaReflection(context, -1L);
        assertEquals(-1L, context.getBirthTime(), "Getter should return the value set via reflection (negative constant).");
    }
}