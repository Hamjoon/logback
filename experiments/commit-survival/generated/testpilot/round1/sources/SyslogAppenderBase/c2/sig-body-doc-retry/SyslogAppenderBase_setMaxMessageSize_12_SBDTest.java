package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBDTest {

    /**
     * A minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * instantiate it and exercise the {@code setMaxMessageSize} method.
     */
    private static class DummySyslogAppender extends SyslogAppenderBase<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getFacility() {
            return "LOCAL0";
        }

        @Override
        public String getSuffixPattern() {
            return "";
        }

        @Override
        public Layout<Object> getLayout() {
            // Very simple layout that just returns the object's toString()
            return new Layout<Object>() {
                @Override
                public String doLayout(Object event) {
                    return event == null ? "" : event.toString();
                }

                @Override
                public String getFileHeader() {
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
                public String getFileFooter() {
                    return "";
                }

                @Override
                public String getContentType() {
                    // Required by the Layout interface in newer Logback versions
                    return "text/plain";
                }
            };
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the purpose of this test.
        }

        @Override
        protected int getSeverityForEvent(Object eventObject) {
            // Return a default severity (INFO = 6) for testing purposes.
            return 6;
        }
    }

    @Test
    public void testSetMaxMessageSize() throws Exception {
        DummySyslogAppender appender = new DummySyslogAppender();

        // Verify the default value (as defined in SyslogAppenderBase)
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        int defaultSize = (int) field.get(appender);
        assertEquals("Default maxMessageSize should be 65400", 65400, defaultSize);

        // Change the maxMessageSize and verify the change via reflection
        int newSize = 12345;
        appender.setMaxMessageSize(newSize);
        int actualSize = (int) field.get(appender);
        assertEquals("maxMessageSize should be updated to the value passed to setMaxMessageSize",
                newSize, actualSize);
    }
}
