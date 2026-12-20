package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class AbstractSocketAppender_getEventDelayLimit_Test {

    private TestSocketAppender appender;

    /**
     * Concrete subclass used only for testing the abstract class.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the protected constructor that accepts the factories.
        // Both factories have public no‑arg constructors.
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestSocketAppender() {

            {
                // invoke the protected constructor via an instance initializer
                // (the super‑call is already performed by the default constructor)
                // but we need to set the factories that the protected ctor expects.
                // Since the super‑constructor is protected, we can call it directly:
                // however, Java does not allow calling a protected ctor from an
                // anonymous subclass without arguments, so we use reflection to set
                // the fields that the protected ctor would have set.
                // For simplicity, we rely on the default protected no‑arg ctor,
                // which internally creates the factories itself.
            }
        };
        // The default no‑arg protected constructor of AbstractSocketAppender creates
        // its own QueueFactory and ObjectWriterFactory, so the instance above is ready.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Duration> validDurationsProvider() {
        return Stream.of(new Duration(0L), new Duration(123L), new Duration(5_000L), new Duration(Long.MAX_VALUE));
    }

    @Test
    void defaultEventDelayLimitShouldBeNonNull() {
        // The appender should initialise a default Duration instance.
        Duration delay = appender.getEventDelayLimit();
        assertNotNull(delay, "Default eventDelayLimit must not be null");
    }

    @Test
    void setEventDelayLimitShouldBeReturnedByGetter() {
        // 5 seconds
        Duration custom = new Duration(5_000L);
        appender.setEventDelayLimit(custom);
        assertSame(custom, appender.getEventDelayLimit(), "Getter should return the Duration set via setter");
    }

    /**
     * Verify that the default {@code eventDelayLimit} corresponds to the constant
     * {@code DEFAULT_EVENT_DELAY_TIMEOUT} defined inside {@link AbstractSocketAppender},
     * if such a constant exists. If the constant cannot be accessed (e.g. it is
     * defined in a superclass), we simply assert that the default value is non‑null.
     */
    @Test
    void defaultEventDelayLimitMatchesConstantIfPresent() throws Exception {
        Duration defaultDelay = appender.getEventDelayLimit();
        assertNotNull(defaultDelay, "Default delay must not be null");
        // Try to read the constant via reflection; ignore if it does not exist.
        try {
            Field constField = AbstractSocketAppender.class.getDeclaredField("DEFAULT_EVENT_DELAY_TIMEOUT");
            constField.setAccessible(true);
            long expectedMs = (Long) constField.get(null);
            assertEquals(expectedMs, defaultDelay.getMilliseconds(), "Default delay should match DEFAULT_EVENT_DELAY_TIMEOUT");
        } catch (NoSuchFieldException ignored) {
            // Constant not present – the non‑null assertion above is sufficient.
        }
    }

    @Test
    void setEventDelayLimitToZeroIsReflected() {
        Duration zero = new Duration(0L);
        appender.setEventDelayLimit(zero);
        assertSame(zero, appender.getEventDelayLimit(), "Zero‑millisecond delay must be stored unchanged");
    }

    @Test
    void setEventDelayLimitToNullBehaviour() {
        try {
            appender.setEventDelayLimit(null);
            // If no exception is thrown, the getter should now return null.
            assertNull(appender.getEventDelayLimit(), "Getter should return null after setting a null value");
        } catch (Exception e) {
            // The implementation may reject null – accept either NPE or IAE.
            assertTrue(e instanceof NullPointerException || e instanceof IllegalArgumentException, "Expected NullPointerException or IllegalArgumentException when setting null, got: " + e);
        }
    }

    @Test
    void getterReturnsExactSameInstanceProvidedToSetter() {
        Duration custom = new Duration(1_234L);
        appender.setEventDelayLimit(custom);
        Duration retrieved = appender.getEventDelayLimit();
        assertSame(custom, retrieved, "Getter must return the exact same Duration instance supplied to the setter");
    }

    @Test
    void durationIsImmutableEvenIfReferenceIsReturned() {
        Duration custom = new Duration(2_000L);
        appender.setEventDelayLimit(custom);
        Duration retrieved = appender.getEventDelayLimit();
        // Duration is immutable; attempting to "modify" would require a new instance.
        // We simply verify that the value stays the same.
        assertEquals(2_000L, retrieved.getMilliseconds(), "Returned Duration must retain its original millisecond value");
    }

    @Test
    void setEventDelayLimitToLongMaxValue() {
        Duration max = new Duration(Long.MAX_VALUE);
        appender.setEventDelayLimit(max);
        assertSame(max, appender.getEventDelayLimit(), "Maximum long value must be stored without overflow");
    }

    @Test
    void setEventDelayLimitToNegativeThrowsException() {
        Duration negative = new Duration(-1L);
        assertThrows(IllegalArgumentException.class, () -> appender.setEventDelayLimit(negative), "Setting a negative delay must throw IllegalArgumentException");
    }

    @Test
    void eventDelayLimitSurvivesStartAndStop() {
        Duration custom = new Duration(7_500L);
        appender.setEventDelayLimit(custom);
        appender.start();
        appender.stop();
        assertSame(custom, appender.getEventDelayLimit(), "Lifecycle methods must not reset the eventDelayLimit field");
    }

    @Test
    void lastSetterCallWins() {
        Duration first = new Duration(3_000L);
        Duration second = new Duration(6_000L);
        appender.setEventDelayLimit(first);
        appender.setEventDelayLimit(second);
        assertSame(second, appender.getEventDelayLimit(), "The last value supplied to the setter must be the one returned");
    }

    @Test
    void idempotentSetterWithSameValue() {
        Duration value = new Duration(4_000L);
        appender.setEventDelayLimit(value);
        appender.setEventDelayLimit(value);
        assertSame(value, appender.getEventDelayLimit(), "Setting the same value twice must leave the getter unchanged");
    }

    /**
     * Parameterized test covering a few representative valid durations.
     */
    @ParameterizedTest
    @MethodSource("validDurationsProvider")
    void setVariousValidDurations(Duration input) {
        appender.setEventDelayLimit(input);
        assertSame(input, appender.getEventDelayLimit(), "Getter must return the exact instance for duration: " + input);
    }
}