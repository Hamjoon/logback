package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.joran.util.beans.BeanDescription;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link BeanDescription#getPropertyNameToAdder()}.
 */
public class BeanDescription_getPropertyNameToAdder_6_SBTest {

    /**
     * Simple bean used for the test. It defines a single adder method
     * {@code addFoo(String)} which should be discovered by {@link BeanDescription}
     * and exposed via {@code getPropertyNameToAdder()} with the property name
     * {@code "foo"}.
     */
    public static class TestBean {
        public void addFoo(String foo) {
            // no‑op
        }

        // A regular setter – should NOT appear in the adder map.
        public void setBar(int bar) {
            // no‑op
        }
    }

    @Test
    public void testGetPropertyNameToAdder() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create a BeanDescription for the test bean class.
        // The public constructor of BeanDescription requires three maps:
        //   - propertyNameToSetter
        //   - propertyNameToGetter
        //   - propertyNameToAdder
        // We only need the adder map for this test, so we supply empty
        // maps for the first two and a pre‑populated map for the adder.
        // -----------------------------------------------------------------
        Map<String, Method> setterMap = Collections.emptyMap();
        Map<String, Method> getterMap = Collections.emptyMap();

        Map<String, Method> adderMap = new HashMap<>();
        Method addFooMethod = TestBean.class.getMethod("addFoo", String.class);
        adderMap.put("foo", addFooMethod);

        BeanDescription beanDescription = new BeanDescription(
                TestBean.class,
                setterMap,
                getterMap,
                adderMap
        );

        // Act: retrieve the map of property names to adder methods.
        Map<String, Method> propertyNameToAdder = beanDescription.getPropertyNameToAdder();

        // -----------------------------------------------------------------
        // Assert: the map should contain exactly one entry for the "foo"
        // property and the method should be the one we supplied.
        // -----------------------------------------------------------------
        assertEquals("Expected exactly one adder method", 1, propertyNameToAdder.size());
        assertTrue("Map should contain key 'foo'", propertyNameToAdder.containsKey("foo"));

        Method expectedMethod = TestBean.class.getMethod("addFoo", String.class);
        Method actualMethod = propertyNameToAdder.get("foo");
        assertEquals("Adder method for 'foo' does not match", expectedMethod, actualMethod);
    }
}
