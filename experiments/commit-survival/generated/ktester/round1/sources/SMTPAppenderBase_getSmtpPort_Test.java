package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import jakarta.mail.Session;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.function.Consumer;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getSmtpPort_Test {

    /**
     * Instance of a concrete subclass of {@link SMTPAppenderBase}.
     */
    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        appender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not relevant for the getSmtpPort tests.
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No buffer filling needed for this test.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Return a dummy layout; not used in the current tests.
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Return a dummy layout; not used in the current tests.
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No actual appending required for these tests.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a stream of arguments where each entry consists of:
     * <ul>
     *   <li>a {@link java.util.function.Consumer} that performs the setter call,</li>
     *   <li>the expected port value after the call.</li>
     * </ul>
     */
    static Stream<Arguments> singleSetterProvider() {
        return Stream.of(
                // setSmtpPort variants
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSmtpPort(587), 587),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSmtpPort(0), 0),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSmtpPort(-1), -1),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSmtpPort(Integer.MAX_VALUE), Integer.MAX_VALUE),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSmtpPort(1025), 1025),
                // setSMTPPort variants (alternative naming)
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSMTPPort(2525), 2525),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSMTPPort(65535), 65535),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSMTPPort(-100), -100),
                Arguments.of((Consumer<SMTPAppenderBase<Object>>) a -> a.setSMTPPort(Integer.MIN_VALUE), Integer.MIN_VALUE)
        );
    }

    @Test
    @DisplayName("Default SMTP port should be 25")
    void testDefaultSmtpPort() {
        // When no explicit port is set, the default value defined in the class is expected.
        int actualPort = appender.getSmtpPort();
        assertEquals(25, actualPort, "The default SMTP port should be 25");
    }

    @Test
    @DisplayName("Setting SMTP port via setSmtpPort should be reflected by getSmtpPort")
    void testSetSmtpPort() {
        // Given a custom port value
        int customPort = 587;
        appender.setSmtpPort(customPort);
        // When retrieving the port
        int actualPort = appender.getSmtpPort();
        // Then the retrieved value matches the one that was set
        assertEquals(customPort, actualPort, "getSmtpPort should return the value previously set via setSmtpPort");
    }

    @ParameterizedTest(name = "{index}: after invoking setter, expected port = {1}")
    @MethodSource("singleSetterProvider")
    @DisplayName("Single setter calls should be reflected by getSmtpPort()")
    void testSingleSetter(Consumer<SMTPAppenderBase<Object>> setter, int expectedPort) {
        // Apply the provided setter
        setter.accept(appender);
        // Verify the getter reflects the stored value
        assertEquals(expectedPort, appender.getSmtpPort(), "Getter should return the value set by the invoked setter");
    }

    @Test
    @DisplayName("setSmtpPort followed by setSMTPPort – last setter wins")
    void testOverwriteOrder_setSmtpPort_then_setSMTPPort() {
        appender.setSmtpPort(2525);
        appender.setSMTPPort(587);
        assertEquals(587, appender.getSmtpPort(), "The second setter (setSMTPPort) should overwrite the previous value");
    }

    @Test
    @DisplayName("setSMTPPort followed by setSmtpPort – last setter wins")
    void testOverwriteOrder_setSMTPPort_then_setSmtpPort() {
        appender.setSMTPPort(587);
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort(), "The second setter (setSmtpPort) should overwrite the previous value");
    }

    @Test
    @DisplayName("Reset to default after a custom value")
    void testResetToDefault() {
        // custom non‑default value
        appender.setSmtpPort(1025);
        // restore default
        appender.setSMTPPort(25);
        assertEquals(25, appender.getSmtpPort(), "After resetting to the default port, getter should return 25");
    }

    @Test
    @DisplayName("Zero value overridden by a subsequent positive value")
    void testZeroThenPositive() {
        appender.setSMTPPort(0);
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort(), "A later valid setting should override a previous zero value");
    }

    @Test
    @DisplayName("Repeated identical setSmtpPort calls are idempotent")
    void testRepeatedSameValue() {
        appender.setSmtpPort(2525);
        appender.setSmtpPort(2525);
        appender.setSmtpPort(2525);
        assertEquals(2525, appender.getSmtpPort(), "Repeatedly setting the same value should leave the getter unchanged");
    }
}