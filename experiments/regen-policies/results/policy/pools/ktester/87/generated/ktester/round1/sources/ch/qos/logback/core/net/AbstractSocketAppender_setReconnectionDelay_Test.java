package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setReconnectionDelay_Test {

    private AbstractSocketAppender<Object> appender;

    /**
     * Concrete implementation of the abstract class used only for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        TestSocketAppender() {
            // The real AbstractSocketAppender expects a QueueFactory and an ObjectWriterFactory.
            // Using the actual implementations keeps the test close to production code.
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No post‑processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new TestSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        appender = null;
    }

    private static Stream<Arguments> typicalValuesProvider() {
        return Stream.of(// 5 seconds
        Arguments.of(new Duration(5_000L)), // 30 seconds
        Arguments.of(new Duration(30_000L)), // 1 minute
        Arguments.of(new Duration(60_000L)));
    }

    private static Stream<Arguments> edgeCaseValuesProvider() {
        return Stream.of(// zero is allowed
        Arguments.of(new Duration(0L)), // extremely large value
        Arguments.of(new Duration(Long.MAX_VALUE)), // explicit null
        Arguments.of((Duration) null));
    }

    @Test
    void setReconnectionDelay_assignsProvidedDuration() {
        // given
        Duration expectedDelay = new Duration(12_345L);
        // when
        appender.setReconnectionDelay(expectedDelay);
        // then
        assertSame(expectedDelay, appender.getReconnectionDelay(), "The reconnection delay should be the same instance that was set");
    }

    @Test
    void getReconnectionDelay_returnsNullBeforeSetting() {
        // then
        assertNull(appender.getReconnectionDelay(), "Before any call to setReconnectionDelay the value should be null");
    }

    @ParameterizedTest(name = "[{index}] delay = {0}")
    @MethodSource("typicalValuesProvider")
    void setReconnectionDelay_typicalPositiveValues(Duration delay) {
        // when
        appender.setReconnectionDelay(delay);
        // then
        assertSame(delay, appender.getReconnectionDelay(), "Getter must return the exact Duration instance that was set");
    }

    @ParameterizedTest(name = "[{index}] delay = {0}")
    @MethodSource("edgeCaseValuesProvider")
    void setReconnectionDelay_edgeCaseValues(Duration delay) {
        // when
        appender.setReconnectionDelay(delay);
        // then
        assertSame(delay, appender.getReconnectionDelay(), "Edge‑case Duration should be stored unchanged");
    }

    @Test
    void setReconnectionDelay_beforeStart_isPreservedAfterStart() {
        // given
        // 10 seconds
        Duration delay = new Duration(10_000L);
        appender.setReconnectionDelay(delay);
        // when – start the appender (any exception is considered a test failure)
        assertDoesNotThrow(() -> appender.start(), "Starting the appender should not throw for the purpose of this unit test");
        // then
        assertSame(delay, appender.getReconnectionDelay(), "Value set before start must survive the start() call");
    }

    @Test
    void setReconnectionDelay_afterStart_overwritesPreviousValue() {
        // given – start first with an initial delay
        // 5 seconds
        Duration initial = new Duration(5_000L);
        appender.setReconnectionDelay(initial);
        assertDoesNotThrow(() -> appender.start());
        // when – set a new value after the appender has been started
        // 20 seconds
        Duration newDelay = new Duration(20_000L);
        appender.setReconnectionDelay(newDelay);
        // then
        assertSame(newDelay, appender.getReconnectionDelay(), "Setter called after start must overwrite the previous value");
    }
}
