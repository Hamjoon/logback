package ch.qos.logback.core.net;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link SMTPAppenderBase#setFrom(String)}.
 *
 * The original test tried to use {@code ch.qos.logback.classic.net.SMTPAppender},
 * which is not available in the compilation classpath of this kata.  To test the
 * behaviour of {@code SMTPAppenderBase#setFrom} we create a minimal concrete
 * subclass of {@code SMTPAppenderBase} that supplies the required abstract
 * methods with dummy implementations.
 */
public class SMTPAppenderBase_setFrom_11_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} used only for
     * exercising the {@code setFrom} / {@code getFrom} methods.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase {

        /** A no‑op layout required by the base class. */
        private final LayoutBase<ILoggingEvent> layout = new LayoutBase<ILoggingEvent>() {
            @Override
            public String doLayout(ILoggingEvent event) {
                return "";
            }
        };

        @Override
        public String getSubject() {
            // Not needed for this test.
            return null;
        }

        @Override
        public LayoutBase<ILoggingEvent> getLayout() {
            return layout;
        }
    }

    @Test
    public void testSetFrom() {
        // Arrange: create a concrete SMTPAppender (subclass of SMTPAppenderBase)
        DummySMTPAppender appender = new DummySMTPAppender();

        // Act: set the "from" address
        String expectedFrom = "test@example.com";
        appender.setFrom(expectedFrom);

        // Assert: the getter should return the same value that was set
        assertEquals("The from address should be set correctly by setFrom()", expectedFrom, appender.getFrom());
    }
}
