package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link HardenedObjectInputStream#addToWhitelist(java.util.List)}.
 */
public class HardenedObjectInputStream_addToWhitelist_2_STest {

    @Test
    public void testAddToWhitelist() throws Exception {
        // Create a minimal instance (the stream will never be used for actual deserialization)
        HardenedObjectInputStream stream = new HardenedObjectInputStream(
                new ByteArrayInputStream(new byte[0]),
                Collections.emptyList()
        );

        // Access the private static whitelist field via reflection
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("authorizedClasses");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> whitelist = (Set<String>) whitelistField.get(null);

        // Remember the original size and ensure the test class name is not already present
        int originalSize = whitelist.size();
        String testClassName = "com.example.Foo";
        whitelist.remove(testClassName); // clean any previous residue

        // Prepare the list to add and invoke the protected method (allowed because we are in the same package)
        List<String> toAdd = Collections.singletonList(testClassName);
        stream.addToWhitelist(toAdd);

        // Verify that the class name was added and the size increased by exactly one
        assertTrue("Whitelist should contain the newly added class name", whitelist.contains(testClassName));
        assertEquals("Whitelist size should have increased by one", originalSize + 1, whitelist.size());

        // Clean up: remove the test entry so other tests are not affected
        whitelist.remove(testClassName);
    }
}
