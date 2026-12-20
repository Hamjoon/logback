package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ElementPath_toStableString_9_SBTest {

    @Test
    public void testToStableString() throws Exception {
        // Create a fresh instance of ElementPath
        ElementPath elementPath = new ElementPath();

        // Access the private 'partList' field and make it accessible
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);

        // ---- Test with a non‑empty list ----
        List<String> parts = Arrays.asList("first", "second", "third");
        partListField.set(elementPath, parts);

        // Access the protected toStableString() method
        Method toStableStringMethod = ElementPath.class.getDeclaredMethod("toStableString");
        toStableStringMethod.setAccessible(true);

        String stableString = (String) toStableStringMethod.invoke(elementPath);
        assertEquals("[first][second][third]", stableString);

        // ---- Test with an empty list ----
        partListField.set(elementPath, Collections.emptyList());
        String emptyStableString = (String) toStableStringMethod.invoke(elementPath);
        assertEquals("", emptyStableString);
    }
}
