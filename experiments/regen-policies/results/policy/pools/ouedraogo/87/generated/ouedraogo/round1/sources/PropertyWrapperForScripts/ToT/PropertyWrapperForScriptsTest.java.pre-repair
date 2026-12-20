package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit4 test suite for {@link PropertyWrapperForScripts}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct wiring of {@code setPropertyContainers}</li>
 *   <li>Behaviour of {@code isNull} and {@code isDefined} for present / absent keys</li>
 *   <li>Return values of {@code property} and its shortcut {@code p}</li>
 *   <li>Lookup order: local container first, then context container</li>
 *   <li>Edge cases such as {@code null} keys and empty strings</li>
 * </ul>
 *
 * A tiny concrete implementation of {@link PropertyContainer} is provided
 * (named {@code SimplePropertyContainer}) because the library does not expose
 * a public concrete class suitable for unit testing.  This implementation is
 * deliberately minimal and uses only the methods defined in the interface,
 * respecting the restriction against using mocking frameworks.
 */
public class PropertyWrapperForScriptsTest {

    /**
     * Minimal in‑memory {@link PropertyContainer} implementation used only for testing.
     */
    private static class SimplePropertyContainer implements PropertyContainer {
        private final Map<String, String> map = new HashMap<>();

        @Override
        public void addSubstitutionProperty(String key, String value) {
            map.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return map.get(key);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }
    }

    /**
     * Helper to create a {@link PropertyWrapperForScripts} instance with
     * supplied local and context containers.
     */
    private PropertyWrapperForScripts createWrapper(PropertyContainer local, PropertyContainer context) {
        PropertyWrapperForScripts wrapper = new PropertyWrapperForScripts();
        wrapper.setPropertyContainers(local, context);
        return wrapper;
    }

    /* --------------------------------------------------------------------- */
    /* 1. setPropertyContainers + basic wiring                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSetPropertyContainers_assignsContainersCorrectly() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The only observable way to verify the wiring is via the public API.
        // Adding a property to the local container should make it visible.
        local.addSubstitutionProperty("localKey", "localValue");
        assertTrue("Key defined in local container should be reported as defined",
                wrapper.isDefined("localKey"));
        assertFalse("Key defined in local container should not be reported as null",
                wrapper.isNull("localKey"));
        assertEquals("localValue", wrapper.property("localKey"));
    }

    /* --------------------------------------------------------------------- */
    /* 2. isNull / isDefined – absent key                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsNull_and_isDefined_whenKeyAbsent_returnsExpectedValues() {
        PropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertTrue("Absent key should be considered null", wrapper.isNull("missing"));
        assertFalse("Absent key should not be considered defined", wrapper.isDefined("missing"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. isNull / isDefined – key present in local container               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsDefined_true_whenKeyInLocalContainer() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("foo", "bar");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        assertFalse("Key present in local should not be null", wrapper.isNull("foo"));
        assertTrue("Key present in local should be defined", wrapper.isDefined("foo"));
    }

    /* --------------------------------------------------------------------- */
    /* 4. isDefined – key present only in context container                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLookup_prefersLocalButFindsInContextWhenAbsentLocally() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        context.addSubstitutionProperty("ctxKey", "ctxValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // key not in local, but in context
        assertFalse(wrapper.isNull("ctxKey"));
        assertTrue(wrapper.isDefined("ctxKey"));
        assertEquals("ctxValue", wrapper.property("ctxKey"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. property() returns the found value                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testProperty_returnsValueWhenKeyDefined() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("myKey", "myValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertEquals("myValue", wrapper.property("myKey"));
    }

    /* --------------------------------------------------------------------- */
    /* 6. property() returns empty string when key is undefined               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testProperty_returnsEmptyStringWhenKeyUndefined() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertEquals("Undefined key should yield empty string", "", wrapper.property("noSuchKey"));
    }

    /* --------------------------------------------------------------------- */
    /* 7. p() is a thin delegator to property()                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testP_delegatesToProperty() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("k1", "v1");

        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertEquals("p() must return same as property()", wrapper.property("k1"), wrapper.p("k1"));
        assertEquals("p() for undefined key must return empty string", "", wrapper.p("unknown"));
    }

    /* --------------------------------------------------------------------- */
    /* 8. Edge case: null key – OptionHelper.propertyLookup returns null      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullKey_behaviour() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        // According to OptionHelper.propertyLookup contract, a null key yields null.
        assertTrue("Null key should be considered null", wrapper.isNull(null));
        assertFalse("Null key should not be considered defined", wrapper.isDefined(null));
        assertEquals("Null key should return empty string", "", wrapper.property(null));
    }

    /* --------------------------------------------------------------------- */
    /* 9. Empty string key – treated like any other key                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEmptyStringKey() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        local.addSubstitutionProperty("", "emptyKeyValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, null);

        assertFalse("Empty string key should not be null", wrapper.isNull(""));
        assertTrue("Empty string key should be defined", wrapper.isDefined(""));
        assertEquals("emptyKeyValue", wrapper.property(""));
    }

    /* --------------------------------------------------------------------- */
    /* 10. Both containers have the same key – local should win               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLocalOverridesContextWhenBothContainSameKey() {
        SimplePropertyContainer local = new SimplePropertyContainer();
        SimplePropertyContainer context = new SimplePropertyContainer();

        local.addSubstitutionProperty("dupKey", "localValue");
        context.addSubstitutionProperty("dupKey", "contextValue");

        PropertyWrapperForScripts wrapper = createWrapper(local, context);

        // The expected behaviour of OptionHelper.propertyLookup is to search
        // the first container (local) before the second (context).
        assertEquals("localValue", wrapper.property("dupKey"));
    }
}
