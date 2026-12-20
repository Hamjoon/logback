package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RollingFileAppender_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // ----- set up a Logback context with a filename‑pattern collision map -----
        ContextBase context = new ContextBase();
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> map = new HashMap<>();
        // put a dummy entry that should be removed by stop()
        map.put("testAppender", new FileNamePattern("dummy-%d{yyyy-MM-dd}.log", context));
        context.putObject(CoreConstants.FILENAME_PATTERN_COLLISION_MAP, map);

        // ----- create mocks for RollingPolicy and TriggeringPolicy -----
        @SuppressWarnings("unchecked")
        RollingPolicy<Object> rollingPolicy = mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> triggeringPolicy = mock(TriggeringPolicy.class);

        // start() on the policies does nothing (they are already "started")
        doNothing().when(rollingPolicy).start();
        doNothing().when(triggeringPolicy).start();

        // ----- create the appender and configure it -----
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // RollingFileAppender (via FileAppender) needs a file to be set before start()
        File tempFile = File.createTempFile("rfatest", ".log");
        tempFile.deleteOnExit();
        appender.setFile(tempFile.getAbsolutePath());

        // start the appender – this will also start the policies via start()
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- invoke stop() -----
        appender.stop();

        // ----- verify that the policies were stopped in the correct order -----
        InOrder inOrder = inOrder(rollingPolicy, triggeringPolicy);
        inOrder.verify(rollingPolicy).stop();
        inOrder.verify(triggeringPolicy).stop();

        // ----- verify that the collision map entry has been removed -----
        Map<String, FileNamePattern> afterMap = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("Collision map must still exist", afterMap);
        assertFalse("Entry for the appender name should be removed", afterMap.containsKey("testAppender"));

        // ----- the appender must now be stopped -----
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
