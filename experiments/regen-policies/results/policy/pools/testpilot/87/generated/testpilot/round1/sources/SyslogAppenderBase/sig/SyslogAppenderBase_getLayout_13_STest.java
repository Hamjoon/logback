package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SyslogAppenderBase#getLayout()}.
 */
public class SyslogAppenderBase_getLayout_13_STest {

    @Test
    public void testGetLayout() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Initially the layout should be null.
        assertThat(appender.getLayout(), nullValue());

        // Prepare a dummy layout instance.
        @SuppressWarnings("unchecked")
        Layout<Object> dummyLayout = Mockito.mock(Layout.class);

        // Set the layout and verify that getLayout returns the same instance.
        appender.setLayout(dummyLayout);
        assertSame(dummyLayout, appender.getLayout());

        // Reset the layout to null and verify again.
        appender.setLayout(null);
        assertThat(appender.getLayout(), nullValue());
    }
}
