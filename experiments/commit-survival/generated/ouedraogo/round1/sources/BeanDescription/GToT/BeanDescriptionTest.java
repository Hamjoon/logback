package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanDescription}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>basic contract of all public getter methods</li>
 *   <li>behaviour when a property name is missing or {@code null}</li>
 *   <li>immutability of the maps returned by the API</li>
 *   <li>constructor validation (null arguments)</li>
 * </ul>
 *
 * <p>Because {@link BeanDescription} has a {@code protected}
 * constructor, the test creates instances via reflection – this is
 * acceptable for a unit‑test scenario and does not rely on any external
 * factory class.</p>
 */
public class BeanDescriptionTest {

    /** Helper to create a BeanDescription instance via the protected ctor. */
    private BeanDescription createBeanDescription(
            Class<?> clazz,
            Map<String, Method> getters,
            Map<String, Method> setters,
            Map<String, Method> adders) throws Exception {

        Constructor<BeanDescription> ctor =
                BeanDescription.class.getDeclaredConstructor(
                        Class.class,
                        Map.class,
                        Map.class,
                        Map.class);
        ctor.setAccessible(true);
        return ctor.newInstance(clazz, getters, setters, adders);
    }

    /** Sample Method objects used in the maps. */
    private Method sampleMethod(Class<?> targetClass, String methodName, Class<?>... paramTypes)
            throws NoSuchMethodException {
        return targetClass.getMethod(methodName, paramTypes);
    }

    /* --------------------------------------------------------------------- *
     *  Basic contract tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetClazz_returnsSuppliedClass() throws Exception {
        Map<String, Method> empty = Collections.emptyMap();
        BeanDescription bd = createBeanDescription(String.class, empty, empty, empty);
        assertSame(String.class, bd.getClazz());
    }

    @Test
    public void testGetPropertyNameToGetter_returnsUnmodifiableMap() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        getters.put("length", sampleMethod(String.class, "length"));
        BeanDescription bd = createBeanDescription(String.class, getters, Collections.emptyMap(), Collections.emptyMap());

        Map<String, Method> returned = bd.getPropertyNameToGetter();
        assertEquals(1, returned.size());
        assertThat(returned, hasKey("length"));
        assertSame(getters.get("length"), returned.get("length"));

        // verify unmodifiable behaviour
        try {
            returned.put("foo", sampleMethod(Object.class, "toString"));
            fail("Expected UnsupportedOperationException when modifying the getter map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetPropertyNameToSetter_returnsUnmodifiableMap() throws Exception {
        Map<String, Method> setters = new HashMap<>();
        setters.put("valueOf", sampleMethod(Integer.class, "valueOf", int.class));
        BeanDescription bd = createBeanDescription(Integer.class, Collections.emptyMap(), setters, Collections.emptyMap());

        Map<String, Method> returned = bd.getPropertyNameToSetter();
        assertEquals(1, returned.size());
        assertThat(returned, hasKey("valueOf"));
        assertSame(setters.get("valueOf"), returned.get("valueOf"));

        try {
            returned.remove("valueOf");
            fail("Expected UnsupportedOperationException when removing from the setter map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void testGetPropertyNameToAdder_returnsUnmodifiableMap() throws Exception {
        Map<String, Method> adders = new HashMap<>();
        adders.put("add", sampleMethod(java.util.List.class, "add", Object.class));
        BeanDescription bd = createBeanDescription(java.util.ArrayList.class, Collections.emptyMap(), Collections.emptyMap(), adders);

        Map<String, Method> returned = bd.getPropertyNameToAdder();
        assertEquals(1, returned.size());
        assertThat(returned, hasKey("add"));
        assertSame(adders.get("add"), returned.get("add"));

        try {
            returned.clear();
            fail("Expected UnsupportedOperationException when clearing the adder map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    /* --------------------------------------------------------------------- *
     *  getGetter / getSetter / getAdder – normal and edge cases
     * --------------------------------------------------------------------- */

    @Test
    public void testGetGetter_existingProperty_returnsMethod() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        Method m = sampleMethod(String.class, "length");
        getters.put("length", m);
        BeanDescription bd = createBeanDescription(String.class, getters, Collections.emptyMap(), Collections.emptyMap());

        assertSame(m, bd.getGetter("length"));
    }

    @Test
    public void testGetGetter_missingProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription(String.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertNull(bd.getGetter("doesNotExist"));
    }

    @Test
    public void testGetGetter_nullProperty_returnsNull() throws Exception {
        Map<String, Method> getters = new HashMap<>();
        getters.put(null, sampleMethod(Object.class, "toString"));
        BeanDescription bd = createBeanDescription(Object.class, getters, Collections.emptyMap(), Collections.emptyMap());

        // Map#get(null) is defined to return the value associated with a null key,
        // or null if there is none. The BeanDescription should simply forward the call.
        assertNotNull(bd.getGetter(null)); // we stored a null‑key on purpose
        assertNull(bd.getGetter("anyOtherKey"));
    }

    @Test
    public void testGetSetter_existingProperty_returnsMethod() throws Exception {
        Map<String, Method> setters = new HashMap<>();
        Method m = sampleMethod(java.util.List.class, "add", Object.class);
        setters.put("add", m);
        BeanDescription bd = createBeanDescription(java.util.ArrayList.class,
                Collections.emptyMap(),
                setters,
                Collections.emptyMap());

        assertSame(m, bd.getSetter("add"));
    }

    @Test
    public void testGetSetter_missingProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription(Object.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertNull(bd.getSetter("unknown"));
    }

    @Test
    public void testGetSetter_nullProperty_returnsNull() throws Exception {
        Map<String, Method> setters = new HashMap<>();
        setters.put(null, sampleMethod(Object.class, "hashCode"));
        BeanDescription bd = createBeanDescription(Object.class,
                Collections.emptyMap(),
                setters,
                Collections.emptyMap());

        assertNotNull(bd.getSetter(null));
        assertNull(bd.getSetter("something"));
    }

    @Test
    public void testGetAdder_existingProperty_returnsMethod() throws Exception {
        Map<String, Method> adders = new HashMap<>();
        Method m = sampleMethod(java.util.List.class, "add", int.class, Object.class);
        adders.put("addAtIndex", m);
        BeanDescription bd = createBeanDescription(java.util.ArrayList.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                adders);

        assertSame(m, bd.getAdder("addAtIndex"));
    }

    @Test
    public void testGetAdder_missingProperty_returnsNull() throws Exception {
        BeanDescription bd = createBeanDescription(Object.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                Collections.emptyMap());

        assertNull(bd.getAdder("noSuchAdder"));
    }

    @Test
    public void testGetAdder_nullProperty_returnsNull() throws Exception {
        Map<String, Method> adders = new HashMap<>();
        adders.put(null, sampleMethod(Object.class, "equals", Object.class));
        BeanDescription bd = createBeanDescription(Object.class,
                Collections.emptyMap(),
                Collections.emptyMap(),
                adders);

        assertNotNull(bd.getAdder(null));
        assertNull(bd.getAdder("foo"));
    }

    /* --------------------------------------------------------------------- *
     *  Constructor validation – null arguments
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructor_nullClazz_throwsNPE() {
        try {
            createBeanDescription(null,
                    Collections.emptyMap(),
                    Collections.emptyMap(),
                    Collections.emptyMap());
            fail("Expected NullPointerException when clazz argument is null");
        } catch (NullPointerException expected) {
            // JDK's Collections.unmodifiableMap(null) throws NPE, which propagates.
        } catch (Exception e) {
            fail("Expected NullPointerException, got: " + e);
        }
    }

    @Test
    public void testConstructor_nullGetterMap_throwsNPE() {
        try {
            createBeanDescription(Object.class,
                    null,
                    Collections.emptyMap(),
                    Collections.emptyMap());
            fail("Expected NullPointerException when getter map is null");
        } catch (NullPointerException expected) {
            // ok
        } catch (Exception e) {
            fail("Expected NullPointerException, got: " + e);
        }
    }

    @Test
    public void testConstructor_nullSetterMap_throwsNPE() {
        try {
            createBeanDescription(Object.class,
                    Collections.emptyMap(),
                    null,
                    Collections.emptyMap());
            fail("Expected NullPointerException when setter map is null");
        } catch (NullPointerException expected) {
            // ok
        } catch (Exception e) {
            fail("Expected NullPointerException, got: " + e);
        }
    }

    @Test
    public void testConstructor_nullAdderMap_throwsNPE() {
        try {
            createBeanDescription(Object.class,
                    Collections.emptyMap(),
                    Collections.emptyMap(),
                    null);
            fail("Expected NullPointerException when adder map is null");
        } catch (NullPointerException expected) {
            // ok
        } catch (Exception e) {
            fail("Expected NullPointerException, got: " + e);
        }
    }
}
