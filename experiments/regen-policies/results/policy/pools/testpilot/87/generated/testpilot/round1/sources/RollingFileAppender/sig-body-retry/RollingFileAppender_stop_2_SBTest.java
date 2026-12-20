package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class RollingFileAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // ----- set up context and map entry that should be removed on stop -----
        ContextBase context = new ContextBase();
        Map<String, FileNamePattern> collisionMap = new HashMap<>();

        // Store the map in the context using the proper Logback utility method.
        // This avoids the need to reference the (non‑public) constant directly.
        ContextUtil.putCollisionMap(context, collisionMap);

        // ----- create the appender -----
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName("testAppender");
        // a dummy file – it will never be written because we never log
        appender.setFile("target/test.log");

        // ----- mock RollingPolicy and TriggeringPolicy -----
        RollingPolicy rollingPolicy = Mockito.mock(RollingPolicy.class);
        @SuppressWarnings("unchecked")
        TriggeringPolicy<Object> triggeringPolicy = (TriggeringPolicy<Object>) Mockito.mock(TriggeringPolicy.class);

        // make start() on the mocks a no‑op so start() on the appender does not fail
        Mockito.doNothing().when(rollingPolicy).start();
        Mockito.doNothing().when(triggeringPolicy).start();

        // inject the mocks
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // ----- put an entry into the collision map that should be removed by stop() -----
        collisionMap.put(appender.getName(), new FileNamePattern("dummy", null));

        // ----- start the appender (makes isStarted() true) -----
        appender.start();
        assertTrue("Appender should be started before stop()", appender.isStarted());
        assertTrue("Collision map must contain the appender name before stop()", collisionMap.containsKey(appender.getName()));

        // ----- invoke stop() -----
        appender.stop();

        // ----- verify post‑conditions -----
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // verify that the policies' stop() methods were called exactly once
        Mockito.verify(rollingPolicy, Mockito.times(1)).stop();
        Mockito.verify(triggeringPolicy, Mockito.times(1)).stop();

        // the entry for this appender must have been removed from the map
        assertFalse("Collision map must no longer contain the appender name after stop()", collisionMap.containsKey(appender.getName()));
    }
}
