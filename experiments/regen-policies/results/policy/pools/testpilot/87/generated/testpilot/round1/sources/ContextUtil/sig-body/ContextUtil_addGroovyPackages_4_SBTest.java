package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ContextUtil#addGroovyPackages(List)}.
 */
public class ContextUtil_addGroovyPackages_4_SBTest {

    @Test
    public void testAddGroovyPackages() {
        // Arrange: an empty list that will receive the Groovy runtime package
        List<String> packages = new ArrayList<>();

        // Act: invoke the method under test
        ContextUtil.addGroovyPackages(packages);

        // Assert: the list now contains exactly the Groovy runtime package
        assertEquals("The list should contain exactly one element after addition", 1, packages.size());
        assertThat(packages, Matchers.contains(ContextUtil.GROOVY_RUNTIME_PACKAGE));

        // Act again with a pre‑populated list to ensure the method appends rather than replaces
        packages.add("some.other.package");
        ContextUtil.addGroovyPackages(packages);

        // Assert: the Groovy package is still present and the original element is untouched
        assertEquals("The list should now contain three elements", 3, packages.size());
        assertThat(packages, Matchers.hasItem(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertThat(packages, Matchers.hasItem("some.other.package"));
    }
}
