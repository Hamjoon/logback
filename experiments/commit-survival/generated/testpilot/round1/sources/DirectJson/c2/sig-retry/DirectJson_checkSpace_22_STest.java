package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Array;

/**
 * Fixed test for {@link DirectJson#checkSpace(int)}.
 *
 * The original test failed because the internal buffer field of {@link DirectJson}
 * is not named {@code "buf"} in the current Logback version.  Instead of relying on a
 * hard‑coded field name we locate the first {@code char[]} field via reflection.
 */
public class DirectJson_checkSpace_22_STest {

    @Test
    public void testCheckSpace() throws Exception {
        // Create a DirectJson instance using the default constructor
        DirectJson directJson = new DirectJson();

        // Locate the internal char[] buffer field (its name may vary across versions)
        Field bufField = null;
        for (Field f : DirectJson.class.getDeclaredFields()) {
            if (f.getType().isArray() && f.getType().getComponentType() == char.class) {
                bufField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the internal char[] buffer field in DirectJson", bufField);
        bufField.setAccessible(true);

        // Capture the initial capacity
        Object initialBuf = bufField.get(directJson);
        int initialCapacity = Array.getLength(initialBuf);

        // Request more space than currently available to force an expansion
        int requestSize = initialCapacity + 5;
        directJson.checkSpace(requestSize);

        // Verify that the internal buffer has grown
        Object expandedBuf = bufField.get(directJson);
        int expandedCapacity = Array.getLength(expandedBuf);
        assertThat(expandedCapacity, Matchers.greaterThan(initialCapacity));

        // Now request a small amount of space that should already be available
        int beforeNoChange = expandedCapacity;
        directJson.checkSpace(1);

        // Verify that the buffer size remains unchanged
        int afterNoChange = Array.getLength(bufField.get(directJson));
        assertThat(afterNoChange, Matchers.equalTo(beforeNoChange));
    }
}
