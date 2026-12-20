package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link ElementPath#toStableString()}.
 *
 * The original test tried to assign an {@code Arrays$ArrayList} (the list
 * returned by {@code Arrays.asList}) to the {@code partList} field, which is
 * declared as an {@code java.util.ArrayList}.  Because the concrete types do
 * not match, reflection throws an {@code IllegalArgumentException}.  The fix
 * creates a mutable {@code ArrayList} instance that matches the field type.
 */
public class ElementPath_toStableString_9_SBTest {

    @Test
    public void testToStableString() throws Exception {
        // Create a fresh instance of ElementPath
        ElementPath elementPath = new ElementPath();

        // Access the private 'partList' field and make it accessible
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);

        // ---- Test with a non‑empty list ----
        List<String> parts = new ArrayList<>(Arrays.asList("first", "second", "third"));
        partListField.set(elementPath, parts);

        // Access the protected toStableString() method
        Method toStableStringMethod = ElementPath.class.getDeclaredMethod("toStableString");
        toStableStringMethod.setAccessible(true);

        String stableString = (String) toStableStringMethod.invoke(elementPath);
        assertEquals("[first][second][third]", stableString);

        // ---- Test with an empty list ----
        partListField.set(elementPath, new ArrayList<String>());
        String emptyStableString = (String) toStableStringMethod.invoke(elementPath);
        assertEquals("", emptyStableString);
    }
}
