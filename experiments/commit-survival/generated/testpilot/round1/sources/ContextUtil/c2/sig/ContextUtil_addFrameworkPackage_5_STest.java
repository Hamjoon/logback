package ch.qos.logback.core.util;

import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ContextUtil_addFrameworkPackage_5_STest {

    @Test
    public void testAddFrameworkPackage() {
        // Prepare an empty list to collect framework packages
        List<String> frameworkPackages = new ArrayList<>();

        // First addition – the list should contain the new package
        ContextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertThat(frameworkPackages, hasSize(1));
        assertThat(frameworkPackages, contains("com.example"));

        // Adding the same package again must not create a duplicate entry
        ContextUtil.addFrameworkPackage(frameworkPackages, "com.example");
        assertThat(frameworkPackages, hasSize(1));
        assertThat(frameworkPackages, contains("com.example"));

        // Adding a different package should increase the size
        ContextUtil.addFrameworkPackage(frameworkPackages, "org.sample");
        assertThat(frameworkPackages, hasSize(2));
        assertThat(frameworkPackages, containsInAnyOrder("com.example", "org.sample"));

        // Passing a null package name must leave the list unchanged
        ContextUtil.addFrameworkPackage(frameworkPackages, null);
        assertThat(frameworkPackages, hasSize(2));
        assertThat(frameworkPackages, containsInAnyOrder("com.example", "org.sample"));
    }
}
