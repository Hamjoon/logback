package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ElementPath#pop()}.
 */
public class ElementPath_pop_6_SBTest {

    @Test
    public void testPop() throws Exception {
        // Arrange: create a fresh ElementPath and push two parts.
        ElementPath path = new ElementPath();
        path.push("first");
        path.push("second");

        // Verify that two parts are present.
        assertEquals(2, getPartListSize(path));

        // Act: pop once and verify size decreases.
        path.pop();
        assertEquals(1, getPartListSize(path));

        // Act: pop again – list should become empty.
        path.pop();
        assertEquals(0, getPartListSize(path));

        // Act: pop on an already‑empty list – should remain empty and not throw.
        path.pop();
        assertEquals(0, getPartListSize(path));
    }

    /**
     * Uses reflection to obtain the size of the private {@code partList} field
     * inside {@link ElementPath}.
     */
    private static int getPartListSize(ElementPath path) throws Exception {
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> partList = (List<String>) partListField.get(path);
        return partList.size();
    }
}
