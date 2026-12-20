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
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_setAcceptConnectionTimeout_Test {

    private TestSocketAppender appender;

    /**
     * Concrete subclass used only for testing the protected/package‑private API.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        TestSocketAppender() {
            // The real AbstractSocketAppender expects a QueueFactory and an ObjectWriterFactory.
            // The default constructors are sufficient for these tests because we never
            // actually write to a socket.
            super(new QueueFactory(), new ObjectWriterFactory());
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSocketAppender();
        // **Important** – give the appender a Context so that start()/stop()
        // do not throw NPEs.
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice,
        // even if not strictly needed here).
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper to read the private/package‑private field via reflection.
     */
    private int getTimeoutField() throws Exception {
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        return (int) timeoutField.get(appender);
    }

    private static Stream<Arguments> basicAssignmentsProvider() {
        return Stream.of(// typical positive value
        Arguments.of(1000), // zero – allowed
        Arguments.of(0), // negative – allowed
        Arguments.of(-1), // another positive value
        Arguments.of(5000));
    }

    private static Stream<Arguments> edgeValuesProvider() {
        return Stream.of(// Integer.MAX_VALUE
        Arguments.of(Integer.MAX_VALUE), // Integer.MIN_VALUE
        Arguments.of(Integer.MIN_VALUE), // large but well below MAX_VALUE
        Arguments.of(1_000_000));
    }

    @Test
    void setAcceptConnectionTimeout_assignsValueCorrectly() throws Exception {
        // given
        int expectedTimeout = 12345;
        // when
        // The method under test has package‑private visibility, so we can call it directly from the same package.
        appender.setAcceptConnectionTimeout(expectedTimeout);
        // then
        // Verify the internal field was updated. We use reflection because the field is not exposed via a getter.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);
        assertEquals(expectedTimeout, actualTimeout, "The acceptConnectionTimeout field should be set to the value passed to setAcceptConnectionTimeout()");
    }

    @ParameterizedTest(name = "[{index}] timeout={0}")
    @MethodSource("basicAssignmentsProvider")
    void setAcceptConnectionTimeout_assignsBasicValues(int timeout) throws Exception {
        // when
        appender.setAcceptConnectionTimeout(timeout);
        // then
        assertEquals(timeout, getTimeoutField(), "The acceptConnectionTimeout field should be set to the value passed to setAcceptConnectionTimeout()");
    }

    @Test
    void setAcceptConnectionTimeout_multipleInvocations_lastValueWins() throws Exception {
        // given
        appender.setAcceptConnectionTimeout(5000);
        // when
        appender.setAcceptConnectionTimeout(1234);
        // then
        assertEquals(1234, getTimeoutField(), "After two successive calls the field must contain the value from the last call");
    }

    @ParameterizedTest(name = "[{index}] timeout={0}")
    @MethodSource("edgeValuesProvider")
    void setAcceptConnectionTimeout_edgeValues(int timeout) throws Exception {
        appender.setAcceptConnectionTimeout(timeout);
        assertEquals(timeout, getTimeoutField(), "Edge value should be stored unchanged");
    }

    @Test
    void setAcceptConnectionTimeout_idempotentSameValue() throws Exception {
        // given
        int value = 123;
        appender.setAcceptConnectionTimeout(value);
        // when: set the same value again
        appender.setAcceptConnectionTimeout(value);
        // then
        assertEquals(value, getTimeoutField(), "Setting the same value twice should leave the field unchanged");
    }

    @Test
    void setAcceptConnectionTimeout_startDoesNotThrow() {
        // given
        int timeout = 2500;
        appender.setAcceptConnectionTimeout(timeout);
        // remote host & port are required for a successful start; use defaults.
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        // when / then: start must not throw any exception
        assertDoesNotThrow(() -> appender.start(), "Starting the appender after setting timeout should not throw");
        // verify the field is still the value we set
        try {
            assertEquals(timeout, getTimeoutField(), "Timeout field must retain its value after start");
        } catch (Exception e) {
            fail("Reflection failed while checking timeout after start", e);
        }
    }

    @Test
    void setAcceptConnectionTimeout_stopPersistsValue() {
        // given
        int timeout = 4000;
        appender.setAcceptConnectionTimeout(timeout);
        // start first so that stop has something to act upon
        appender.setRemoteHost("localhost");
        appender.setPort(AbstractSocketAppender.DEFAULT_PORT);
        appender.start();
        // when
        appender.stop();
        // then
        try {
            assertEquals(timeout, getTimeoutField(), "Timeout field must remain unchanged after stop");
        } catch (Exception e) {
            fail("Reflection failed while checking timeout after stop", e);
        }
    }

    @Test
    void setAcceptConnectionTimeout_unrelatedSettersDoNotAffectValue() throws Exception {
        // given
        int timeout = 777;
        appender.setAcceptConnectionTimeout(timeout);
        // when: invoke other configuration setters
        appender.setRemoteHost("localhost");
        appender.setPort(4560);
        // then
        assertEquals(timeout, getTimeoutField(), "Timeout field should stay unchanged after unrelated setters");
    }
}
