package ch.qos.logback.core.util;

import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_addFrameworkPackage_5_STest {

    @Test
    public void testAddFrameworkPackage() {
        // Create an instance of ContextUtil (the method under test is non‑static)
        ContextUtil contextUtil = new ContextUtil();

        // Prepare an empty list to collect framework packages
        List<String> frameworkPackages = new ArrayList<>();

        // First addition – the list should contain the new package
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertThat(frameworkPackages, hasSize(1));
        assertThat(frameworkPackages, contains("com.example"));

        // Adding the same package again must not create a duplicate entry
        contextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertThat(frameworkPackages, hasSize(1));
        assertThat(frameworkPackages, contains("com.example"));

        // Adding a different package should increase the size
        contextUtil.addFrameworkPackage(frameworkPackages, "org.sample");
        assertThat(frameworkPackages, hasSize(2));
        assertThat(frameworkPackages, containsInAnyOrder("com.example", "org.sample"));

        // Passing a null package name must leave the list unchanged
        contextUtil.addFrameworkPackage(frameworkPackages, null);
        assertThat(frameworkPackages, hasSize(2));
        assertThat(frameworkPackages, containsInAnyOrder("com.example", "org.sample"));
    }
}
