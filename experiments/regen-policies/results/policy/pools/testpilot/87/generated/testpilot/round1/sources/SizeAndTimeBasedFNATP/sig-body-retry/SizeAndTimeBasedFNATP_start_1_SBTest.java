package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.DefaultInvocationGate;
import ch.qos.logback.core.util.InvocationGate;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Date;

/**
 * Tests the {@link SizeAndTimeBasedFNATP#start()} method.
 */
public class SizeAndTimeBasedFNATP_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a SizeAndTimeBasedFNATP instance that returns a mock
        //    ArchiveRemover so we can verify interactions.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<Object>() {
            @Override
            protected ArchiveRemover createArchiveRemover() {
                // Return a mock that we can later inspect.
                return Mockito.mock(ArchiveRemover.class);
            }
        };

        // -----------------------------------------------------------------
        // 2. Prepare the required collaborators and inject them via reflection.
        // -----------------------------------------------------------------
        // Mock Context (used only for setting on the ArchiveRemover)
        Context mockContext = Mockito.mock(Context.class);
        fnatp.setContext(mockContext);

        // Set mandatory maxFileSize property.
        setField(fnatp, "maxFileSize", FileSize.valueOf("10MB"));

        // Mock TimeBasedRollingPolicy and its FileNamePattern.
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        // The regex returned must contain a '/' so that FileFilterUtil.afterLastSlash
        // can be exercised; we keep it simple.
        Mockito.when(mockPattern.toRegexForFixedDate(Mockito.any(Date.class)))
                .thenReturn("logs/app-%d{yyyy-MM-dd}.%i.log");
        // Inject the mock pattern into the mocked policy.
        setField(mockTbrp, "fileNamePattern", mockPattern);
        // Inject the mocked policy into the FNATP.
        setField(fnatp, "tbrp", mockTbrp);

        // Set the date that represents the current period.
        setField(fnatp, "dateInCurrentPeriod", new Date());

        // -----------------------------------------------------------------
        // 3. Invoke start().
        // -----------------------------------------------------------------
        fnatp.start();

        // -----------------------------------------------------------------
        // 4. Verify the expected state after a successful start.
        // -----------------------------------------------------------------
        // a) The component should be marked as started.
        assertTrue("FNATP should be started", fnatp.isStarted());

        // b) An ArchiveRemover must have been created and stored.
        ArchiveRemover remover = (ArchiveRemover) getField(fnatp, "archiveRemover");
        assertNotNull("ArchiveRemover should have been created", remover);

        // c) The remover must have received the same context we supplied.
        Mockito.verify(remover).setContext(mockContext);

        // d) No error or warning messages should have been added.
        // (SizeAndTimeBasedFNATP extends ContextAwareBase, which stores status messages.
        //  We simply assert that the error flag is not set.)
        assertTrue("Component should be error‑free after start", fnatp.isErrorFree());
    }

    // -----------------------------------------------------------------
    // Helper methods for reflective field access.
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
