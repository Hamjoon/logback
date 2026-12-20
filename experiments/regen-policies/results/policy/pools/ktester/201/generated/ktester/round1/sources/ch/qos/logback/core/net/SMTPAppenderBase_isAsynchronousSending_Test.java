package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import java.util.Map;
import java.util.Collections;
import java.util.function.Supplier;
// import ch.qos.logback.core.pattern.dynamic.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isAsynchronousSending_Test {

    /**
     * Concrete instance used in the tests.
     */
    private SMTPAppenderBase<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass of the abstract base class.
        appender = new SMTPAppenderBase<String>() {

            @Override
            protected boolean eventMarksEndOfLife(String eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, StringBuffer sbuf) {
                // No‑op.
            }

            @Override
            protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
                // Dummy PatternLayoutBase – layout behaviour is irrelevant for these tests.
                return new PatternLayoutBase<String>() {

                    @Override
                    public String doLayout(String event) {
                        return toPattern;
                    }

                    // New abstract method in recent Logback versions.
                    @Override
//                     public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                        // For the purposes of this test an empty map is sufficient.
                        return Collections.emptyMap();
                    }

                    // Older abstract method – kept for compatibility (now default, but we
                    // provide it explicitly to avoid any version‑specific issues).
                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        return Collections.emptyMap();
                    }

                    // The abstract method from PatternLayoutBase that must be implemented.
                    @Override
//                     protected Map<String, String> getDefaultConverterMap() {
                        // For the purposes of this test an empty map is sufficient.
                        return Collections.emptyMap();
                    }
                };
            }

            @Override
            protected Layout<String> makeSubjectLayout(String subjectStr) {
                // Dummy Layout – behaviour is irrelevant for these tests.
//                 return new Layout<String>() {

                    @Override
                    public String doLayout(String event) {
                        return subjectStr;
                    }

                    @Override
                    public void start() {
                    }

                    @Override
                    public void stop() {
                    }

                    @Override
                    public boolean isStarted() {
                        return true;
                    }

                    // Required by Layout interface.
                    @Override
                    public String getContentType() {
                        // Simple text content type is enough for the test.
                        return "text/plain";
                    }

                    @Override
                    public String getFileHeader() {
                        return null;
                    }

                    @Override
                    public String getFileFooter() {
                        return null;
                    }

                    @Override
                    public String getPresentationHeader() {
                        return null;
                    }

                    @Override
                    public String getPresentationFooter() {
                        return null;
                    }
                };
            }

            @Override
            protected void subAppend(ch.qos.logback.core.helpers.CyclicBuffer<String> cb, String eventObject) {
                // No‑op.
            }

            /**
             * Override to bypass the default entry‑condition checks that require
             * SMTP configuration (host, from address, etc.).  For the purpose of
             * testing the asynchronous flag we simply return {@code true}.
             */
            @Override
            public boolean checkEntryConditions() {
                return true;
            }
        };
        // The default value of asynchronousSending is true (as defined in the base class).
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> lifecycleProvider() {
        return Stream.of(Arguments.of(false, "start"), Arguments.of(true, "stop"));
    }

    private static Stream<Arguments> toggleSequenceProvider() {
        return Stream.of(Arguments.of(List.of(false, true, false), false), Arguments.of(List.of(true, true, true), true));
    }

    @Test
    @DisplayName("Default asynchronousSending flag should be true")
    void defaultAsynchronousSendingIsTrue() {
        // When the appender is freshly created, the flag should reflect the
        // default value defined in SMTPAppenderBase.
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be true by default");
    }

    @Test
    @DisplayName("Setter should change asynchronousSending flag")
    void setAsynchronousSendingChangesFlag() {
        // Change the flag to false and verify the getter reflects the change.
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Asynchronous sending should reflect the value set via setter");
        // Change it back to true to ensure the setter works both ways.
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Asynchronous sending should be true after setting it back to true");
    }

    @ParameterizedTest(name = "{index}: async={0}, lifecycle={1}")
    @MethodSource("lifecycleProvider")
    @DisplayName("Lifecycle methods must not alter asynchronousSending flag")
    void lifecycleDoesNotAffectFlag(boolean asyncValue, String lifecycleMethod) {
        // Arrange
        appender.setAsynchronousSending(asyncValue);
        // Act
        if ("start".equalsIgnoreCase(lifecycleMethod)) {
            appender.start();
        } else if ("stop".equalsIgnoreCase(lifecycleMethod)) {
            // Ensure the appender is started first to mimic a realistic stop scenario.
            appender.start();
            appender.stop();
        } else {
            fail("Unsupported lifecycle method: " + lifecycleMethod);
        }
        // Assert
        assertEquals(asyncValue, appender.isAsynchronousSending(), "The asynchronousSending flag must remain unchanged after " + lifecycleMethod);
    }

    @ParameterizedTest(name = "{index}: sequence={0}")
    @MethodSource("toggleSequenceProvider")
    @DisplayName("Multiple toggles of asynchronousSending flag")
    void multipleTogglesResultInExpectedFinalValue(List<Boolean> sequence, boolean expectedFinal) {
        // Apply each value in the sequence via the setter.
        for (Boolean value : sequence) {
            appender.setAsynchronousSending(value);
        }
        // Verify the final state matches the expectation.
        assertEquals(expectedFinal, appender.isAsynchronousSending(), "Final asynchronousSending value after sequence " + sequence);
    }

    @Test
    @DisplayName("Changing unrelated property (username) does not affect flag")
    void unrelatedPropertyUsernameDoesNotAffectFlag() {
        appender.setUsername("testUser");
        appender.setAsynchronousSending(false);
        assertFalse(appender.isAsynchronousSending(), "Flag must be false after setting it explicitly, regardless of username");
    }

    @Test
    @DisplayName("Changing unrelated property (password) does not affect flag")
    void unrelatedPropertyPasswordDoesNotAffectFlag() {
        appender.setPassword("secret");
        appender.setAsynchronousSending(true);
        assertTrue(appender.isAsynchronousSending(), "Flag must be true after setting it explicitly, regardless of password");
    }
}