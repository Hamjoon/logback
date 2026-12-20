package ch.qos.logback.core.pattern;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_getPresentationHeaderPrefix_10_SBTest {

    @Test
    public void testGetPresentationHeaderPrefix() {
        // Create a minimal concrete subclass of the abstract PatternLayoutBase
        PatternLayoutBase<Object> layout = new PatternLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // Provide an empty converter map – sufficient for this test
                return Collections.emptyMap();
            }
        };

        // Invoke the protected method (accessible because the test class is in the same package)
        String prefix = layout.getPresentationHeaderPrefix();

        // Verify that the returned value is the empty string constant defined by CoreConstants
        assertEquals("The presentation header prefix should be the empty string",
                CoreConstants.EMPTY_STRING, prefix);
        // Also verify that the exact same object reference is returned
        assertSame("The returned prefix should be the same instance as CoreConstants.EMPTY_STRING",
                CoreConstants.EMPTY_STRING, prefix);
    }
}
