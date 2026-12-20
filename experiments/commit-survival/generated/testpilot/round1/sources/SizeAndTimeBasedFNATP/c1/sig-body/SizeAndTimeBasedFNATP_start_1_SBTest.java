package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileFilterUtil;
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
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // maxFileSize is mandatory – give it a non‑null value.
        setField(fnatp, "maxFileSize", new FileSize(10L));

        // dateInCurrentPeriod is used when computing the regex for the current period.
        setField(fnatp, "dateInCurrentPeriod", 0L);

        // --------------------------------------------------------------------
        // 2. Mock the TimeBasedRollingPolicy (tbrp) and its FileNamePattern.
        // --------------------------------------------------------------------
        TimeBasedRollingPolicy<Object> tbrp = mock(TimeBasedRollingPolicy.class);
        // The real field is package‑private, so we set it via reflection.
        setField(fnatp, "tbrp", tbrp);

        // Mock the FileNamePattern that the policy holds.
        FileNamePattern fileNamePattern = mock(FileNamePattern.class);
        // toRegexForFixedDate will be called with the value of dateInCurrentPeriod.
        when(fileNamePattern.toRegexForFixedDate(anyLong())).thenReturn("logs/app-%d{yyyy-MM-dd}.%i.log");
        // The field is also package‑private.
        setField(tbrp, "fileNamePattern", fileNamePattern);

        // --------------------------------------------------------------------
        // 3. Mock the Context – it is only passed to the ArchiveRemover.
        // --------------------------------------------------------------------
        Context context = mock(Context.class);
        setField(fnatp, "context", context);

        // --------------------------------------------------------------------
        // 4. Spy the FNATP to stub out the two protected helper methods.
        // --------------------------------------------------------------------
        SizeAndTimeBasedFNATP<Object> spy = Mockito.spy(fnatp);

        // validateDateAndIntegerTokens() must return true for the start to continue.
        doReturn(true).when(spy).validateDateAndIntegerTokens();

        // createArchiveRemover() must return a mock that we can verify.
        ArchiveRemover mockRemover = mock(ArchiveRemover.class);
        doReturn(mockRemover).when(spy).createArchiveRemover();

        // --------------------------------------------------------------------
        // 5. Invoke start().
        // --------------------------------------------------------------------
        spy.start();

        // --------------------------------------------------------------------
        // 6. Verify the expected interactions and state.
        // --------------------------------------------------------------------
        // The archive remover should have received the context.
        verify(mockRemover, times(1)).setContext(context);

        // No error should have been added – the component must be started.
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
