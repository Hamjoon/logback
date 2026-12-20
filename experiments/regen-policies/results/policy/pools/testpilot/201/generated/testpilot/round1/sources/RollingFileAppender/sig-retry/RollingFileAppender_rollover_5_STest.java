package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.File;

/**
 * Test for {@link RollingFileAppender#rollover()}.
 */
public class RollingFileAppender_rollover_5_STest {

    @Test
    public void testRollover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a real Context (ContextUtil.getContext() is an instance
        //    method, not a static one, therefore we create a Context ourselves).
        // -----------------------------------------------------------------
        Context context = ContextUtil.getContext();

        // -----------------------------------------------------------------
        // 2. Create the appender under test and configure the minimal
        //    required properties (file name, append mode, context).
        // -----------------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        File tempFile = File.createTempFile("rolling-test", ".log");
        tempFile.deleteOnExit();

        appender.setContext(context);
        appender.setFile(tempFile.getAbsolutePath());
        appender.setAppend(false);

        // -----------------------------------------------------------------
        // 3. Mock a RollingPolicy and stub the methods that the appender
        //    will invoke during its lifecycle.
        // -----------------------------------------------------------------
        RollingPolicy mockPolicy = Mockito.mock(RollingPolicy.class);
        // start() and rollover() are the only behaviours we care about.
        Mockito.doNothing().when(mockPolicy).start();
        Mockito.doNothing().when(mockPolicy).rollover();
        // The appender will also call setParent() and setContext() on the
        // policy; we stub them to no‑ops to avoid NullPointerExceptions.
        Mockito.doNothing().when(mockPolicy).setParent(Mockito.any());
        Mockito.doNothing().when(mockPolicy).setContext(Mockito.any());

        // -----------------------------------------------------------------
        // 4. Wire the mock policy into the appender.
        // -----------------------------------------------------------------
        appender.setRollingPolicy(mockPolicy);

        // -----------------------------------------------------------------
        // 5. Start the appender (which starts the policy) and invoke rollover.
        // -----------------------------------------------------------------
        appender.start();
        appender.rollover();

        // -----------------------------------------------------------------
        // 6. Verify that the rolling policy's rollover method was called once.
        // -----------------------------------------------------------------
        Mockito.verify(mockPolicy, Mockito.times(1)).rollover();
    }
}
