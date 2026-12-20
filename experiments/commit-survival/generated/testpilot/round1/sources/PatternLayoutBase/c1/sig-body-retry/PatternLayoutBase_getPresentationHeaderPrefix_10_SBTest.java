package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

public class PatternLayoutBase_getPresentationHeaderPrefix_10_SBTest {

    @Test
    public void testGetPresentationHeaderPrefix() {
        // Create a concrete instance of the abstract PatternLayoutBase via an anonymous subclass.
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Provide a minimal implementation required by the abstract class.
                return new HashMap<>();
            }
        };

        // Invoke the protected method (accessible because the test class is in the same package).
        String prefix = layout.getPresentationHeaderPrefix();

        // Verify that the returned value is the expected empty string constant.
        assertEquals("The presentation header prefix should be the empty string constant",
                     CoreConstants.EMPTY_STRING, prefix);
        // Additionally, ensure that the returned string is indeed empty.
        assertTrue("The returned prefix should have length 0", prefix.isEmpty());
    }
}
