package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutEncoderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class PatternLayoutEncoderBase_setOutputPatternAsHeader_4_SBDTest {

    @Test
    public void testSetOutputPatternAsHeader() throws Exception {
        // Create a minimal concrete instance of the abstract class
        PatternLayoutEncoderBase encoder = new PatternLayoutEncoderBase() {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }
        };

        // Helper to read the private field via reflection
        Field headerFlag = PatternLayoutEncoderBase.class.getDeclaredField("outputPatternAsHeader");
        headerFlag.setAccessible(true);

        // Default value should be false
        assertFalse("Default outputPatternAsHeader should be false",
                headerFlag.getBoolean(encoder));

        // Set to true and verify
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true",
                headerFlag.getBoolean(encoder));

        // Set back to false and verify
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false",
                headerFlag.getBoolean(encoder));
    }
}
