package ch.qos.logback.core.rolling.helper;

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

        // Obtain the (File,File) constructor – this is the constructor used by Logback.
        Constructor<RenameUtil> ctor = RenameUtil.class.getDeclaredConstructor(File.class, File.class);
        ctor.setAccessible(true);
        RenameUtil renameUtil = ctor.newInstance(source, target);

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
