package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_createArchiveRemover_2_STest {

    @Test
    public void testCreateArchiveRemover() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a SizeAndTimeBasedFNATP instance and configure it.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();

        // The FNATP does not expose public setters for its configuration.
        // We therefore set the required fields via reflection.
        String pattern = "logs/app-%d{yyyy-MM-dd}.%i.log.gz";

        setField(fnatp, "fileNamePattern", pattern);
        setField(fnatp, "maxHistory", 5);
        setField(fnatp, "totalSizeCap", FileSize.valueOf("20MB"));
        setField(fnatp, "compressionMode", CompressionMode.GZ);
        setField(fnatp, "cleanHistoryOnStart", true);
        setField(fnatp, "parentRawFileProperty", "parentRawFile");

        // -----------------------------------------------------------------
        // 2. Invoke the protected createArchiveRemover() via reflection.
        // -----------------------------------------------------------------
        Method createArchiveRemover = SizeAndTimeBasedFNATP.class
                .getDeclaredMethod("createArchiveRemover");
        createArchiveRemover.setAccessible(true);
        ArchiveRemover remover = (ArchiveRemover) createArchiveRemover.invoke(fnatp);

        // -----------------------------------------------------------------
        // 3. Verify that the returned remover is of the expected concrete type.
        // -----------------------------------------------------------------
        assertTrue("Expected a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);
        SizeAndTimeBasedArchiveRemover sizeRemover = (SizeAndTimeBasedArchiveRemover) remover;

        // -----------------------------------------------------------------
        // 4. Verify that the remover received the same configuration values.
        // -----------------------------------------------------------------
        assertEquals("maxHistory not propagated", 5, sizeRemover.getMaxHistory());
        assertEquals("totalSizeCap not propagated",
                FileSize.valueOf("20MB"), sizeRemover.getTotalSizeCap());
        assertEquals("compressionMode not propagated",
                CompressionMode.GZ, sizeRemover.getCompressionMode());
        assertTrue("cleanHistoryOnStart not propagated",
                sizeRemover.isCleanHistoryOnStart());
        assertEquals("parentRawFileProperty not propagated",
                "parentRawFile", sizeRemover.getParentRawFileProperty());
        assertEquals("fileNamePattern not propagated",
                pattern, sizeRemover.getFileNamePattern());
    }

    /**
     * Helper that sets a (possibly private) field on the given target object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = findField(target.getClass(), fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Walks the class hierarchy to locate a field with the given name.
     */
    private static Field findField(Class<?> clazz, String fieldName) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + clazz);
    }
}
