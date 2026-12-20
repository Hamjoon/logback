package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SDTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a mock that calls real methods (PatternLayoutEncoderBase is abstract)
        @SuppressWarnings("unchecked")
        PatternLayoutEncoderBase<Object> encoder = (PatternLayoutEncoderBase<Object>)
                Mockito.mock(PatternLayoutEncoderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the flag
        Field flagField = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        flagField.setAccessible(true);

        // Default value should be false
        assertFalse("Default outputPatternAsHeader should be false", (Boolean) flagField.get(encoder));

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", (Boolean) flagField.get(encoder));

        // Set back to false and verify
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", (Boolean) flagField.get(encoder));
    }
}
