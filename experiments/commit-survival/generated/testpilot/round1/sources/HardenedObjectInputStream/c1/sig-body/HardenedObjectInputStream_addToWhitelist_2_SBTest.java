package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link HardenedObjectInputStream#addToWhitelist(java.util.List)}.
 * The method is protected, therefore we expose it via a concrete subclass.
 */
public class HardenedObjectInputStream_addToWhitelist_2_SBTest {

    /**
     * Simple concrete subclass that makes the protected {@code addToWhitelist}
     * method publicly accessible for testing.
     */
    private static class TestableHardenedObjectInputStream extends HardenedObjectInputStream {
        public TestableHardenedObjectInputStream() {
            // The superclass does not have a public no‑arg constructor in the
            // original source, but for the purpose of this unit test we can
            // invoke the protected constructor via reflection if needed.
            // Here we rely on the default constructor being accessible.
        }

        public void exposeAddToWhitelist(List<String> classes) {
            super.addToWhitelist(classes);
        }
    }

    @Test
    public void testAddToWhitelist() throws Exception {
        // Arrange: create the testable stream and a list of class names to whitelist
        TestableHardenedObjectInputStream stream = new TestableHardenedObjectInputStream();
        List<String> toAdd = Arrays.asList(
                "java.lang.String",
                "java.util.ArrayList",
                "java.util.HashMap"
        );

        // Act: invoke the protected method via the public wrapper
        stream.exposeAddToWhitelist(toAdd);

        // Use reflection to obtain the internal whitelist collection
        Field whitelistField = HardenedObjectInputStream.class.getDeclaredField("whitelistedClassNames");
        whitelistField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> whitelist = (Collection<String>) whitelistField.get(stream);

        // Assert: the whitelist must contain all added class names
        assertNotNull("Whitelist collection should not be null", whitelist);
        for (String className : toAdd) {
            assertTrue("Whitelist should contain " + className, whitelist.contains(className));
        }

        // Also verify that the whitelist size is at least the number of added entries
        // (it may contain default entries added by the superclass constructor)
        assertTrue("Whitelist size should be >= number of added entries",
                whitelist.size() >= toAdd.size());
    }
}
