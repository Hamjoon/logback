package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getJndiLocation_Test {

    /**
     * Concrete instance of the abstract class for testing purposes.
     */
    private SMTPAppenderBase<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass providing stub implementations
        // for all abstract methods.
        appender = new SMTPAppenderBase<Object>() {

            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No‑op for test – we are not exercising buffer logic.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Return a dummy PatternLayoutBase; its behavior is irrelevant for this test.
                return new PatternLayoutBase<Object>() {

                    @Override
                    public String doLayout(Object event) {
                        return toPattern;
                    }

                    // PatternLayoutBase has an abstract method getDefaultConverterMap()
                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        // For the purpose of this test we can return an empty map.
                        return Collections.emptyMap();
                    }
                };
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Return a dummy Layout; its behavior is irrelevant for this test.
//                 return new Layout<Object>() {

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

                    // Layout has an abstract method getContentType()
                    @Override
                    public String getContentType() {
                        // Simple content type for testing.
                        return "text/plain";
                    }

                    // The Layout interface also defines header/footer methods.
                    @Override
                    public String getFileHeader() {
                        return null;
                    }

                    @Override
                    public String getFileFooter() {
                        return null;
                    }

                    // Since Logback 1.5 Layout also requires presentation header/footer.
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
                // No‑op – not needed for getJndiLocation testing.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        appender = null;
    }

    /**
     * Supplies data for {@link #parameterizedSetJndiLocation(String, String)}.
     */
    private static Stream<Arguments> jndiLocationProvider() {
        return Stream.of(Arguments.of("custom/jndi/Location", "custom/jndi/Location"), Arguments.of("", ""), Arguments.of("   ", "   "), Arguments.of("java:comp/mail/Session", "java:comp/mail/Session"));
    }

    @Test
    void defaultJndiLocationIsReturned() {
        // The default value is defined in SMTPAppenderBase as:
        // CoreConstants.JNDI_COMP_PREFIX + "/mail/Session"
        String expected = CoreConstants.JNDI_COMP_PREFIX + "/mail/Session";
        assertEquals(expected, appender.getJndiLocation(), "The default JNDI location should match the constant definition.");
    }

    @Test
    void setJndiLocationOverridesDefault() {
        String customLocation = "java:comp/env/customMail/Session";
        appender.setJndiLocation(customLocation);
        assertEquals(customLocation, appender.getJndiLocation(), "After calling setJndiLocation, getJndiLocation should return the new value.");
    }

    /**
     * Setting the JNDI location to {@code null} must be stored verbatim (no null‑check in setter).
     */
    @Test
    void setJndiLocationToNullReturnsNull() {
        appender.setJndiLocation(null);
        assertNull(appender.getJndiLocation(), "When setJndiLocation(null) is called, the getter should return null.");
    }

    /**
     * Empty string is a valid value and must be returned exactly.
     */
    @Test
    void setJndiLocationToEmptyString() {
        appender.setJndiLocation("");
        assertEquals("", appender.getJndiLocation(), "Empty string should be stored and returned unchanged.");
    }

    /**
     * Whitespace‑only string must be stored without trimming.
     */
    @Test
    void setJndiLocationToWhitespaceOnly() {
        String ws = "   ";
        appender.setJndiLocation(ws);
        assertEquals(ws, appender.getJndiLocation(), "Whitespace‑only string should be returned exactly as set.");
    }

    /**
     * Setting the value to the same constant string does not affect behaviour.
     */
    @Test
    void setJndiLocationToSameAsDefaultConstant() {
        String sameAsDefault = CoreConstants.JNDI_COMP_PREFIX + "/mail/Session";
        appender.setJndiLocation(sameAsDefault);
        assertEquals(sameAsDefault, appender.getJndiLocation(), "Getter must return the supplied string even if it equals the default.");
    }

    /**
     * Multiple successive calls – the last assignment wins.
     */
    @Test
    void multipleSetJndiLocationCalls_LastOneWins() {
        appender.setJndiLocation("first/location");
        appender.setJndiLocation("second/location");
        assertEquals("second/location", appender.getJndiLocation(), "The most recent setJndiLocation call should determine the returned value.");
    }

    /**
     * Very long JNDI location (10 000 characters) must be stored and returned unchanged.
     */
    @Test
    void setVeryLongJndiLocation() {
        // generate a long string of 10 000 'a' characters
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longLocation = sb.toString();
        appender.setJndiLocation(longLocation);
        assertEquals(longLocation, appender.getJndiLocation(), "A very long JNDI location should be stored and returned verbatim.");
    }

    /**
     * Starting the appender must not modify the stored JNDI location.
     */
    @Test
    void startDoesNotChangeJndiLocation() {
        String expected = CoreConstants.JNDI_COMP_PREFIX + "/mail/Session";
        // lifecycle hook
        appender.start();
        assertEquals(expected, appender.getJndiLocation(), "Calling start() must not alter the default JNDI location.");
    }

    /**
     * Stopping the appender must not modify the stored JNDI location.
     */
    @Test
    void stopDoesNotChangeJndiLocation() {
        String expected = CoreConstants.JNDI_COMP_PREFIX + "/mail/Session";
        // lifecycle hook
        appender.stop();
        assertEquals(expected, appender.getJndiLocation(), "Calling stop() must not alter the default JNDI location.");
    }

    /**
     * Parameterized test that covers a set of simple input‑output pairs.
     * This demonstrates an alternative style to the individual tests above.
     */
    @ParameterizedTest(name = "[{index}] setJndiLocation(''{0}'') => expected ''{1}''")
    @MethodSource("jndiLocationProvider")
    void parameterizedSetJndiLocation(String input, String expected) {
        appender.setJndiLocation(input);
        assertEquals(expected, appender.getJndiLocation(), "Getter should return the value that was set via setJndiLocation.");
    }
}