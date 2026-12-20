package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImplicitModelData}.
 *
 * The test class follows the steps described in the task:
 * 1. List public methods.
 * 2. Provide basic tests for each method.
 * 3. Identify edge‑case / exception scenarios.
 * 4. Add specific tests for those scenarios.
 * 5. Merge everything into a single JUnit‑4 test file.
 */
public class ImplicitModelDataTest {

    /**
     * Public API of {@link ImplicitModelData}
     *
     * <pre>
     *   public ImplicitModelData(PropertySetter parentBean,
     *                            AggregationType aggregationType,
     *                            String propertyName)
     *
     *   public AggregationType getAggregationType()
     * </pre>
     *
     * The class also exposes three public fields:
     *   - PropertySetter parentBean
     *   - AggregationType aggregationType
     *   - String propertyName
     *   - boolean inError (default false)
     */

    /** Helper to create a minimal, functional {@link PropertySetter}. */
    private PropertySetter createSimplePropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // Use a plain Object as the target bean – the setter does not need to be exercised here.
        return new PropertySetter(cache, new Object());
    }

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldAssignAllFieldsCorrectly() {
        PropertySetter parent = createSimplePropertySetter();
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(parent, type, propName);

        assertSame("parentBean must be the same instance passed to the constructor", parent, data.parentBean);
        assertEquals("aggregationType must be the same enum value passed to the constructor", type, data.aggregationType);
        assertEquals("propertyName must be the same string passed to the constructor", propName, data.propertyName);
        assertFalse("inError should default to false", data.inError);
    }

    @Test
    public void getAggregationType_ShouldReturnConstructorValue() {
        PropertySetter parent = createSimplePropertySetter();
        for (AggregationType type : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(parent, type, "any");
            assertEquals("getAggregationType must return the value supplied to the constructor", type, data.getAggregationType());
        }
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / null handling tests                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_ShouldAllowNullParentBean() {
        // parentBean is a public field – the class does not guard against null.
        PropertySetter parent = null;
        AggregationType type = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "prop";

        ImplicitModelData data = new ImplicitModelData(parent, type, propName);

        assertNull("parentBean may be null", data.parentBean);
        assertEquals(type, data.aggregationType);
        assertEquals(propName, data.propertyName);
    }

    @Test
    public void constructor_ShouldAllowNullPropertyName() {
        PropertySetter parent = createSimplePropertySetter();
        AggregationType type = AggregationType.AS_BASIC_PROPERTY_COLLECTION;
        String propName = null;

        ImplicitModelData data = new ImplicitModelData(parent, type, propName);

        assertSame(parent, data.parentBean);
        assertEquals(type, data.aggregationType);
        assertNull("propertyName may be null", data.propertyName);
    }

    @Test
    public void constructor_ShouldAllowNullAggregationType() {
        // The class does not check for null, so the field can be null.
        PropertySetter parent = createSimplePropertySetter();
        AggregationType type = null;
        String propName = "prop";

        ImplicitModelData data = new ImplicitModelData(parent, type, propName);

        assertSame(parent, data.parentBean);
        assertNull("aggregationType may be null", data.aggregationType);
        assertEquals(propName, data.propertyName);
    }

    @Test
    public void inErrorFlag_ShouldBeMutable() {
        PropertySetter parent = createSimplePropertySetter();
        ImplicitModelData data = new ImplicitModelData(parent, AggregationType.NOT_FOUND, "p");

        // default is false
        assertFalse(data.inError);

        // change the flag and verify
        data.inError = true;
        assertTrue(data.inError);

        data.inError = false;
        assertFalse(data.inError);
    }

    /* --------------------------------------------------------------------- */
    /* Additional sanity checks (no‑exception expectations)                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void multipleInstances_ShouldMaintainIndependentState() {
        PropertySetter parent1 = createSimplePropertySetter();
        PropertySetter parent2 = createSimplePropertySetter();

        ImplicitModelData data1 = new ImplicitModelData(parent1, AggregationType.AS_BASIC_PROPERTY, "first");
        ImplicitModelData data2 = new ImplicitModelData(parent2, AggregationType.AS_COMPLEX_PROPERTY, "second");

        // Verify that fields are not shared inadvertently
        assertNotSame(data1.parentBean, data2.parentBean);
        assertNotEquals(data1.aggregationType, data2.aggregationType);
        assertNotEquals(data1.propertyName, data2.propertyName);
        assertFalse(data1.inError);
        assertFalse(data2.inError);

        // Mutate one instance and ensure the other stays unchanged
        data1.inError = true;
        assertTrue(data1.inError);
        assertFalse(data2.inError);
    }
}
