package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code start()} method of {@link SizeAndTimeBasedFNATP}.
 */
public class SizeAndTimeBasedFNATP_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create the FNATP instance and prepare the minimal required state.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<Object>() {
            // will be overridden later with a mock
            @Override
            protected ArchiveRemover createArchiveRemover() {
                // placeholder – will be replaced by a spy in the test body
                return super.createArchiveRemover();
            }
        };

        // maxFileSize is mandatory – give it a non‑null value.
        setField(fnatp, "maxFileSize", new FileSize(10L));

        // dateInCurrentPeriod is used when computing the regex for the current period.
        setField(fnatp, "dateInCurrentPeriod", 0L);

        // --------------------------------------------------------------------
        // 2. Mock the TimeBasedRollingPolicy (tbrp) and its FileNamePattern.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> tbrp = mock(TimeBasedRollingPolicy.class);
        setField(fnatp, "tbrp", tbrp);

        // Mock the FileNamePattern that the policy holds.
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        // toRegexForFixedDate will be called with the value of dateInCurrentPeriod.
        when(fileNamePattern.toRegexForFixedDate(anyLong()))
                .thenReturn("logs/app-%d{yyyy-MM-dd}.%i.log");
        setField(tbrp, "fileNamePattern", fileNamePattern);

        // --------------------------------------------------------------------
        // 3. Mock the Context – it is only passed to the ArchiveRemover.
        // --------------------------------------------------------------------
        Context context = mock(Context.class);
        setField(fnatp, "context", context);

        // --------------------------------------------------------------------
        // 4. Prepare a mock ArchiveRemover and make the FNATP return it.
        // --------------------------------------------------------------------
        ArchiveRemover mockRemover = mock(ArchiveRemover.class);
        // Create a spy so we can override the protected createArchiveRemover()
        // method without touching private members.
        SizeAndTimeBasedFNATP<Object> spy = Mockito.spy(fnatp);
        doReturn(mockRemover).when(spy).createArchiveRemover();

        // --------------------------------------------------------------------
        // 5. Invoke start().
        // --------------------------------------------------------------------
        spy.start();

        // --------------------------------------------------------------------
        // 6. Verify the expected interactions and state.
        // --------------------------------------------------------------------
        verify(mockRemover, times(1)).setContext(context);

        // The 'started' flag is package‑private; we read it via reflection.
        boolean started = (boolean) getField(spy, "started");
        assertTrue("FNATP should be marked as started", started);
    }

    // ------------------------------------------------------------------------
    // Helper reflection utilities (kept private to avoid polluting the test API)
    // ------------------------------------------------------------------------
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
