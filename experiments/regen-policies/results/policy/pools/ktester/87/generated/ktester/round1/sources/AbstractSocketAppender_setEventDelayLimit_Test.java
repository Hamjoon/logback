package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Unit tests for {@link AbstractSocketAppender#setEventDelayLimit(Duration)}.
 */
@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setEventDelayLimit_Test {

    private AbstractSocketAppender<Object> appender;

    @Mock
    private PreSerializationTransformer<Object> mockPst;

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the protected {@code setEventDelayLimit} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private PreSerializationTransformer<Object> pst;

        void setPst(PreSerializationTransformer<Object> pst) {
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing needed for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class.
        appender = new TestSocketAppender();
        // Inject the mocked PST so that the abstract method getPST() can return it.
        ((TestSocketAppender) appender).setPst(mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideDurationsForSetEventDelayLimit() {
        return Stream.of(
                Arguments.of(new Duration(5_000L), new Duration(5_000L),
                        "valid non‑null Duration (5 000 ms)"),
                Arguments.of(null, null,
                        "null Duration should be stored as null"),
                Arguments.of(new Duration(0L), new Duration(0L),
                        "zero Duration should be accepted"),
                Arguments.of(new Duration(-5_000L), new Duration(-5_000L),
                        "negative Duration should be stored unchanged"),
                Arguments.of(new Duration(315_360_000_000L), new Duration(315_360_000_000L),
                        "very large Duration (10 years) should be stored without overflow")
        );
    }

    @Test
    void setEventDelayLimit_assignsProvidedDuration() {
        // given
        Duration limit = new Duration(5_000L);
        // when
        appender.setEventDelayLimit(limit);
        // then
        assertSame(limit, appender.getEventDelayLimit(),
                "The eventDelayLimit should be the same instance that was set");
    }

    @ParameterizedTest(name = "{index} => duration={0}, description={2}")
    @MethodSource("provideDurationsForSetEventDelayLimit")
    void setEventDelayLimit_variousValues(Duration input, Duration expected, String description) {
        // when
        appender.setEventDelayLimit(input);
        // then
        assertSame(expected, appender.getEventDelayLimit(),
                "Getter should return the exact same Duration instance that was set. " + description);
    }

    @Test
    void setEventDelayLimit_multipleSuccessiveCalls_lastOneWins() {
        Duration first = new Duration(2_000L);
        appender.setEventDelayLimit(first);

        Duration second = new Duration(10_000L);
        appender.setEventDelayLimit(second);

        assertSame(second, appender.getEventDelayLimit(),
                "The last set Duration (10 seconds) should be returned");
    }

    @Test
    void setEventDelayLimit_idempotentSameInstance_noChange() {
        Duration same = new Duration(1_500L);
        appender.setEventDelayLimit(same);
        // identical instance
        appender.setEventDelayLimit(same);
        assertSame(same, appender.getEventDelayLimit(),
                "Calling setEventDelayLimit twice with the same instance should leave the stored value unchanged");
    }

    @Test
    void setEventDelayLimit_afterStart_isEffective() {
        appender.start();
        Duration afterStart = new Duration(2_500L);
        appender.setEventDelayLimit(afterStart);
        assertSame(afterStart, appender.getEventDelayLimit(),
                "Setter should work after start() has been called");
    }

    @Test
    void setEventDelayLimit_afterStop_isEffective() {
        appender.stop();
        Duration afterStop = new Duration(3_000L);
        appender.setEventDelayLimit(afterStop);
        assertSame(afterStop, appender.getEventDelayLimit(),
                "Setter should work after stop() has been called");
    }
}