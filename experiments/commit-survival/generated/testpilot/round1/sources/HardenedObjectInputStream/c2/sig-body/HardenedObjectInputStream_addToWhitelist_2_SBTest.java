package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests the protected {@code addToWhitelist(List<String>)} method of
 * {@link HardenedObjectInputStream}. The test creates a concrete subclass
 * (required because the class is abstract) and invokes the method directly.
 * Afterwards it uses reflection to inspect the internal whitelist collection
 * and verifies that the supplied class names have been added.
 */
public class HardenedObjectInputStream_addToWhitelist_2_SBTest {

    @Test
    public void testAddToWhitelist() throws IOException, NoSuchFieldException, IllegalAccessException {
        // -----------------------------------------------------------------
        // Arrange: create a minimal concrete instance of HardenedObjectInputStream
        // -----------------------------------------------------------------
        class TestHardenedObjectInputStream extends HardenedObjectInputStream {
            TestHardenedObjectInputStream() throws IOException {
                // an empty stream is sufficient for the constructor
                super(new ByteArrayInputStream(new byte[0]));
            }
        }

        HardenedObjectInputStream stream = new TestHardenedObjectInputStream();

        // -----------------------------------------------------------------
        // Act: add a couple of class names to the whitelist
        // -----------------------------------------------------------------
        List<String> toAdd = Arrays.asList("java.lang.String", "java.util.ArrayList");
        // The method is protected but we are in the same package, so we can call it directly
        stream.addToWhitelist(toAdd);

        // -----------------------------------------------------------------
        // Assert: the internal whitelist now contains the added entries
        // -----------------------------------------------------------------
        // The field name used by HardenedObjectInputStream is "whitelistedClassNames"
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        whitelistField.setAccessible(true);
        Object whitelistObj = whitelistField.get(stream);
        assertNotNull("Whitelist collection should not be null", whitelistObj);
        assertTrue("Whitelist should be a Collection", whitelistObj instanceof Collection);

        @SuppressWarnings("unchecked")
        Collection<String> whitelist = (Collection<String>) whitelistObj;

        // Verify that each class we added is present
        for (String className : toAdd) {
            assertTrue("Whitelist should contain " + className, whitelist.contains(className));
        }

        // Also verify that the size is at least the number of added entries
        assertTrue("Whitelist size should be >= added entries", whitelist.size() >= toAdd.size());
    }
}
