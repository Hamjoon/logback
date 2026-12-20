package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ContextUtil#addGroovyPackages(List)}.
 *
 * The test verifies two behaviours that are guaranteed regardless of whether Groovy
 * is present on the class‑path:
 *
 * 1. The method never adds {@code null} entries.
 * 2. The method is idempotent – invoking it a second time does not introduce duplicate
 *    package names.
 *
 * If Groovy is available the list will contain package names that start with
 * {@code "groovy"}; if it is not available the list will remain unchanged.
 */
public class ContextUtil_addGroovyPackages_4_STest {

    @Test
    public void testAddGroovyPackages() {
        // Arrange: an empty list that will receive framework package names
        List<String> packages = new ArrayList<>();

        // ContextUtil instance – addGroovyPackages is an instance method
        ContextUtil contextUtil = new ContextUtil();

        // Act: invoke the method twice to check idempotence
        contextUtil.addGroovyPackages(packages);
        int sizeAfterFirstCall = packages.size();

        contextUtil.addGroovyPackages(packages);
        int sizeAfterSecondCall = packages.size();

        // Assert: size must be unchanged after the second invocation
        assertEquals("addGroovyPackages should be idempotent", sizeAfterFirstCall, sizeAfterSecondCall);

        // Assert: no null entries were added
        assertThat("Package list must not contain null elements", packages, everyItem(notNullValue()));

        // If Groovy is on the class‑path we expect at least one package that starts with "groovy"
        // If Groovy is absent the list will be empty – both situations satisfy the contract.
        if (!packages.isEmpty()) {
            assertThat("All added packages should start with \"groovy\"",
                    packages, everyItem(startsWith("groovy")));
        }
    }
}
