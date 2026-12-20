package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class FileUtil_resourceAsString_3_STest {

    @Test
    public void testResourceAsString() {
        // FileUtil.resourceAsString is an instance method, so we need an instance.
        FileUtil fileUtil = new FileUtil();

        // 1. Load a known resource that is always present on the classpath.
        //    META-INF/MANIFEST.MF is packaged in every JAR (including the test's classpath).
        String manifest = fileUtil.resourceAsString(
                this.getClass().getClassLoader(),
                "META-INF/MANIFEST.MF");

        // The method should return a non‑null string containing the manifest header.
        assertNotNull("Expected manifest content to be non‑null", manifest);
        assertThat("Manifest should contain the standard header", manifest,
                Matchers.containsString("Manifest-Version"));

        // 2. Request a resource that does not exist – the method should return null.
        String missing = fileUtil.resourceAsString(
                this.getClass().getClassLoader(),
                "this/resource/does/not/exist.xyz");

        assertNull("Expected null for a missing resource", missing);
    }
}
