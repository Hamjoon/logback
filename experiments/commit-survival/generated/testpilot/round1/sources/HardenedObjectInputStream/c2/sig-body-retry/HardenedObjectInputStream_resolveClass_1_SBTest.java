package ch.qos.logback.core.net;

import ch.qos.logback.core.net.HardenedObjectInputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectStreamClass;
import java.util.Collections;

/**
 * Tests for {@link HardenedObjectInputStream#resolveClass(ObjectStreamClass)}.
 */
public class HardenedObjectInputStream_resolveClass_1_SBTest {

    @Test
    public void testResolveClass() throws Exception {
        // A concrete subclass that exposes the protected resolveClass method
        // and provides a deterministic whitelist implementation.
        class TestHardenedObjectInputStream extends HardenedObjectInputStream {
            TestHardenedObjectInputStream() throws IOException {
                // The superclass requires a whitelist; we pass an empty one because
                // we override isWhitelisted to provide our own logic.
                super(new ByteArrayInputStream(new byte[0]), Collections.emptyList());
            }

            @Override
            protected boolean isWhitelisted(String className) {
                // Only java.lang.String is allowed for this test.
                return "java.lang.String".equals(className);
            }

            public Class<?> resolveClassPublic(ObjectStreamClass desc) throws IOException, ClassNotFoundException {
                return super.resolveClass(desc);
            }
        }

        TestHardenedObjectInputStream stream = new TestHardenedObjectInputStream();

        // Positive case: whitelisted class (java.lang.String)
        ObjectStreamClass stringDesc = ObjectStreamClass.lookup(String.class);
        Class<?> resolvedString = stream.resolveClassPublic(stringDesc);
        assertEquals("Whitelisted class should resolve to String.class", String.class, resolvedString);

        // Negative case: non‑whitelisted class (java.lang.Integer)
        ObjectStreamClass integerDesc = ObjectStreamClass.lookup(Integer.class);
        try {
            stream.resolveClassPublic(integerDesc);
            fail("Expected InvalidClassException for non‑whitelisted class");
        } catch (InvalidClassException e) {
            // Verify that the exception message contains the expected text.
            assertThat(e.getMessage(), Matchers.containsString("Unauthorized deserialization attempt"));
            // Also verify that the class name reported matches the attempted class.
            assertThat(e.getMessage(), Matchers.containsString(integerDesc.getName()));
        }
    }
}
