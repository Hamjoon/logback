package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mockito;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
// <-- added import
import static org.mockito.Mockito.doNothing;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.pattern.Converter;
import java.util.function.Supplier;
// <-- needed for the supplier type
import ch.qos.logback.core.pattern.DynamicConverter;

class SMTPAppenderBase_setSTARTTLS_Test {

    /**
     * Instance of a concrete subclass of {@link SMTPAppenderBase} used in the tests.
     */
    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Minimal concrete implementation of the abstract class.
        SMTPAppenderBase<Object> rawAppender = new SMTPAppenderBase<>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No buffering needed for STARTTLS tests.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Simple concrete PatternLayoutBase implementation sufficient for the test.
                return new PatternLayoutBase<>() {

                    @Override
                    public String doLayout(Object event) {
                        return toPattern;
                    }

                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        // No converters needed for the test; return an empty map.
                        return Collections.emptyMap();
                    }

                    @Override
                    protected Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                        // No converters needed for the test; return an empty map.
                        return Collections.emptyMap();
                    }
                };
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Simple concrete Layout implementation sufficient for the test.
//                 return new Layout<>() {

                    @Override
                    public String doLayout(Object event) {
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

                    @Override
                    public String getContentType() {
                        // Content type is not relevant for these tests.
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

                    // Newer versions of Logback's Layout require these two methods.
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
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No actual appending required.
            }

            @Override
            public InternetAddress getAddress(String addressStr) {
                // Stub – not used in these tests.
                return null;
            }
        };
        // Spy the instance so we can stub lifecycle methods that would otherwise
        // try to create a real JavaMail Session.
        appender = Mockito.spy(rawAppender);
        // start() and stop() are not relevant for the STARTTLS flag; make them no‑ops.
        doNothing().when(appender).start();
        doNothing().when(appender).stop();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            // Ensure any real resources would be released – safe even though we stubbed stop().
            appender.stop();
        }
        appender = null;
    }

    @Test
    @DisplayName("setSTARTTLS(true) should make isSTARTTLS() return true")
    void testSetSTARTTLSTrue() {
        // Given
        assertFalse(appender.isSTARTTLS(), "Pre‑condition: STARTTLS should be false by default");
        // When
        appender.setSTARTTLS(true);
        // Then
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag should be true after setting it to true");
    }

    @Test
    @DisplayName("setSTARTTLS(false) should make isSTARTTLS() return false")
    void testSetSTARTTLSFalse() {
        // Given
        // ensure we start from true
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: STARTTLS should be true after setting true");
        // When
        appender.setSTARTTLS(false);
        // Then
        assertFalse(appender.isSTARTTLS(), "STARTTLS flag should be false after setting it to false");
    }

    @Test
    @DisplayName("Default STARTTLS flag should be false")
    void defaultSTARTTLSIsFalse() {
        // No call to setSTARTTLS yet – verify the default.
        assertFalse(appender.isSTARTTLS(), "Default value of STARTTLS should be false for a fresh instance");
    }

    @ParameterizedTest(name = "setSTARTTLS({0}) → isSTARTTLS() == {0}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("setSTARTTLS should update the STARTTLS flag accordingly")
    void setSTARTTLSUpdatesFlag(boolean input, boolean expected) {
        // When
        appender.setSTARTTLS(input);
        // Then
        assertEquals(expected, appender.isSTARTTLS(), "isSTARTTLS() should reflect the value passed to setSTARTTLS");
    }

    @Test
    @DisplayName("Repeated toggling: true → false → true results in true")
    void toggleSequenceEndsTrue() {
        // Fresh instance: default false.
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "After first true, flag must be true");
        appender.setSTARTTLS(false);
        assertFalse(appender.isSTARTTLS(), "After false, flag must be false");
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "After final true, flag must be true");
    }

    @Test
    @DisplayName("Calling setSTARTTLS(true) twice keeps the flag true")
    void repeatedTrueDoesNotFlip() {
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "First call should set flag to true");
        // second call with same value
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Second call with true should leave flag true (no unintended flip)");
    }

    @Test
    @DisplayName("setSTARTTLS(true) must not affect the SSL flag")
    void starttlsDoesNotTouchSSL() {
        // Preconditions: SSL defaults to false.
        assertFalse(appender.isSSL(), "SSL should be false by default");
        // Action: enable STARTTLS.
        appender.setSTARTTLS(true);
        // Verify SSL unchanged.
        assertFalse(appender.isSSL(), "Enabling STARTTLS must not modify the unrelated SSL flag");
    }

    @Test
    @DisplayName("STARTTLS flag survives start() and stop() lifecycle calls")
    void startStopDoesNotResetSTARTTLS() {
        // Enable STARTTLS before lifecycle.
        appender.setSTARTTLS(true);
        assertTrue(appender.isSTARTTLS(), "Pre‑condition: flag should be true before start()");
        // Lifecycle calls – they are stubbed to no‑ops.
        appender.start();
        appender.stop();
        // Verify flag persisted.
        assertTrue(appender.isSTARTTLS(), "STARTTLS flag must remain true after start() and stop() calls");
    }
}