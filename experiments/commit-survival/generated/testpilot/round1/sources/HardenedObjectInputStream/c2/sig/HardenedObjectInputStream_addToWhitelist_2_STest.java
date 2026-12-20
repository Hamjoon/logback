package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Method;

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
        ByteArrayInputStream bais = new ByteArrayInputStream(streamHeader);

        // Create an anonymous subclass that exposes the protected whitelist field.
        HardenedObjectInputStream stream = new HardenedObjectInputStream(bais) {
            List<String> getAuthorizedClasses() {
                return this.authorizedClasses;
            }
        };

        // Capture the initial size of the whitelist.
        int initialSize = stream.getAuthorizedClasses().size();

        // Classes we want to add to the whitelist.
        List<String> toAdd = Arrays.asList("java.lang.String", "java.util.ArrayList");

        // Invoke the protected addToWhitelist method via reflection.
        Method addMethod = HardenedObjectInputStream.class
                .getDeclaredMethod("addToWhitelist", List.class);
        addMethod.setAccessible(true);
        addMethod.invoke(stream, toAdd);

        // Retrieve the updated whitelist.
        List<String> updatedWhitelist = stream.getAuthorizedClasses();

        // Verify that all added class names are now present.
        assertTrue("Whitelist should contain all newly added classes",
                updatedWhitelist.containsAll(toAdd));

        // Verify that the size increased exactly by the number of added entries.
        assertEquals("Whitelist size should increase by the number of added entries",
                initialSize + toAdd.size(), updatedWhitelist.size());
    }
}
