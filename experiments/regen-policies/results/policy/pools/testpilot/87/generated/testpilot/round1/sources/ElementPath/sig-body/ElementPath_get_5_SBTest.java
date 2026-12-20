package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#get(int)}.
 */
public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() throws Exception {
        // Create an instance of ElementPath
        ElementPath ep = new ElementPath();

        // Use reflection to inject a known list into the private 'partList' field
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        ArrayList<String> parts = new ArrayList<>(Arrays.asList("alpha", "beta", "gamma"));
        partListField.set(ep, parts);

        // Verify normal retrieval
        assertThat(ep.get(0), Matchers.is("alpha"));
        assertThat(ep.get(2), Matchers.is("gamma"));

        // Verify that an out‑of‑bounds index throws the expected exception
        try {
            ep.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
