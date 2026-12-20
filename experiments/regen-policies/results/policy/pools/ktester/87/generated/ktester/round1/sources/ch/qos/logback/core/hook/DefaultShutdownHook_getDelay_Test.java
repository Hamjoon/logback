package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefaultShutdownHook_getDelay_Test {

    private DefaultShutdownHook shutdownHook;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        shutdownHook = new DefaultShutdownHook();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference; helps GC in larger test suites.
        shutdownHook = null;
    }

    /**
     * Supplies a stream of Duration instances for the parameterized test above.
     */
    private static Stream<Duration> delayProvider() {
        return Stream.of(// explicit zero
        Duration.buildByMilliseconds(0), // typical positive
        Duration.buildByMilliseconds(500), // negative value
        Duration.buildByMilliseconds(-250), // large but not max
        Duration.buildByMilliseconds(1_000_000), // max int
        Duration.buildByMilliseconds(Integer.MAX_VALUE));
    }

    @Test
    @DisplayName("getDelay() should return the default delay when no delay is set")
    void shouldReturnDefaultDelay() {
        // given – a freshly constructed DefaultShutdownHook (handled in @BeforeEach)
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertNotNull(actualDelay, "Delay should never be null");
        assertEquals(DefaultShutdownHook.DEFAULT_DELAY, actualDelay, "Delay should be the DEFAULT_DELAY constant when not configured");
    }

    @Test
    @DisplayName("getDelay() should reflect a delay set via setDelay()")
    void shouldReturnConfiguredDelay() {
        // given
        Duration customDelay = Duration.buildByMilliseconds(1500);
        shutdownHook.setDelay(customDelay);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertNotNull(actualDelay, "Delay should never be null after setting a value");
        assertEquals(customDelay, actualDelay, "Delay should match the value supplied to setDelay()");
    }

    @Test
    @DisplayName("getDelay() should return null after setDelay(null)")
    void shouldReturnNullWhenDelayIsSetToNull() {
        // given
        shutdownHook.setDelay(null);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertNull(actualDelay, "Delay should be null after explicitly setting it to null");
    }

    @Test
    @DisplayName("getDelay() should return the last value after multiple updates")
    void shouldReturnLastDelayAfterMultipleUpdates() {
        // given
        Duration first = Duration.buildByMilliseconds(200);
        Duration second = Duration.buildByMilliseconds(400);
        shutdownHook.setDelay(first);
        // overwrite
        shutdownHook.setDelay(second);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(second, actualDelay, "The getter must return the most recent delay value (400 ms)");
    }

    @Test
    @DisplayName("getDelay() should return the exact same Duration instance that was set")
    void shouldPreserveReferenceEquality() {
        // given
        Duration d = Duration.buildByMilliseconds(123);
        shutdownHook.setDelay(d);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertSame(d, actualDelay, "Getter should return the same object reference that was supplied to setDelay()");
    }

    @Test
    @DisplayName("Explicit zero delay set via setDelay should be returned correctly")
    void shouldReturnExplicitZeroDelay() {
        // given
        Duration zero = Duration.buildByMilliseconds(0);
        shutdownHook.setDelay(zero);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(zero, actualDelay, "Explicitly set zero delay must be returned unchanged");
    }

    @Test
    @DisplayName("Negative delay values should be stored and returned unchanged")
    void shouldHandleNegativeDelay() {
        // given
        Duration negative = Duration.buildByMilliseconds(-100);
        shutdownHook.setDelay(negative);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(negative, actualDelay, "Negative delay should be stored and returned without modification");
    }

    @Test
    @DisplayName("Very large delay values (Integer.MAX_VALUE) should be handled correctly")
    void shouldHandleLargeDelay() {
        // given
        Duration large = Duration.buildByMilliseconds(Integer.MAX_VALUE);
        shutdownHook.setDelay(large);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(large, actualDelay, "Large delay value should be stored and returned accurately");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] setDelay({0}) → getDelay() == {0}")
    @MethodSource("delayProvider")
    @DisplayName("Parameterized test for various delay values")
    void parameterizedDelayTest(Duration inputDelay) {
        // given
        shutdownHook.setDelay(inputDelay);
        // when
        Duration actualDelay = shutdownHook.getDelay();
        // then
        assertEquals(inputDelay, actualDelay, "Getter should return exactly the Duration that was set");
    }
}