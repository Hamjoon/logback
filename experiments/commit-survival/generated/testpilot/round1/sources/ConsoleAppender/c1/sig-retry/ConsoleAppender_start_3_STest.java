package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.OutputStream;
import java.util.List;

/**
 * Tests the {@link ConsoleAppender#start()} method.
 *
 * The test verifies two aspects:
 * <ul>
 *   <li>If the {@code target} field is {@code null}, {@code start()} adds a {@link WarnStatus}
 *       with the expected message and defaults the target to {@code System.out}.</li>
 *   <li>The appender is marked as started and its internal {@code outputStream} is set to
 *       {@code System.out}.</li>
 * </ul>
 *
 * <p>In recent Logback versions the {@code target} field is already initialised to
 * {@link ConsoleTarget#SystemOut}.  To reliably test the warning path we explicitly set the
 * field to {@code null} via reflection before invoking {@code start()}.</p>
 */
public class ConsoleAppender_start_3_STest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a fresh ConsoleAppender instance (raw type is sufficient)
        // --------------------------------------------------------------------
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // --------------------------------------------------------------------
        // 2. Force the private 'target' field to null to trigger the warning path.
        // --------------------------------------------------------------------
        Field targetField = ConsoleAppender.class.getDeclaredField("target");
        targetField.setAccessible(true);
        targetField.set(appender, null);

        // --------------------------------------------------------------------
        // 3. Invoke start()
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // 4. Verify that the appender reports being started.
        // --------------------------------------------------------------------
        assertTrue("Appender should be started", appender.isStarted());

        // --------------------------------------------------------------------
        // 5. Verify that a WarnStatus with the expected message was added.
        // --------------------------------------------------------------------
        List<Status> statusList = appender.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = false;
        for (Status s : statusList) {
            if (s instanceof WarnStatus && s.getMessage().contains("Target not set")) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("A WarnStatus about a null target should be present", foundWarn);

        // --------------------------------------------------------------------
        // 6. Verify that the internal outputStream is now System.out.
        // --------------------------------------------------------------------
        // The field is declared in the superclass (OutputStreamAppender)
        Field osField = ConsoleAppender.class.getSuperclass().getDeclaredField("outputStream");
        osField.setAccessible(true);
        OutputStream os = (OutputStream) osField.get(appender);
        assertSame("Output stream should default to System.out", System.out, os);
    }
}
