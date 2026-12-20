package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBDTest {

    @Test
    public void testStart() {
        // ----- successful start with a valid pattern -----
        TestHTMLLayout successLayout = new TestHTMLLayout();
        successLayout.setContext(Mockito.mock(Context.class));
        successLayout.setPattern("%msg");          // a simple, valid pattern
        successLayout.start();

        assertTrue("Layout should be started when the pattern is valid",
                successLayout.isStarted());

        // ----- failure start with an invalid pattern -----
        TestHTMLLayout failureLayout = new TestHTMLLayout();
        failureLayout.setContext(Mockito.mock(Context.class));
        failureLayout.setPattern("%unknown");      // unknown conversion word -> ScanException
        failureLayout.start();

        assertFalse("Layout must not be started when the pattern is invalid",
                failureLayout.isStarted());
    }

    /**
     * Minimal concrete implementation of HTMLLayoutBase required for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No custom converters needed for this test.
            return Collections.emptyMap();
        }
    }
}
