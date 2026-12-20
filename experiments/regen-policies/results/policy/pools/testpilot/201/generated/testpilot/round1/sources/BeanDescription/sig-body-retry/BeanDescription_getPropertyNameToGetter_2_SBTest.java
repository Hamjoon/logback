package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BeanDescription_getPropertyNameToGetter_2_SBTest {

    // A simple bean with a few getter methods.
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

        // Not a bean getter – should be ignored.
        public void getNothing() { }
    }

    @Test
    public void testGetPropertyNameToGetter() throws Exception {
        // Build the expected getter map manually – this matches the constructor
        // signature required by the current version of BeanDescription.
        Map<String, Method> getterMap = new HashMap<>();
        getterMap.put("name", TestBean.class.getMethod("getName"));
        getterMap.put("active", TestBean.class.getMethod("isActive"));
        getterMap.put("URL", TestBean.class.getMethod("getURL"));

        // The other maps (setters, fields) are not needed for this test.
        Map<String, Method> setterMap = new HashMap<>();
        Map<String, Method> fieldMap = new HashMap<>();

        // Use the constructor that accepts the three maps.
        BeanDescription bd = new BeanDescription(TestBean.class, getterMap, setterMap, fieldMap);
        Map<String, Method> map = bd.getPropertyNameToGetter();

        // basic sanity checks
        assertNotNull("Returned map must not be null", map);
        assertThat("Map should contain exactly three entries", map.keySet(), hasSize(3));

        // verify that each expected property name maps to the correct Method object
        Method nameGetter = TestBean.class.getMethod("getName");
        Method activeGetter = TestBean.class.getMethod("isActive");
        Method urlGetter = TestBean.class.getMethod("getURL");

        assertThat(map, allOf(
                hasEntry("name", nameGetter),
                hasEntry("active", activeGetter),
                hasEntry("URL", urlGetter)
        ));

        // ensure that a non‑getter method is not present
        assertThat(map.keySet(), not(hasItem("nothing")));
    }
}
