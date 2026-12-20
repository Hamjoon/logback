package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setJndiLocation_Test {

    private SMTPAppenderBase<String> appender;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for this test
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for this test
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh appender before each test.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the three test inputs:
     * <ol>
     *   <li>Normal string: "java:comp/env/mail/Session"</li>
     *   <li>null</li>
     *   <li>Empty string: ""</li>
     * </ol>
     */
    private static Stream<Arguments> jndiLocationProvider() {
        return Stream.of(Arguments.of("java:comp/env/mail/Session"), Arguments.of((String) null), Arguments.of(""));
    }

    @Test
    void setJndiLocation_shouldStoreProvidedValue() {
        // given
        String expectedLocation = "java:comp/env/mail/Session";
        // when
        appender.setJndiLocation(expectedLocation);
        // then
        assertEquals(expectedLocation, appender.getJndiLocation(), "The JNDI location set via setJndiLocation should be returned by getJndiLocation");
    }

    /**
     * Parameterized test covering the three scenarios described in the JSON test cases:
     *
     * <ul>
     *   <li>Normal non‑null JNDI location string.</li>
     *   <li>Explicit {@code null} value.</li>
     *   <li>Empty string.</li>
     * </ul>
     *
     * The test asserts that {@link SMTPAppenderBase#getJndiLocation()} returns exactly
     * the value that was supplied to {@link SMTPAppenderBase#setJndiLocation(String)}.
     */
    @ParameterizedTest(name = "[{index}] setJndiLocation({0}) → expected getJndiLocation() = {0}")
    @MethodSource("jndiLocationProvider")
    void setJndiLocation_storesProvidedValue(String jndiLocation) {
        // when
        appender.setJndiLocation(jndiLocation);
        // then
        if (jndiLocation == null) {
            assertNull(appender.getJndiLocation(), "When setJndiLocation(null) is called, getJndiLocation() should return null");
        } else {
            assertEquals(jndiLocation, appender.getJndiLocation(), "The JNDI location set via setJndiLocation should be returned unchanged by getJndiLocation");
        }
    }
}