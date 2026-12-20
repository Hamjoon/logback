package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Tests for {@link SyslogAppenderBase#setSuffixPattern(String)}.
 */
@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_setSuffixPattern_Test{

    private SyslogAppenderBase<String> appender;

    /**
     * Minimal concrete implementation of the abstract {@link SyslogAppenderBase}
     * required for instantiation in the tests.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {
        @Override
        public Layout<String> buildLayout() {
            return null; // layout not needed for this test
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return null; // output stream not needed for this test
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            return 0; // dummy severity
        }

        @Override
        protected void append(String eventObject) {
            // no‑op – not used in this test
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources required for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped and dereferenced after each test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup needed.
    }

    @Test
    void shouldStoreProvidedSuffixPattern() {
        // given
        String expectedPattern = "%date %-5level %logger - %msg%n";

        // when
        appender.setSuffixPattern(expectedPattern);

        // then
        assertEquals(expectedPattern, appender.getSuffixPattern(),
                "The suffix pattern set via setSuffixPattern should be returned by getSuffixPattern");
    }

    @Test
    void shouldAcceptNullSuffixPattern() {
        // given
        String expectedPattern = null;

        // when
        appender.setSuffixPattern(expectedPattern);

        // then
        assertNull(appender.getSuffixPattern(),
                "Setting a null suffix pattern should result in a null value from getSuffixPattern");
    }
}