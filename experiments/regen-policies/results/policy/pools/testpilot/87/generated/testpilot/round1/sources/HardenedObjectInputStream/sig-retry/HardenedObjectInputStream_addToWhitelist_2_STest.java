package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link HardenedObjectInputStream#addToWhitelist(java.util.List)}.
 */
public class HardenedObjectInputStream_addToWhitelist_2_STest {

    /**
     * Subclass that exposes the protected {@code addToWhitelist} method.
     */
    private static class TestHardenedObjectInputStream extends HardenedObjectInputStream {
        TestHardenedObjectInputStream() throws IOException {
            // Minimal valid serialization stream header (0xACED0005)
            // The constructor of HardenedObjectInputStream requires a whitelist argument,
            // so we pass an empty one.
            super(new ByteArrayInputStream(new byte[]{
                    (byte) 0xAC, (byte) 0xED, 0x00, 0x05
            }), Collections.emptyList());
        }

        void publicAddToWhitelist(List<String> classes) {
            addToWhitelist(classes);
        }
    }

    @Test
    public void testAddToWhitelist() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – clear the static whitelist and prepare test data
        // --------------------------------------------------------------------
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("authorizedClasses");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> whitelist = (Set<String>) whitelistField.get(null);
        whitelist.clear();

        List<String> toAdd = Arrays.asList(
                "java.lang.String",
                "java.util.ArrayList"
        );

        // --------------------------------------------------------------------
        // Act – invoke the protected method via the public wrapper
        // --------------------------------------------------------------------
        TestHardenedObjectInputStream stream = new TestHardenedObjectInputStream();
        stream.publicAddToWhitelist(toAdd);

        // --------------------------------------------------------------------
        // Assert – the whitelist now contains the added class names
        // --------------------------------------------------------------------
        assertTrue("Whitelist should contain java.lang.String",
                whitelist.contains("java.lang.String"));
        assertTrue("Whitelist should contain java.util.ArrayList",
                whitelist.contains("java.util.ArrayList"));
        assertEquals("Whitelist size should match number of added entries",
                toAdd.size(), whitelist.size());
    }
}
