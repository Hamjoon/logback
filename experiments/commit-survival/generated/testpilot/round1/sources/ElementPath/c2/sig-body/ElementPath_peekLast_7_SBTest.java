package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#peekLast()}.
 */
public class ElementPath_peekLast_7_SBTest {

    @Test
    public void testPeekLast() throws Exception {
        // Create a fresh ElementPath instance.
        ElementPath elementPath = new ElementPath();

        // Access the private 'partList' field via reflection.
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);

        // Replace the internal list with a controllable one.
        List<String> controlledList = new ArrayList<>();
        partListField.set(elementPath, controlledList);

        // 1. When the list is empty, peekLast() should return null.
        assertThat("peekLast on empty list should be null",
                elementPath.peekLast(), Matchers.nullValue());

        // 2. Add a single element and verify it is returned.
        controlledList.add("root");
        assertThat("peekLast should return the only element",
                elementPath.peekLast(), Matchers.equalTo("root"));

        // 3. Add another element and verify the last one is returned.
        controlledList.add("child");
        assertThat("peekLast should return the last added element",
                elementPath.peekLast(), Matchers.equalTo("child"));

        // 4. Clear the list again and ensure null is returned.
        controlledList.clear();
        assertThat("peekLast after clearing list should be null",
                elementPath.peekLast(), Matchers.nullValue());
    }
}
