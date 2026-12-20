package ch.qos.logback.core.joran.util.beans;

// ch.qos.logback.core.joran.util.beans.BeanDescription
// public Map<String, Method> getPropertyNameToGetter()
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToGetter()}.
 */
public class BeanDescription_getPropertyNameToGetter_2_STest {

    // A simple bean with a variety of getter signatures.
    public static class TestBean {
        private String name = "test";
        private boolean active = true;
        private String URL = "http://example.com";

        public String getName() {
            return name;
        }

        public boolean isActive() {
            return active;
        }

        public String getURL() {
            return URL;
        }

        // Not a getter – has a parameter.
        public String getIgnored(String param) {
            return param;
        }

        // Not a getter – returns void.
        public void getVoid() {
        }

        // Inherited getClass() should be ignored.
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Arrange – the BeanDescription constructor expects the three maps
        // (property‑to‑getter, property‑to‑setter, property‑to‑adder).  Passing
        // null for the latter two is acceptable because the implementation
        // lazily creates them when needed.
        BeanDescription bd = new BeanDescription(TestBean.class, null, null, null);

        // Act
        Map<String, Method> propToGetter = bd.getPropertyNameToGetter();

        // Assert – the map should contain exactly the three valid getters.
        assertThat("Map should contain exactly three entries", propToGetter.keySet(),
                Matchers.containsInAnyOrder("name", "active", "URL"));

        // Verify each entry maps to the correct Method instance.
        Method nameGetter = TestBean.class.getMethod("getName");
        Method activeGetter = TestBean.class.getMethod("isActive");
        Method urlGetter = TestBean.class.getMethod("getURL");

        assertSame("Getter for 'name' should be getName()", nameGetter, propToGetter.get("name"));
        assertSame("Getter for 'active' should be isActive()", activeGetter, propToGetter.get("active"));
        assertSame("Getter for 'URL' should be getURL()", urlGetter, propToGetter.get("URL"));

        // Ensure that non‑getter methods are not present.
        assertFalse("Map must not contain 'ignored'", propToGetter.containsKey("ignored"));
        assertFalse("Map must not contain 'void'", propToGetter.containsKey("void"));
        assertFalse("Map must not contain 'class' (inherited from Object)", propToGetter.containsKey("class"));
    }
}
