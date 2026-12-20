package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;
import java.io.ByteArrayInputStream;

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
        /**
         * Calls a super‑constructor that accepts an {@link java.io.InputStream}
         * and an initial whitelist. We provide an empty stream and an empty
         * whitelist because the test only cares about the {@code addToWhitelist}
         * behaviour.
         */
        public TestableHardenedObjectInputStream() {
            super(new ByteArrayInputStream(new byte[0]), Collections.emptyList());
        }

        /** Exposes the protected method for the test. */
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
