package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RollingFileAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // ----- set up context and appender -----
        ContextBase context = new ContextBase();
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        appender.setFile("target/test.log");

        // ----- mock policies -----
        RollingPolicy rollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy triggeringPolicy = Mockito.mock(TriggeringPolicy.class);
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // make the mocked policies appear as already started so that
        // RollingFileAppender.start() can succeed
        Mockito.when(rollingPolicy.isStarted()).thenReturn(true);
        Mockito.when(triggeringPolicy.isStarted()).thenReturn(true);

        // ----- put an entry into the filename‑pattern collision map -----
        Map<String, FileNamePattern> map = ContextUtil.getFilenamePatternCollisionMap(context);
        assertNotNull("Collision map should be created", map);
        map.put(appender.getName(), new FileNamePattern("test-%d{yyyy-MM-dd}.log", context));
        assertTrue("Map must contain the appender name before stop", map.containsKey(appender.getName()));

        // ----- start the appender (so stop() will execute the full logic) -----
        appender.start();
        assertTrue("Appender should be started", appender.isStarted());

        // ----- invoke stop() -----
        appender.stop();

        // ----- verify policies were stopped -----
        Mockito.verify(rollingPolicy, Mockito.times(1)).stop();
        Mockito.verify(triggeringPolicy, Mockito.times(1)).stop();

        // ----- verify the appender is no longer started -----
        assertFalse("Appender should be stopped", appender.isStarted());

        // ----- verify the entry was removed from the collision map -----
        assertThat("Collision map should no longer contain the appender name after stop",
                map, not(hasKey(appender.getName())));
    }
}
