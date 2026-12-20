package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;
import static org.mockito.Mockito.CALLS_REAL_METHODS;

/**
 * Tests the {@code setPattern(String)} method of {@link PatternLayoutEncoderBase}.
 */
public class PatternLayoutEncoderBase_setPattern_2_SBTest {

    @Test
    public void testSetPattern() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setPattern is executed while we can still instantiate it.
        PatternLayoutEncoderBase<Object> encoder =
                Mockito.mock(PatternLayoutEncoderBase.class, CALLS_REAL_METHODS);

        // Define a test pattern.
        String testPattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";

        // Invoke the method under test.
        encoder.setPattern(testPattern);

        // Use reflection to read the protected 'pattern' field from the superclass.
        Field patternField = PatternLayoutEncoderBase.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        String actualPattern = (String) patternField.get(encoder);

        // Verify that the field was correctly set.
        assertEquals("The pattern field should contain the value passed to setPattern()", 
                     testPattern, actualPattern);
    }
}
