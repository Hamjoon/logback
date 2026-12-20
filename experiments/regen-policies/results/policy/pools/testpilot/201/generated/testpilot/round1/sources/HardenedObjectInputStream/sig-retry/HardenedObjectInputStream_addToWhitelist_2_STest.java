package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code addToWhitelist(List<String>)} method of
 * {@link HardenedObjectInputStream}.
 */
public class HardenedObjectInputStream_addToWhitelist_2_STest {

    @Test
    public void testAddToWhitelist() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a HardenedObjectInputStream instance with an empty
        //           underlying stream (we never deserialize in this test).
        // -----------------------------------------------------------------
        HardenedObjectInputStream stream = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]), new String[0]) {
            // No extra behaviour needed – we just need an instance.
        };

        // -----------------------------------------------------------------
        // Use reflection to obtain the private "authorizedClasses" field.
        // -----------------------------------------------------------------
        Field whitelistField = HardenedObjectInputStream.class
                .getDeclaredField("authorizedClasses");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> whitelistBefore = (List<String>) whitelistField.get(stream);
        int sizeBefore = whitelistBefore.size();

        // -----------------------------------------------------------------
        // Act – invoke the protected addToWhitelist method with a test list.
        // -----------------------------------------------------------------
        List<String> toAdd = new ArrayList<>();
        toAdd.add("com.example.Foo");
        toAdd.add("org.sample.Bar");

        Method addMethod = HardenedObjectInputStream.class
                .getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(stream, toAdd);

        // -----------------------------------------------------------------
        // Assert – the internal whitelist now contains the newly added entries.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<String> whitelistAfter = (List<String>) whitelistField.get(stream);
        assertEquals("Whitelist size should increase by the number of added entries",
                sizeBefore + toAdd.size(), whitelistAfter.size());

        // each added class must be present
        for (String cls : toAdd) {
            assertThat("Whitelist should contain added class " + cls,
                    whitelistAfter, Matchers.hasItem(cls));
        }
    }
}
