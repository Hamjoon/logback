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
        // Arrange: an empty list that will receive the Groovy runtime package(s)
        List<String> packages = new ArrayList<>();

        // Act: invoke the method under test on an instance of ContextUtil
        ContextUtil contextUtil = new ContextUtil();
        contextUtil.addGroovyPackages(packages);

        // Assert: the list now contains the Groovy runtime package (size may be >1 depending on implementation)
        assertThat("The list should contain the Groovy runtime package after the first call",
                packages, Matchers.hasItem(ContextUtil.GROOVY_RUNTIME_PACKAGE));

        // Act again with a pre‑populated list to ensure the method appends rather than replaces
        packages.add("some.other.package");
        contextUtil.addGroovyPackages(packages);

        // Assert: the Groovy package is still present and the original element is untouched
        assertThat("The list should still contain the Groovy runtime package after the second call",
                packages, Matchers.hasItem(ContextUtil.GROOVY_RUNTIME_PACKAGE));
        assertThat("The list should still contain the user‑added package after the second call",
                packages, Matchers.hasItem("some.other.package"));
    }
}
