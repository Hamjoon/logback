package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class AppenderAttachableImpl_isAttached_5_SBDTest {

    @Test
    public void testIsAttached() {
        // Create an attachable implementation for String events
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        // Create mock appenders
        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);

        // No appenders attached yet
        assertThat(attachable.isAttached(appenderA), is(false));
        assertThat(attachable.isAttached(null), is(false));

        // Attach appenderA
        attachable.addAppender(appenderA);

        // Verify attached status
        assertThat(attachable.isAttached(appenderA), is(true));
        assertThat(attachable.isAttached(appenderB), is(false));

        // Detach appenderA and verify again
        attachable.detachAppender(appenderA);
        assertThat(attachable.isAttached(appenderA), is(false));
    }
}
