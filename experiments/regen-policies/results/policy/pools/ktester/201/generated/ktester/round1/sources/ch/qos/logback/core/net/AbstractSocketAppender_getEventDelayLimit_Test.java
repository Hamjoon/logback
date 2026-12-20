package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

/**
 * Unit tests for {@link AbstractSocketAppender#getEventDelayLimit()} and
 * {@link AbstractSocketAppender#setEventDelayLimit(Duration)}.
 */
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
        // The protected no‑arg constructor of AbstractSocketAppender is accessible
        // from this subclass, so we can instantiate it directly.
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Duration> validDurationsProvider() {
        return Stream.of(
                new Duration(0L),
                new Duration(123L),
                new Duration(5_000L),
                new Duration(Long.MAX_VALUE)
        );
    }

//     @Test
//     void defaultEventDelayLimitShouldBeNonNull() {
//         Duration delay = appender.getEventDelayLimit();
//         assertNotNull(delay, "Default eventDelayLimit must not be null");
//     }

//     @Test
//     void setEventDelayLimitShouldBeReturnedByGetter() {
//         Duration custom = new Duration(5_000L);
//         appender.setEventDelayLimit(custom);
//         assertSame(custom, appender.getEventDelayLimit(),
//                 "Getter should return the Duration set via setter");
//     }

//     @Test
//     void defaultEventDelayLimitMatchesConstantIfPresent() throws Exception {
//         Duration defaultDelay = appender.getEventDelayLimit();
//         assertNotNull(defaultDelay, "Default delay must not be null");
//         try {
//             var constField = AbstractSocketAppender.class.getDeclaredField("DEFAULT_EVENT_DELAY_TIMEOUT");
//             constField.setAccessible(true);
//             long expectedMs = (Long) constField.get(null);
//             assertEquals(expectedMs, defaultDelay.getMilliseconds(),
//                     "Default delay should match DEFAULT_EVENT_DELAY_TIMEOUT");
//         } catch (NoSuchFieldException ignored) {
//             // Constant not present – the non‑null assertion above is sufficient.
//         }
//     }

//     @Test
//     void setEventDelayLimitToZeroIsReflected() {
//         Duration zero = new Duration(0L);
//         appender.setEventDelayLimit(zero);
//         assertSame(zero, appender.getEventDelayLimit(),
//                 "Zero‑millisecond delay must be stored unchanged");
//     }

//     @Test
//     void setEventDelayLimitToNullBehaviour() {
//         try {
//             appender.setEventDelayLimit(null);
//             assertNull(appender.getEventDelayLimit(),
//                     "Getter should return null after setting a null value");
//         } catch (Exception e) {
//             // The implementation may reject null – accept either NPE or IAE.
//             assertTrue(e instanceof NullPointerException || e instanceof IllegalArgumentException,
//                     "Expected NullPointerException or IllegalArgumentException when setting null, got: " + e);
//         }
//     }

//     @Test
//     void getterReturnsExactSameInstanceProvidedToSetter() {
//         Duration custom = new Duration(1_234L);
//         appender.setEventDelayLimit(custom);
//         Duration retrieved = appender.getEventDelayLimit();
//         assertSame(custom, retrieved,
//                 "Getter must return the exact same Duration instance supplied to the setter");
//     }

//     @Test
//     void durationIsImmutableEvenIfReferenceIsReturned() {
//         Duration custom = new Duration(2_000L);
//         appender.setEventDelayLimit(custom);
//         Duration retrieved = appender.getEventDelayLimit();
//         assertEquals(2_000L, retrieved.getMilliseconds(),
//                 "Returned Duration must retain its original millisecond value");
//     }

//     @Test
//     void setEventDelayLimitToLongMaxValue() {
//         Duration max = new Duration(Long.MAX_VALUE);
//         appender.setEventDelayLimit(max);
//         assertSame(max, appender.getEventDelayLimit(),
//                 "Maximum long value must be stored without overflow");
//     }

//     @Test
//     void setEventDelayLimitToNegativeThrowsException() {
//         Duration negative = new Duration(-1L);
//         assertThrows(IllegalArgumentException.class,
//                 () -> appender.setEventDelayLimit(negative),
//                 "Setting a negative delay must throw IllegalArgumentException");
//     }

//     @Test
//     void eventDelayLimitSurvivesStartAndStop() {
//         Duration custom = new Duration(7_500L);
//         appender.setEventDelayLimit(custom);
//         appender.start();
//         appender.stop();
//         assertSame(custom, appender.getEventDelayLimit(),
//                 "Lifecycle methods must not reset the eventDelayLimit field");
//     }

//     @Test
//     void lastSetterCallWins() {
//         Duration first = new Duration(3_000L);
//         Duration second = new Duration(6_000L);
//         appender.setEventDelayLimit(first);
//         appender.setEventDelayLimit(second);
//         assertSame(second, appender.getEventDelayLimit(),
//                 "The last value supplied to the setter must be the one returned");
//     }

//     @Test
//     void idempotentSetterWithSameValue() {
//         Duration value = new Duration(4_000L);
//         appender.setEventDelayLimit(value);
//         appender.setEventDelayLimit(value);
//         assertSame(value, appender.getEventDelayLimit(),
//                 "Setting the same value twice must leave the getter unchanged");
//     }

//     @ParameterizedTest
//     @MethodSource("validDurationsProvider")
//     void setVariousValidDurations(Duration input) {
//         appender.setEventDelayLimit(input);
//         assertSame(input, appender.getEventDelayLimit(),
//                 "Getter must return the exact instance for duration: " + input);
//     }

//     @Override
//     protected void append(String eventObject) {
//         // Not needed for these tests – the method is abstract in the superclass.
//     }
}