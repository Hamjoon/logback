package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.Serializable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PreSerializationTransformer;
// <-- added
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setAcceptConnectionTimeout_Test {

    /**
     * Concrete test appender used for exercising the abstract base class.
     */
    private TestAppender appender;

    /**
     * Simple concrete implementation {@link AbstractSocketAppender}.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender() {
            // uses the default QueueFactory/ObjectWriterFactory
            super();
        }

        /**
         * Expose the timeout for verification – the field {@code acceptConnectionTimeout}
         * is private in {@link AbstractSocketAppender}, therefore we read it via reflection.
         *
         * @return the current value of {@code acceptConnectionTimeout}
         */
        int getAcceptConnectionTimeout() {
            try {
                Field f = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
                f.setAccessible(true);
                return f.getInt(this);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Unable to access acceptConnectionTimeout field", e);
            }
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // No transformation needed for the test
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // The appender does not need to be started for this particular test
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test
        if (appender != null) {
            appender.stop();
            appender = null;
        }
    }

    /**
     * Provides the collection of timeout values extracted from the JSON test
     * cases. Each value is wrapped in an {@link Arguments} instance.
     *
     * @return a stream of {@link Arguments} containing the timeout values
     */
    private static Stream<Arguments> acceptTimeoutProvider() {
        return Stream.of(// default/neutral value
        Arguments.of(0), // typical positive timeout
        Arguments.of(5000), // negative value (no validation)
        Arguments.of(-1), // upper‑bound int
        Arguments.of(Integer.MAX_VALUE), // lower‑bound int
        Arguments.of(Integer.MIN_VALUE), // smallest positive non‑zero
        Arguments.of(1), // another negative value
        Arguments.of(-2), // typical small timeout
        Arguments.of(123), // large but not maximal
        Arguments.of(999_999), // one less than max
        Arguments.of(Integer.MAX_VALUE - 1), // one greater than min
        Arguments.of(Integer.MIN_VALUE + 1), // used in overwrite scenario (also covered here)
        Arguments.of(200));
    }

    @Test
    void setAcceptConnectionTimeout_updatesInternalField() {
        // given
        // arbitrary non‑default value
        int timeout = 7_500;
        // when
        appender.setAcceptConnectionTimeout(timeout);
        // then
        assertEquals(timeout, appender.getAcceptConnectionTimeout(), "The acceptConnectionTimeout field should be updated by setAcceptConnectionTimeout");
    }

    /**
     * Verifies that a subsequent call to {@code setAcceptConnectionTimeout}
     * overwrites the previously stored value.
     */
    @Test
    void setAcceptConnectionTimeout_overwritesPreviousValue() {
        // given: set an initial value
        appender.setAcceptConnectionTimeout(100);
        // when: set a new value
        appender.setAcceptConnectionTimeout(200);
        // then: the field reflects the latest value
        assertEquals(200, appender.getAcceptConnectionTimeout(), "A later invocation of setAcceptConnectionTimeout should overwrite the previous value");
    }
}
