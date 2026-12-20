package ch.qos.logback.core.rolling.helper;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RenameUtil_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a RenameUtil instance and set its fields via reflection
        RenameUtil renameUtil = new RenameUtil();

        // The fields in RenameUtil are package‑private (or private) and do not have public setters,
        // therefore we set them directly using reflection.
        setField(renameUtil, "sourceFileName", "source.log");
        setField(renameUtil, "targetFileName", "target.log");
        setField(renameUtil, "renamePattern", "log.%i.txt");

        // Act: obtain the string representation
        String result = renameUtil.toString();

        // Assert: the result should contain the class name and the configured values
        assertThat(result, allOf(
                startsWith("RenameUtil["),
                containsString("sourceFileName=source.log"),
                containsString("targetFileName=target.log"),
                containsString("renamePattern=log.%i.txt"),
                endsWith("]")
        ));
    }

    /**
     * Helper that sets a field (even if it is private) on the given object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
