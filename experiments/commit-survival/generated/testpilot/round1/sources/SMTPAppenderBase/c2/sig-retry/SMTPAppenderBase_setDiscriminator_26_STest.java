package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link SMTPAppenderBase#setDiscriminator(Discriminator)}.
 */
public class SMTPAppenderBase_setDiscriminator_26_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code setDiscriminator}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        @Override
        protected String makeBody(Object eventObject) {
            return "test-body";
        }

        /**
         * {@link SMTPAppenderBase} requires a concrete implementation of this method.
         * For the purpose of the test we can return a simple {@link PatternLayout}
         * that is correctly initialised.
         */
        @Override
        protected PatternLayout<Object> makeNewToPatternLayout(String pattern) {
            PatternLayout<Object> layout = new PatternLayout<>();
            layout.setPattern(pattern);
            // Ensure the layout has the same context as the appender
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetDiscriminator() {
        // Arrange: create the appender and a mock discriminator
        TestSMTPAppender appender = new TestSMTPAppender();
        @SuppressWarnings("unchecked")
        Discriminator<Object> mockDiscriminator = (Discriminator<Object>) Mockito.mock(Discriminator.class);

        // Act: set the discriminator
        appender.setDiscriminator(mockDiscriminator);

        // Assert: the discriminator stored inside the appender is the same instance
        // that we passed in.
        assertSame("The discriminator should be stored unchanged",
                mockDiscriminator, appender.getDiscriminator());

        // Additionally, verify that the discriminator was not started automatically
        // by setDiscriminator (SMTPAppenderBase does not start it). This guards
        // against future regressions where the method might acquire side‑effects.
        Mockito.verify(mockDiscriminator, Mockito.never()).start();
    }
}
