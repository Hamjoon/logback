package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSMTPPort_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass that provides no‑op implementations for the abstract methods.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies all test scenarios for {@link SMTPAppenderBase#getSMTPPort()}.
     *
     * Each {@link Arguments} consists of:
     *   1. A human‑readable description (used as the test name).
     *   2. A {@link Consumer} that mutates the freshly created appender.
     *   3. The expected integer result from {@code getSMTPPort()}.
     */
    private static Stream<Arguments> provideGetSMTPPortScenarios() {
        return Stream.of(// Default value – no setter invoked
        arguments("When no SMTP port has been configured, the default value returned by getSMTPPort() should be 0", (Consumer<TestSMTPAppender>) app -> {
        }, /* no configuration */
        0), // Simple positive values
        arguments("After invoking setSMTPPort(25) on the appender, getSMTPPort() must return 25", (Consumer<TestSMTPAppender>) app -> app.setSMTPPort(25), 25), arguments("After invoking setSmtpPort(587) on the appender, getSMTPPort() must return 587", (Consumer<TestSMTPAppender>) app -> app.setSmtpPort(587), 587), // Order‑dependent cases (last call wins)
        arguments("setSMTPPort(25) followed by setSmtpPort(587) should make getSMTPPort() return 587", (Consumer<TestSMTPAppender>) app -> {
            app.setSMTPPort(25);
            app.setSmtpPort(587);
        }, 587), arguments("setSmtpPort(587) followed by setSMTPPort(25) should make getSMTPPort() return 25", (Consumer<TestSMTPAppender>) app -> {
            app.setSmtpPort(587);
            app.setSMTPPort(25);
        }, 25), // Negative value – no validation performed
        arguments("Setting a negative port with setSMTPPort(-1) should be reflected unchanged by getSMTPPort()", (Consumer<TestSMTPAppender>) app -> app.setSMTPPort(-1), -1), // Explicit zero values
        arguments("Explicitly set the SMTP port to 0 using setSMTPPort(0); getSMTPPort() should return 0", (Consumer<TestSMTPAppender>) app -> app.setSMTPPort(0), 0), arguments("Explicitly set the SMTP port to 0 using setSmtpPort(0); getSMTPPort() should return 0", (Consumer<TestSMTPAppender>) app -> app.setSmtpPort(0), 0), // Integer.MAX_VALUE
        arguments("Set the SMTP port to Integer.MAX_VALUE via setSMTPPort(Integer.MAX_VALUE); getSMTPPort() must return Integer.MAX_VALUE", (Consumer<TestSMTPAppender>) app -> app.setSMTPPort(Integer.MAX_VALUE), Integer.MAX_VALUE), arguments("Set the SMTP port to Integer.MAX_VALUE via setSmtpPort(Integer.MAX_VALUE); getSMTPPort() must return Integer.MAX_VALUE", (Consumer<TestSMTPAppender>) app -> app.setSmtpPort(Integer.MAX_VALUE), Integer.MAX_VALUE), // Integer.MIN_VALUE
        arguments("Set the SMTP port to Integer.MIN_VALUE via setSMTPPort(Integer.MIN_VALUE); getSMTPPort() must return Integer.MIN_VALUE (no validation performed)", (Consumer<TestSMTPAppender>) app -> app.setSMTPPort(Integer.MIN_VALUE), Integer.MIN_VALUE), // Repeated calls to the same setter (last call wins)
        arguments("Call setSMTPPort(25) followed by setSMTPPort(587); the last call wins, so getSMTPPort() should return 587", (Consumer<TestSMTPAppender>) app -> {
            app.setSMTPPort(25);
            app.setSMTPPort(587);
        }, 587), arguments("Call setSmtpPort(25) followed by setSmtpPort(587); the last call wins, so getSMTPPort() should return 587", (Consumer<TestSMTPAppender>) app -> {
            app.setSmtpPort(25);
            app.setSmtpPort(587);
        }, 587), // Mixed setters with same value
        arguments("Call setSMTPPort(25) then setSmtpPort(25); both set the same value, getSMTPPort() should return 25", (Consumer<TestSMTPAppender>) app -> {
            app.setSMTPPort(25);
            app.setSmtpPort(25);
        }, 25), // Unrelated setter does not affect the port
        arguments("After setting the SMTP port with setSMTPPort(25), invoke an unrelated setter (setUsername(\"user\")); getSMTPPort() must still return 25", (Consumer<TestSMTPAppender>) app -> {
            app.setSMTPPort(25);
            app.setUsername("user");
        }, 25), // Same value via both setters (no change)
        arguments("Set the SMTP port to 2525 using setSMTPPort(2525) and then change it to 2525 again with setSmtpPort(2525); the value remains 2525", (Consumer<TestSMTPAppender>) app -> {
            app.setSMTPPort(2525);
            app.setSmtpPort(2525);
        }, 2525));
    }

    @Test
    void getSMTPPort_returnsPortSetViaSetSMTPPort() {
        // GIVEN
        int expectedPort = 2525;
        appender.setSMTPPort(expectedPort);
        // WHEN
        int actualPort = appender.getSMTPPort();
        // THEN
        assertEquals(expectedPort, actualPort, "getSMTPPort() should return the value previously set with setSMTPPort(int)");
    }

    @Test
    void getSMTPPort_returnsPortSetViaSetSmtpPort() {
        // GIVEN
        int expectedPort = 587;
        appender.setSmtpPort(expectedPort);
        // WHEN
        int actualPort = appender.getSMTPPort();
        // THEN
        assertEquals(expectedPort, actualPort, "getSMTPPort() should return the value previously set with setSmtpPort(int)");
    }

    @Test
    void getSMTPPort_delegatesToGetSmtpPort() {
        // GIVEN
        TestSMTPAppender spyAppender = spy(appender);
        spyAppender.setSMTPPort(1025);
        // WHEN
        int port = spyAppender.getSMTPPort();
        // THEN
        // Verify that the public delegating method called the underlying getter.
        verify(spyAppender, times(1)).getSmtpPort();
        assertEquals(1025, port);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideGetSMTPPortScenarios")
    void getSMTPPort_variousScenarios(String description, Consumer<TestSMTPAppender> configurer, int expected) {
        // GIVEN – apply the configuration steps supplied by the test case
        configurer.accept(appender);
        // WHEN
        int actual = appender.getSMTPPort();
        // THEN
        assertEquals(expected, actual, description);
    }
}