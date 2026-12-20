package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

/**
 * Test for {@link DirectJson#writeRaw(byte[])}.
 *
 * The original test used {@code DirectJson#toString()}, which is not overridden
 * by {@code DirectJson} and therefore returns the default {@code Object}
 * implementation (e.g. {@code ch.qos.logback.core.util.DirectJson@51c668e3}).
 * To verify the written content we retrieve the internal {@code StringBuilder}
 * (or a {@code getJson()} method if it exists) via reflection.
 */
public class DirectJson_writeRaw_9_STest {

    @Test
    public void testWriteRaw() throws Exception {
        // Arrange: create a DirectJson instance and a raw byte array.
        DirectJson directJson = new DirectJson();
        byte[] rawBytes = " \"key\": \"value\" ".getBytes(StandardCharsets.UTF_8);

        // Act: write the raw bytes to the DirectJson instance.
        directJson.writeRaw(rawBytes);

        // Assert: the internal representation must contain exactly the raw data.
        String actual = extractJsonString(directJson);
        assertEquals(" \"key\": \"value\" ", actual);
    }

    /**
     * Extracts the JSON string that {@code DirectJson} has built internally.
     * <p>
     * The implementation first looks for a {@code StringBuilder} field (the
     * typical implementation detail of {@code DirectJson}). If such a field
     * cannot be found, it falls back to a public {@code getJson()} method if it
     * exists. This approach works regardless of the exact internal API of
     * {@code DirectJson} while keeping the test robust.
     *
     * @param directJson the instance under test
     * @return the JSON string that has been written so far
     * @throws Exception if reflection fails
     */
    private static String extractJsonString(DirectJson directJson) throws Exception {
        // 1. Try to locate a StringBuilder field (commonly named "sb", "buf", etc.).
        for (Field field : directJson.getClass().getDeclaredFields()) {
            if (StringBuilder.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                StringBuilder sb = (StringBuilder) field.get(directJson);
                return sb.toString();
            }
        }

        // 2. If no StringBuilder field is present, try a public getter method.
        try {
            Method getJsonMethod = directJson.getClass().getMethod("getJson");
            Object result = getJsonMethod.invoke(directJson);
            return result != null ? result.toString() : null;
        } catch (NoSuchMethodException ignored) {
            // continue to the final fallback
        }

        // 3. As a last resort, use the object's toString() (some implementations may
        //    override it after all). If it still returns the default Object string,
        //    the test will fail, which is appropriate because we cannot verify the
        //    content.
        return directJson.toString();
    }
}
