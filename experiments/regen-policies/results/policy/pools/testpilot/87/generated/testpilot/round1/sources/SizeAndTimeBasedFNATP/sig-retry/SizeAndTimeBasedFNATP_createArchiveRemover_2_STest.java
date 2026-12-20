package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.ArchiveRemover;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_createArchiveRemover_2_STest {

    /**
     * Verify that {@code SizeAndTimeBasedFNATP#createArchiveRemover()} returns a
     * {@link SizeAndTimeBasedArchiveRemover} whose internal configuration mirrors the
     * settings of the enclosing {@link SizeAndTimeBasedFNATP} instance.
     */
    @Test
    public void testCreateArchiveRemover() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a minimal but fully‑configured SizeAndTimeBasedFNATP
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // a simple pattern that includes date, index and compression suffix
        FileNamePattern fileNamePattern = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.gz", context);

        // expose the protected method via an anonymous subclass
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<Object>() {
            ArchiveRemover exposeCreateArchiveRemover() {
                return super.createArchiveRemover();
            }
        };

        fnatp.setContext(context);
        fnatp.setFileNamePattern(fileNamePattern);

        // The public setters used in the original test are not present in the
        // version of Logback that the kata is compiled against.  We therefore
        // set the required fields reflectively.
        setPrivateField(fnatp, "maxHistory", 5);
        setPrivateField(fnatp, "totalSizeCap", FileSize.valueOf("20MB"));
        setPrivateField(fnatp, "compressionMode", CompressionMode.GZ);
        setPrivateField(fnatp, "cleanHistoryOnStart", true);

        // ------------------------------------------------------------
        // 2. Invoke the method under test
        // ------------------------------------------------------------
        ArchiveRemover remover = fnatp.exposeCreateArchiveRemover();

        // ------------------------------------------------------------
        // 3. Basic type check
        // ------------------------------------------------------------
        assertTrue("Returned remover should be a SizeAndTimeBasedArchiveRemover",
                remover instanceof SizeAndTimeBasedArchiveRemover);

        // ------------------------------------------------------------
        // 4. Reflectively verify that the remover captured the FNATP's state
        // ------------------------------------------------------------
        Class<?> removerClass = remover.getClass();

        Field maxHistoryField = removerClass.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        assertEquals("maxHistory should be propagated", 5, maxHistoryField.getInt(remover));

        Field totalSizeCapField = removerClass.getDeclaredField("totalSizeCap");
        totalSizeCapField.setAccessible(true);
        assertEquals("totalSizeCap should be propagated",
                FileSize.valueOf("20MB"),
                totalSizeCapField.get(remover));

        Field compressionModeField = removerClass.getDeclaredField("compressionMode");
        compressionModeField.setAccessible(true);
        assertEquals("compressionMode should be propagated",
                CompressionMode.GZ,
                compressionModeField.get(remover));

        Field cleanHistoryField = removerClass.getDeclaredField("cleanHistoryOnStart");
        cleanHistoryField.setAccessible(true);
        assertTrue("cleanHistoryOnStart should be propagated",
                cleanHistoryField.getBoolean(remover));

        Field patternField = removerClass.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        assertSame("fileNamePattern should be the same instance",
                fileNamePattern,
                patternField.get(remover));
    }

    /**
     * Helper that sets a private (or protected) field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
