package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.BasicStatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConsoleAppender#start()}.
 */
public class ConsoleAppender_start_3_STest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // Helper to create a ConsoleAppender with a mock Context that supplies
        // a real StatusManager so we can inspect warnings.
        // -----------------------------------------------------------------
        java.util.function.Function<String, ConsoleAppender<?>> factory = (target) -> {
            ConsoleAppender<Object> appender = new ConsoleAppender<>();
            // mock Context and plug a real BasicStatusManager
            Context mockContext = Mockito.mock(Context.class);
            BasicStatusManager sm = new BasicStatusManager();
            Mockito.when(mockContext.getStatusManager()).thenReturn(sm);
            appender.setContext(mockContext);
            // set the target (may be invalid)
            appender.setTarget(target);
            return appender;
        };

        // ---------------------------------------------------------------
        // 1. Valid target: System.out
        // ---------------------------------------------------------------
        ConsoleAppender<?> outAppender = factory.apply("System.out");
        outAppender.start();

        // outputStream is a protected field in OutputStreamAppender
        Field osField = ConsoleAppender.class.getSuperclass().getDeclaredField("outputStream");
        osField.setAccessible(true);
        Object outStream = osField.get(outAppender);
        assertSame("ConsoleAppender with target System.out should use System.out as output stream",
                System.out, outStream);

        // No warning should have been added
        BasicStatusManager outSM = (BasicStatusManager) outAppender.getStatusManager();
        assertTrue("No warnings expected for a valid target", outSM.getCopyOfStatusList().isEmpty());

        // ---------------------------------------------------------------
        // 2. Valid target: System.err
        // ---------------------------------------------------------------
        ConsoleAppender<?> errAppender = factory.apply("System.err");
        errAppender.start();

        Object errStream = osField.get(errAppender);
        assertSame("ConsoleAppender with target System.err should use System.err as output stream",
                System.err, errStream);

        BasicStatusManager errSM = (BasicStatusManager) errAppender.getStatusManager();
        assertTrue("No warnings expected for a valid target", errSM.getCopyOfStatusList().isEmpty());

        // ---------------------------------------------------------------
        // 3. Invalid target – should produce a WarnStatus
        // ---------------------------------------------------------------
        ConsoleAppender<?> badAppender = factory.apply("INVALID_TARGET");
        badAppender.start();

        BasicStatusManager badSM = (BasicStatusManager) badAppender.getStatusManager();
        // there should be exactly one status and it must be a WarnStatus
        assertThat("A warning status should be added for an invalid target",
                badSM.getCopyOfStatusList(),
                Matchers.hasItem(Matchers.instanceOf(WarnStatus.class)));

        // Verify the warning message mentions the unexpected target
        Status warn = badSM.getCopyOfStatusList().stream()
                .filter(s -> s instanceof WarnStatus)
                .findFirst()
                .orElse(null);
        assertNotNull("WarnStatus should be present", warn);
        assertThat(warn.getMessage(), Matchers.containsString("Unexpected target"));
    }
}
