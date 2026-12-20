package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link ContextUtil#addGroovyPackages(List)}.
 *
 * The test verifies that the method never removes existing entries from the supplied list
 * and that, when Groovy‑related packages are added, they appear as non‑empty, dot‑separated
 * package names.
 */
public class ContextUtil_addGroovyPackages_4_STest {

    @Test
    public void testAddGroovyPackages() {
        // Prepare a list with a known entry.
        List<String> frameworkPackages = new ArrayList<>(Arrays.asList("org.example"));
        int originalSize = frameworkPackages.size();

        // Create an instance of ContextUtil (addGroovyPackages is an instance method).
        ContextUtil contextUtil = new ContextUtil();

        // Invoke the method under test.
        contextUtil.addGroovyPackages(frameworkPackages);

        // 1. Existing entries must still be present.
        assertTrue("Original package must remain in the list",
                frameworkPackages.contains("org.example"));

        // 2. The list size must be at least the original size (no elements removed).
        assertTrue("List size must not shrink", frameworkPackages.size() >= originalSize);

        // 3. If new packages were added, they should look like valid Java package names.
        if (frameworkPackages.size() > originalSize) {
            // Extract the newly added elements.
            List<String> added = frameworkPackages.subList(originalSize, frameworkPackages.size());
            for (String pkg : added) {
                assertNotNull("Added package must not be null", pkg);
                assertFalse("Added package must not be empty", pkg.isEmpty());
                // Simple validation: must contain at least one dot and start with a letter or underscore.
                assertThat("Added package should resemble a Java package name",
                        pkg, Matchers.matchesPattern("[a-zA-Z_][\\w]*\\.[\\w\\.]*"));
            }
        }
    }
}
