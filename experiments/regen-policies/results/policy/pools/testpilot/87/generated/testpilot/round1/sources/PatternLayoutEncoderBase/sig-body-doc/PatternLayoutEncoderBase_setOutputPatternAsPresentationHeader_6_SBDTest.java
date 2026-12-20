package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class PatternLayoutEncoderBase_setOutputPatternAsPresentationHeader_6_SBDTest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutEncoderBase}
     * required for exercising the deprecated {@code setOutputPatternAsPresentationHeader}
     * method.
     */
    private static class TestEncoder extends PatternLayoutEncoderBase<Object> {
        private String pattern;

        @Override
        public String getPattern() {
            return pattern;
        }

        @Override
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        // The super implementation of start/stop is sufficient for this test,
        // but we expose them as public so the test can invoke them if needed.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        // Layout is not used in this test, but we must provide a non‑null value
        // to satisfy the parent class contract.
        @Override
        public Layout<Object> getLayout() {
            return null;
        }
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader() throws Exception {
        // Create a spy so we can verify that the deprecated warning is emitted.
        TestEncoder encoder = spy(new TestEncoder());

        // Invoke the deprecated method with 'true'.
        encoder.setOutputPatternAsPresentationHeader(true);

        // Verify that a warning containing the expected deprecation text was logged.
        verify(encoder, times(1)).addWarn(
                Mockito.contains("[outputPatternAsPresentationHeader] property is deprecated"));

        // Use reflection to read the protected field that stores the flag.
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);
        boolean flagValue = (Boolean) flagField.get(encoder);

        // The flag should now be true, reflecting the argument passed above.
        assertTrue("outputPatternAsHeader should be true after calling setOutputPatternAsPresentationHeader(true)",
                flagValue);
    }
}
