package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.PreSerializationTransformer;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setAcceptConnectionTimeout_Test {

    private TestAppender appender;

    /**
     * Concrete subclass used only for testing the protected / package‑private behaviour.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        TestAppender(QueueFactory queueFactory, ObjectWriterFactory objectWriterFactory) {
            super(queueFactory, objectWriterFactory);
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
        // QueueFactory and ObjectWriterFactory have public no‑arg constructors
        QueueFactory queueFactory = new QueueFactory();
        ObjectWriterFactory writerFactory = new ObjectWriterFactory();
        appender = new TestAppender(queueFactory, writerFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leaks
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper to read the private field {@code acceptConnectionTimeout}.
     */
    private int getAcceptConnectionTimeoutViaReflection() throws Exception {
        Field field = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        field.setAccessible(true);
        return (int) field.get(appender);
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(// typical positive timeout
        Arguments.of(5000), // zero timeout (edge case)
        Arguments.of(0), // negative timeout (no validation performed)
        Arguments.of(-1), // Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE));
    }

    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE), // smallest positive non‑zero
        Arguments.of(1), // large positive value close to MAX_VALUE
        Arguments.of(2_000_000_000));
    }

    @Test
    void setAcceptConnectionTimeout_assignsValueCorrectly() throws Exception {
        // given
        // milliseconds (any positive int)
        int expectedTimeout = 7_500;
        // when
        // The method under test is package‑private; we can call it because the test class
        // resides in the same package (ch.qos.logback.core.net)
        appender.setAcceptConnectionTimeout(expectedTimeout);
        // then
        // Use reflection to read the private field “acceptConnectionTimeout”
        Field field = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        field.setAccessible(true);
        int actualTimeout = (int) field.get(appender);
        assertEquals(expectedTimeout, actualTimeout, "acceptConnectionTimeout should be set to the value passed to setAcceptConnectionTimeout");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultAcceptConnectionTimeout_isZero() throws Exception {
        // No call to setAcceptConnectionTimeout()
        int actual = getAcceptConnectionTimeoutViaReflection();
        assertEquals(0, actual, "The default value of acceptConnectionTimeout should be 0 before any setter call.");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setAcceptConnectionTimeout({0})")
    @MethodSource("basicAssignmentsProvider")
    void setAcceptConnectionTimeout_basicAssignments(int input) throws Exception {
        // when
        appender.setAcceptConnectionTimeout(input);
        // then
        int actual = getAcceptConnectionTimeoutViaReflection();
        assertEquals(input, actual, "acceptConnectionTimeout should be set to the value passed to setAcceptConnectionTimeout");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setAcceptConnectionTimeout({0})")
    @MethodSource("additionalEdgeCasesProvider")
    void setAcceptConnectionTimeout_additionalEdgeCases(int input) throws Exception {
        // when
        appender.setAcceptConnectionTimeout(input);
        // then
        int actual = getAcceptConnectionTimeoutViaReflection();
        assertEquals(input, actual, "acceptConnectionTimeout should store the supplied edge‑case value unchanged.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setAcceptConnectionTimeout_sequentialAssignments() throws Exception {
        // first assignment
        appender.setAcceptConnectionTimeout(0);
        // second assignment
        appender.setAcceptConnectionTimeout(12_345);
        int actual = getAcceptConnectionTimeoutViaReflection();
        assertEquals(12_345, actual, "The second call to setAcceptConnectionTimeout should overwrite the first value.");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void setAcceptConnectionTimeout_afterStartStopLifecycle() throws Exception {
        // start and stop the appender to simulate typical lifecycle usage
        appender.start();
        appender.stop();
        // now invoke the setter
        appender.setAcceptConnectionTimeout(5_000);
        int actual = getAcceptConnectionTimeoutViaReflection();
        assertEquals(5_000, actual, "acceptConnectionTimeout should be set correctly even after start() and stop() have been called.");
    }
}