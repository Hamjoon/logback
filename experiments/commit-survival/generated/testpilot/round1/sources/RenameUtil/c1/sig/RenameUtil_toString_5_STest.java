package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.RolloverFailure;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.FileUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link RenameUtil#toString()}.
 */
public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Create two temporary files to act as source and target.
        File source = File.createTempFile("renameUtilSource", ".tmp");
        File target = File.createTempFile("renameUtilTarget", ".tmp");
        source.deleteOnExit();
        target.deleteOnExit();

        // Try to obtain a constructor that accepts (File, File). If such a constructor
        // does not exist, fall back to the no‑arg constructor and set the fields via reflection.
        RenameUtil renameUtil;
        try {
            Constructor<RenameUtil> ctor = RenameUtil.class.getDeclaredConstructor(File.class, File.class);
            ctor.setAccessible(true);
            renameUtil = ctor.newInstance(source, target);
        } catch (NoSuchMethodException nsme) {
            // No (File,File) ctor – use the default ctor and inject the fields reflectively.
            Constructor<RenameUtil> defaultCtor = RenameUtil.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            renameUtil = defaultCtor.newInstance();

            // The fields are package‑private in the actual Logback source; we set them reflectively.
            java.lang.reflect.Field srcField = RenameUtil.class.getDeclaredField("source");
            srcField.setAccessible(true);
            srcField.set(renameUtil, source);

            java.lang.reflect.Field tgtField = RenameUtil.class.getDeclaredField("target");
            tgtField.setAccessible(true);
            tgtField.set(renameUtil, target);
        }

        // Invoke the method under test.
        String description = renameUtil.toString();

        // Basic sanity checks – the result must be non‑null, non‑empty and contain the file names.
        assertNotNull("toString() must not return null", description);
        assertFalse("toString() must not return an empty string", description.trim().isEmpty());

        // The string representation should mention the class name and the file names.
        assertThat(description, Matchers.allOf(
                Matchers.containsString(RenameUtil.class.getSimpleName()),
                Matchers.containsString(source.getName()),
                Matchers.containsString(target.getName())
        ));
    }
}
