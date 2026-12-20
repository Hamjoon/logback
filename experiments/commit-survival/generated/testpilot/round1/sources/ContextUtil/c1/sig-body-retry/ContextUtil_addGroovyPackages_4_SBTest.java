package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.List;

public class ContextUtil_addGroovyPackages_4_SBTest {

    @Test
    public void testAddGroovyPackages() {
        // Prepare an empty list of framework packages
        List<String> frameworkPackages = new ArrayList<>();

        // Create an instance of ContextUtil (the method is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // First invocation should add the Groovy runtime package
        contextUtil.addGroovyPackages(frameworkPackages);
        assertThat("Groovy package should be added", frameworkPackages, Matchers.hasItem("groovy"));
        assertEquals("Only one element should be present after first call", 1, frameworkPackages.size());

        // Second invocation must not duplicate the entry
        contextUtil.addGroovyPackages(frameworkPackages);
        assertEquals("Duplicate Groovy package must not be added", 1, frameworkPackages.size());

        // Add another unrelated package and invoke again
        frameworkPackages.add("some.other.package");
        contextUtil.addGroovyPackages(frameworkPackages);
        assertEquals("List size should be 2 after adding another package", 2, frameworkPackages.size());
        assertThat("Both expected packages must be present",
                frameworkPackages,
                Matchers.containsInAnyOrder("groovy", "some.other.package"));
    }
}
