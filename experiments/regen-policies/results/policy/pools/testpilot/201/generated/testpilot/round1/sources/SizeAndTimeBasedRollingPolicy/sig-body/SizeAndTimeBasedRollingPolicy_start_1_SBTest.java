package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFileNamingAndTriggeringPolicy;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicy_start_1_SBTest {

    /**
     * A thin subclass that captures calls to {@code addError}/{@code addInfo}
     * and exposes the protected {@code timeBasedFileNamingAndTriggeringPolicy}
     * field for assertions.
     */
    private static class TestPolicy extends SizeAndTimeBasedRollingPolicy<Object> {
        final List<String> errors = new ArrayList<>();
        final List<String> infos = new ArrayList<>();

        @Override
        protected void addError(String msg) {
            errors.add(msg);
        }

        @Override
        protected void addInfo(String msg) {
            infos.add(msg);
        }

        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFileNamingAndTriggeringPolicy<Object> getInternalPolicy() {
            return (SizeAndTimeBasedFileNamingAndTriggeringPolicy<Object>) this.timeBasedFileNamingAndTriggeringPolicy;
        }
    }

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // 1. maxFileSize == null  →  should add an error and abort early.
        // --------------------------------------------------------------------
        TestPolicy p1 = new TestPolicy();
        // No maxFileSize set – default is null.
        p1.start();

        assertEquals(1, p1.errors.size());
        assertTrue(p1.errors.get(0).contains("maxFileSize property is mandatory"));
        // Because we returned early, the internal policy must still be null.
        assertNull(p1.getInternalPolicy());

        // --------------------------------------------------------------------
        // 2. maxFileSize set, but totalSizeCap smaller than maxFileSize.
        //    Expect a second error about the nonsensical size cap.
        // --------------------------------------------------------------------
        TestPolicy p2 = new TestPolicy();

        // Set maxFileSize = 10 MB
        setField(p2, "maxFileSize", FileSize.valueOf("10MB"));
        // Set totalSizeCap = 5 MB (smaller than maxFileSize)
        setField(p2, "totalSizeCap", FileSize.valueOf("5MB"));
        // Ensure the policy thinks the total size cap is bounded.
        // (isUnboundedTotalSizeCap() returns true when totalSizeCap == null)
        // By setting a non‑null totalSizeCap we make it bounded.

        p2.start();

        // Two errors: first for maxFileSize (now satisfied, so no error),
        // second for totalSizeCap being too small.
        assertEquals(1, p2.errors.size());
        assertTrue(p2.errors.get(0).contains("totalSizeCap"));
        // The internal policy must have been created despite the error,
        // because the error occurs after the policy is instantiated.
        SizeAndTimeBasedFileNamingAndTriggeringPolicy<Object> internal = p2.getInternalPolicy();
        assertNotNull(internal);
        // Verify that the internal policy received the maxFileSize we set.
        FileSize internalMax = (FileSize) getField(internal, "maxFileSize");
        assertEquals(FileSize.valueOf("10MB"), internalMax);
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Utility to read a (possibly private) field via reflection.
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Walks the class hierarchy to locate a field.
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
