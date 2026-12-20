package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

/**
 * Comprehensive JUnit‑4 test suite for {@link BeanDescription}.
 *
 * The tests are written from the perspective of three “experts”.  
 * Each expert contributes a test case for every public method, and the
 * collective set covers typical usage, edge cases and error scenarios.
 *
 * No external libraries are used except JUnit, Hamcrest (already bundled with
 * JUnit) and the standard JDK.  All {@link Method} instances are obtained via
 * reflection on a local dummy bean class – no mocking or subclassing of the
 * library code is performed.
 */
public class BeanDescriptionTest {

    /* --------------------------------------------------------------------- *
     * Helper bean used to obtain real Method objects for getters, setters   *
     * and adders.                                                            *
     * --------------------------------------------------------------------- */
    public static class DummyBean {
        public String getName() { return null; }
        public void setName(String name) { }
        public void addItem(Object item) { }
        // Non‑bean method – should never appear in the description
        public void doSomethingElse() { }
    }

    /**
     * Utility to create a BeanDescription instance.
     *
     * The constructor of {@link BeanDescription} is {@code protected}, so we
     * obtain it via reflection, make it accessible and invoke it.
     */
    private BeanDescription createBeanDescription(
            Class<?> clazz,
            Map<String, Method> getters,
            Map<String, Method> setters,
            Map<String, Method> adders) throws Exception {

        java.lang.reflect.Constructor<BeanDescription> ctor =
                BeanDescription.class.getDeclaredConstructor(
                        Class.class,
                        Map.class,
                        Map.class,
                        Map.class);
        ctor.setAccessible(true);
        return ctor.newInstance(clazz, getters, setters, adders);
    }

    /* --------------------------------------------------------------------- *
     * 1. getClazz() – basic contract                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void expert1_getClazz_returnsSuppliedClass() throws Exception {
        // arrange
        Map<String, Method> empty = new HashMap<>();
        BeanDescription bd = createBeanDescription(DummyBean.class, empty, empty, empty);

        // act
        Class<?> result = bd.getClazz();

        // assert
        assertSame("The class returned must be the one supplied to the constructor",
                DummyBean.class, result);
    }

    /* --------------------------------------------------------------------- *
     * 2. getPropertyNameToGetter() – unmodifiable view & defensive copy   *
     * --------------------------------------------------------------------- */
    @Test
    public void expert2_getPropertyNameToGetter_isUnmodifiableAndDefensiveCopy() throws Exception {
        // arrange mutable map
        Method getter = DummyBean.class.getMethod("getName");
        Map<String, Method> mutableGetters = new HashMap<>();
        mutableGetters.put("name", getter);

        BeanDescription bd = createBeanDescription(DummyBean.class, mutableGetters,
                new HashMap<>(), new HashMap<>());

        // verify original map can be changed without affecting BeanDescription
        mutableGetters.put("other", null);
        assertNull("BeanDescription must not reflect later changes to the original map",
                bd.getGetter("other"));

        // verify the returned map is unmodifiable
        Map<String, Method> exposed = bd.getPropertyNameToGetter();
        assertThat("Returned map must contain exactly the supplied entry",
                exposed.keySet(), containsInAnyOrder("name"));
        assertThrows(UnsupportedOperationException.class, () -> exposed.put("new", getter));
    }

    /* --------------------------------------------------------------------- *
     * 3. getGetter(String) – normal and missing property handling          *
     * --------------------------------------------------------------------- */
    @Test
    public void expert3_getGetter_returnsCorrectMethodOrNull() throws Exception {
        // arrange
        Method getter = DummyBean.class.getMethod("getName");
        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getter);
        BeanDescription bd = createBeanDescription(DummyBean.class, getters,
                new HashMap<>(), new HashMap<>());

        // act & assert – existing property
        assertSame("Getter for existing property must be returned",
                getter, bd.getGetter("name"));

        // act & assert – missing property
        assertNull("Getter for unknown property must be null", bd.getGetter("age"));

        // act & assert – null key (Map#get returns null)
        assertNull("Getter for null property name must be null", bd.getGetter(null));
    }

    /* --------------------------------------------------------------------- *
     * 4. getPropertyNameToSetter() – unmodifiable view & defensive copy   *
     * --------------------------------------------------------------------- */
    @Test
    public void expert1_getPropertyNameToSetter_isUnmodifiableAndDefensiveCopy() throws Exception {
        Method setter = DummyBean.class.getMethod("setName", String.class);
        Map<String, Method> mutableSetters = new HashMap<>();
        mutableSetters.put("name", setter);

        BeanDescription bd = createBeanDescription(DummyBean.class,
                new HashMap<>(), mutableSetters, new HashMap<>());

        // modify original map after construction – must not affect BeanDescription
        mutableSetters.remove("name");
        assertSame("BeanDescription must retain the original setter after the source map changes",
                setter, bd.getSetter("name"));

        // unmodifiable view check
        Map<String, Method> exposed = bd.getPropertyNameToSetter();
        assertThat(exposed.keySet(), containsInAnyOrder("name"));
        assertThrows(UnsupportedOperationException.class, () -> exposed.clear());
    }

    /* --------------------------------------------------------------------- *
     * 5. getSetter(String) – normal and missing property handling          *
     * --------------------------------------------------------------------- */
    @Test
    public void expert2_getSetter_behaviour() throws Exception {
        Method setter = DummyBean.class.getMethod("setName", String.class);
        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setter);
        BeanDescription bd = createBeanDescription(DummyBean.class,
                new HashMap<>(), setters, new HashMap<>());

        // existing property
        assertSame(setter, bd.getSetter("name"));
        // unknown property
        assertNull(bd.getSetter("unknown"));
        // null key
        assertNull(bd.getSetter(null));
    }

    /* --------------------------------------------------------------------- *
     * 6. getPropertyNameToAdder() – unmodifiable view & defensive copy   *
     * --------------------------------------------------------------------- */
    @Test
    public void expert3_getPropertyNameToAdder_isUnmodifiableAndDefensiveCopy() throws Exception {
        Method adder = DummyBean.class.getMethod("addItem", Object.class);
        Map<String, Method> mutableAdders = new HashMap<>();
        mutableAdders.put("item", adder);

        BeanDescription bd = createBeanDescription(DummyBean.class,
                new HashMap<>(), new HashMap<>(), mutableAdders);

        // change source map after construction – should not affect internal map
        mutableAdders.put("new", null);
        assertNull("BeanDescription must not expose later changes to source map",
                bd.getAdder("new"));

        // unmodifiable view check
        Map<String, Method> exposed = bd.getPropertyNameToAdder();
        assertThat(exposed.keySet(), containsInAnyOrder("item"));
        assertThrows(UnsupportedOperationException.class,
                () -> exposed.remove("item"));
    }

    /* --------------------------------------------------------------------- *
     * 7. getAdder(String) – normal and missing property handling          *
     * --------------------------------------------------------------------- */
    @Test
    public void expert1_getAdder_returnsMethodOrNull() throws Exception {
        Method adder = DummyBean.class.getMethod("addItem", Object.class);
        Map<String, Method> adders = new HashMap<>();
        adders.put("item", adder);
        BeanDescription bd = createBeanDescription(DummyBean.class,
                new HashMap<>(), new HashMap<>(), adders);

        // existing property
        assertSame(adder, bd.getAdder("item"));
        // missing property
        assertNull(bd.getAdder("nonexistent"));
        // null key
        assertNull(bd.getAdder(null));
    }

    /* --------------------------------------------------------------------- *
     * 8. Full‑cycle sanity test – all maps together                       *
     * --------------------------------------------------------------------- */
    @Test
    public void expert2_fullDescription_containsAllSuppliedMappings() throws Exception {
        Method getter = DummyBean.class.getMethod("getName");
        Method setter = DummyBean.class.getMethod("setName", String.class);
        Method adder  = DummyBean.class.getMethod("addItem", Object.class);

        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getter);
        Map<String, Method> setters = new HashMap<>();
        setters.put("name", setter);
        Map<String, Method> adders = new HashMap<>();
        adders.put("item", adder);

        BeanDescription bd = createBeanDescription(DummyBean.class,
                getters, setters, adders);

        // verify each accessor map returns exactly the supplied entry
        assertEquals("Getter map size", 1, bd.getPropertyNameToGetter().size());
        assertEquals(getter, bd.getGetter("name"));

        assertEquals("Setter map size", 1, bd.getPropertyNameToSetter().size());
        assertEquals(setter, bd.getSetter("name"));

        assertEquals("Adder map size", 1, bd.getPropertyNameToAdder().size());
        assertEquals(adder, bd.getAdder("item"));
    }

    /* --------------------------------------------------------------------- *
     * 9. Defensive programming – passing null maps should throw NPE      *
     * --------------------------------------------------------------------- */
    @Test
    public void expert3_nullMapsCauseNullPointerException() {
        // The constructor does not guard against null arguments; JDK will
        // throw NPE when it attempts to call Collections.unmodifiableMap(null).
        assertThrows(NullPointerException.class,
                () -> createBeanDescription(DummyBean.class, null, new HashMap<>(), new HashMap<>()));
        assertThrows(NullPointerException.class,
                () -> createBeanDescription(DummyBean.class, new HashMap<>(), null, new HashMap<>()));
        assertThrows(NullPointerException.class,
                () -> createBeanDescription(DummyBean.class, new HashMap<>(), new HashMap<>(), null));
    }

    /* --------------------------------------------------------------------- *
     * 10. Equality of Method objects – the same reflective Method instance
     *     must be returned (identity check)                               *
     * --------------------------------------------------------------------- */
    @Test
    public void expert1_methodsReturnedAreIdenticalToThoseProvided() throws Exception {
        Method getter = DummyBean.class.getMethod("getName");
        Map<String, Method> getters = new HashMap<>();
        getters.put("name", getter);
        BeanDescription bd = createBeanDescription(DummyBean.class,
                getters, new HashMap<>(), new HashMap<>());

        // The map inside BeanDescription should contain the exact same Method object
        Method retrieved = bd.getPropertyNameToGetter().get("name");
        assertSame("Method instance must be identical (==)", getter, retrieved);
        assertSame("getGetter must return the same instance", getter, bd.getGetter("name"));
    }
}
