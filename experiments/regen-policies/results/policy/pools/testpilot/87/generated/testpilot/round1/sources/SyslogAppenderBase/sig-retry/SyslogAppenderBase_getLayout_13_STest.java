package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SyslogAppenderBase#getLayout()}.
 */
public class SyslogAppenderBase_getLayout_13_STest {

    /**
     * Minimal concrete implementation of {@link SyslogAppenderBase} so that we can
     * exercise the {@code setLayout}/{@code getLayout} methods without dealing with
     * the abstract nature of the original class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<Object> {
        @Override
        public Facility getFacility() {
            return Facility.USER; // any valid facility
        }

        @Override
        public String getSyslogHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 514;
        }

        @Override
        public String getSuffixPattern() {
            return null;
        }
    }

    @Test
    public void testGetLayout() {
        // Use a real instance of the concrete subclass.
        TestSyslogAppender appender = new TestSyslogAppender();

        // Initially the layout should be null.
        assertThat(appender.getLayout(), nullValue());

        // Prepare a dummy layout instance.
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = org.mockito.Mockito.mock(Layout.class);

        // Set the layout and verify that getLayout returns the same instance.
        appender.setLayout(dummyLayout);
        assertSame(dummyLayout, appender.getLayout());

        // Reset the layout to null and verify again.
        appender.setLayout(null);
        assertThat(appender.getLayout(), nullValue());
    }
}
