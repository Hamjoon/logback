package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getJndiLocation_Test {

    private TestSMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation used only for testing the getter/setter.
     */
    private static class TestSMTPAppenderBase<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No‑op for the test
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout; the concrete class is not needed for the current tests.
            return new PatternLayoutBase<E>() {

                @Override
                public String doLayout(E event) {
                    return toPattern;
                }

                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // No converters are required for the test; returning an empty map is sufficient.
                    return Map.of();
                }
            };
        }

//         @Override
//         protected Layout<E> makeSubjectLayout(String subjectStr) {
//             // Return a dummy layout.
//             return new Layout<E>() {
// 
//                 @Override
//                 public String doLayout(E event) {
//                     return subjectStr;
//                 }
// 
//                 @Override
//                 public void start() {
//                 }
// 
//                 @Override
//                 public void stop() {
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 @Override
//                 public String getContentType() {
//                     // Simple text content type for the test.
//                     return "text/plain";
//                 }
// 
//                 @Override
//                 public String getFileHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     return null;
//                 }
//             };
//         }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No‑op for the test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects if future tests
        // extend this class.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the test data for {@link #setJndiLocation_variousValues(String, String)}.
     *
     * @return a stream of arguments: first element is the value passed to
     *         {@code setJndiLocation}, second element is the expected return
     *         from {@code getJndiLocation}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> jndiLocationProvider() {
        return Stream.of(// custom non‑empty value
        Arguments.of("java:global/mail/CustomSession", "java:global/mail/CustomSession"), // empty string
        Arguments.of("", ""), // null value – note that the generic type of the argument must be String,
        // but we can pass null directly.
        Arguments.of(null, null));
    }

    @Test
    void defaultJndiLocation_isCoreConstant() {
        // given – the appender has just been instantiated
        // when
        String jndiLocation = appender.getJndiLocation();
        // then
        assertEquals(CoreConstants.JNDI_COMP_PREFIX + "/mail/Session", jndiLocation, "The default JNDI location should match the constant defined in CoreConstants.");
    }

    @Test
    void setJndiLocation_updatesValue() {
        // given
        String customLocation = "java:comp/env/customMailSession";
        // when
        appender.setJndiLocation(customLocation);
        // then
        assertEquals(customLocation, appender.getJndiLocation(), "After calling setJndiLocation the getter must return the new value.");
    }

    /**
     * Parameterized test covering custom non‑empty, empty and {@code null}
     * values for {@code jndiLocation}. The test data mirrors the JSON test
     * cases supplied in the specification.
     */
    @ParameterizedTest(name = "{index} => set value=''{0}'', expected=''{1}''")
    @MethodSource("jndiLocationProvider")
    void setJndiLocation_variousValues(String input, String expected) {
        // when
        appender.setJndiLocation(input);
        // then
        assertEquals(expected, appender.getJndiLocation(), "Getter should return exactly the value that was set, even if it is empty or null.");
    }
}