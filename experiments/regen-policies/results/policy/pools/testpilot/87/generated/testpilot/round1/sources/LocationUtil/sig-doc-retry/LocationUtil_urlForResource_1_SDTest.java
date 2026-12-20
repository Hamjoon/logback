package ch.qos.logback.core.util;

import ch.qos.logback.core.util.LocationUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.FileNotFoundException;
import java.net.MalformedURLException;
import java.net.URL;

/**
 * Tests for {@link LocationUtil#urlForResource(String)}.
 *
 * The original test expected a {@link MalformedURLException} when passing an
 * obviously malformed URL string (e.g. {@code "ht!tp://bad_url"}).  However,
 * {@code LocationUtil.urlForResource} treats its argument as a *resource name*
 * on the class‑path; it does **not** attempt to parse the string as a URL.
 * Consequently the method throws a {@link FileNotFoundException} for such
 * inputs.  The test has been updated to reflect the actual contract of the
 * method.
 */
public class LocationUtil_urlForResource_1_SDTest {

    @Test
    public void testUrlForResource() {
        // 1. Valid class‑path resource – the LocationUtil class itself.
        try {
            String classPath = "ch/qos/logback/core/util/LocationUtil.class";
            URL url = LocationUtil.urlForResource(classPath);
            assertNotNull("URL should not be null for an existing class‑path resource", url);
            // The URL should point to a file or a jar entry.
            String protocol = url.getProtocol();
            assertThat("Protocol should be either 'file' or 'jar'", protocol,
                    Matchers.anyOf(Matchers.is("file"), Matchers.is("jar")));
        } catch (Exception e) {
            fail("Unexpected exception for a valid class‑path resource: " + e);
        }

        // 2. Malformed URL – a string that cannot be parsed as a URL.
        // Since LocationUtil treats the argument as a resource name, it will
        // attempt to locate it on the class‑path and consequently throw a
        // FileNotFoundException.
        try {
            LocationUtil.urlForResource("ht!tp://bad_url");
            fail("Expected FileNotFoundException for an invalid resource name");
        } catch (FileNotFoundException e) {
            // expected
        } catch (Exception e) {
            fail("Expected FileNotFoundException but got: " + e);
        }

        // 3. Non‑existent class‑path resource – should raise FileNotFoundException.
        try {
            LocationUtil.urlForResource("nonexistent/resource/does/not/exist.xyz");
            fail("Expected FileNotFoundException for a missing class‑path resource");
        } catch (FileNotFoundException e) {
            // expected
        } catch (Exception e) {
            fail("Expected FileNotFoundException but got: " + e);
        }

        // 4. Null argument – should raise NullPointerException.
        try {
            LocationUtil.urlForResource(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        } catch (Exception e) {
            fail("Expected NullPointerException but got: " + e);
        }
    }
}
