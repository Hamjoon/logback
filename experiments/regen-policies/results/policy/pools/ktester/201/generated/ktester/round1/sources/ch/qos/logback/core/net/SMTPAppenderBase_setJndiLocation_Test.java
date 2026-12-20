package ch.qos.logback.core.net;

import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Tests for {@link SMTPAppenderBase#setJndiLocation(String)}.
 *
 * The abstract {@link SMTPAppenderBase} is instantiated via an anonymous concrete
 * subclass SMTPAppenderBase_setJndiLocation_Test*/
@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setJndiLocation_Test {

    /** Instance of the concrete subclass used in the tests. */
    private SMTPAppenderBase<Object> appender;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete implementation of the abstract class.
        appender = new SMTPAppenderBase<Object>() {
            @Override
            protected boolean eventMarksEndOfLife(Object eventObject) {
                // Not relevant for the current test.
                return false;
            }

            @Override
            protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
                // No‑op implementation.
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
                // Return a dummy layout; not used in the current test.
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout(String subjectStr) {
                // Return a dummy layout; not used in the current test.
                return null;
            }

            @Override
            protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
                // No‑op implementation.
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up.
    }

    @Test
    void setJndiLocation_assignsValueCorrectly() {
        // GIVEN
        String expectedLocation = "java:comp/env/mail/Session";

        // WHEN
        appender.setJndiLocation(expectedLocation);

        // THEN
        assertEquals(expectedLocation, appender.getJndiLocation(),
                "The JNDI location set via setJndiLocation should be returned by getJndiLocation");
    }
}