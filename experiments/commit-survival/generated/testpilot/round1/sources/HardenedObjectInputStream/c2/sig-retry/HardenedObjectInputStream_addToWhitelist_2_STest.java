package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link HardenedObjectInputStream#addToWhitelist(java.util.List)}.
 */
public class HardenedObjectInputStream_addToWhitelist_2_STest {

    /**
     * Verifies that {@code addToWhitelist} correctly appends the supplied class names
     * to the internal whitelist used by {@link HardenedObjectInputStream}.
     */
    @Test
    public void testAddToWhitelist() throws Exception {
        // Minimal valid Java serialization stream header (STREAM_MAGIC + STREAM_VERSION)
        byte[] streamHeader = new byte[] { (byte) 0xAC, (byte) 0xED, 0x00, 0x05 };
        InputStream bais = new ByteArrayInputStream(streamHeader);

        // Use the constructor that accepts an InputStream and an initial whitelist (empty here)
        HardenedObjectInputStream stream = new HardenedObjectInputStream(bais, Collections.emptyList());

        // Access the internal whitelist (named "authorizedClasses" in the current Logback version)
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("authorizedClasses");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> whitelist = (List<String>) whitelistField.get(stream);

        // Capture the initial size of the whitelist.
        int initialSize = whitelist.size();

        // Classes we want to add to the whitelist.
        List<String> toAdd = Arrays.asList("java.lang.String", "java.util.ArrayList");

        // Invoke the protected addToWhitelist method via reflection.
        Method addMethod = HardenedObjectInputStream.class
                .getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(stream, toAdd);

        // Verify that all added class names are now present.
        assertTrue("Whitelist should contain all newly added classes",
                whitelist.containsAll(toAdd));

        // Verify that the size increased exactly by the number of added entries.
        assertEquals("Whitelist size should increase by the number of added entries",
                initialSize + toAdd.size(), whitelist.size());
    }
}
