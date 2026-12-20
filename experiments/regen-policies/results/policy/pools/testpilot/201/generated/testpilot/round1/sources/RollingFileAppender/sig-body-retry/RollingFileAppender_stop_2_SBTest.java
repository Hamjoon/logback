package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.rolling.RollingPolicy;
import ch.qos.logback.core.rolling.TriggeringPolicy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Map;

/**
 * Tests the {@link RollingFileAppender#stop()} method.
 */
public class RollingFileAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // ------------------------------------------------------------
        // Set up a Logback context with a filename‑pattern collision map
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // Obtain (or create) the collision map via ContextUtil – this avoids
        // the need for the now‑missing CoreConstants.FILENAME_PATTERN_COLLISION_MAP
        Map<String, FileNamePattern> collisionMap = ContextUtil.getFilenamePatternCollisionMap(context);
        String appenderName = "myAppender";
        collisionMap.put(appenderName, Mockito.mock(FileNamePattern.class));

        // ------------------------------------------------------------
        // Create the appender and inject mocked policies
        // ------------------------------------------------------------
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName(appenderName);
        appender.setFile("target/rolling_test.log");

        RollingPolicy rollingPolicy = Mockito.mock(RollingPolicy.class);
        TriggeringPolicy triggeringPolicy = Mockito.mock(TriggeringPolicy.class);

        // The real start() method will call a few void setters on the mocks;
        // Mockito's default behaviour (do nothing) is sufficient.
        appender.setRollingPolicy(rollingPolicy);
        appender.setTriggeringPolicy(triggeringPolicy);

        // ------------------------------------------------------------
        // Start the appender – this should mark it as started
        // ------------------------------------------------------------
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Verify that the collision map contains the entry before stop()
        assertTrue("Collision map must contain the appender name before stop",
                collisionMap.containsKey(appenderName));

        // ------------------------------------------------------------
        // Invoke stop()
        // ------------------------------------------------------------
        appender.stop();

        // ------------------------------------------------------------
        // Verify interactions and state after stop()
        // ------------------------------------------------------------
        // The appender must have called stop() on both policies
        Mockito.verify(rollingPolicy, Mockito.times(1)).stop();
        Mockito.verify(triggeringPolicy, Mockito.times(1)).stop();

        // The appender must be marked as not started
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // The entry must have been removed from the collision map
        assertFalse("Collision map must no longer contain the appender name after stop",
                collisionMap.containsKey(appenderName));

        // Also ensure that the map itself is still present (stop() only removes the key)
        assertNotNull("Collision map should still be present in the context",
                ContextUtil.getFilenamePatternCollisionMap(context));
    }
}
