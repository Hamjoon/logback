package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive unit tests for {@link ParamModel}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code value}</li>
 *   <li>Protected {@code makeNewInstance()} method</li>
 *   <li>{@code mirror(Model)} – copying of both {@link ParamModel} fields and inherited {@link NamedModel} fields</li>
 *   <li>{@code equals(Object)} – contract verification and handling of {@code null} values</li>
 *   <li>{@code hashCode()} – consistency with {@code equals}</li>
 * </ul>
 * All tests are written in the same package as the class under test, allowing direct access to
 * protected members without reflection.
 */
public class ParamModelTest {

    /** Helper to populate a {@link ParamModel} with a variety of fields. */
    private ParamModel createPopulatedModel(String name, String tag, int lineNumber, String value) {
        ParamModel m = new ParamModel();
        m.setName(name);
        m.setTag(tag);
        m.setLineNumber(lineNumber);
        m.setValue(value);
        m.addText("some body text"); // interacts with Model state
        return m;
    }

    @Test
    public void testGetSetValue() {
        ParamModel model = new ParamModel();

        // default value should be null
        assertNull(model.getValue());

        // set a non‑null value
        model.setValue("alpha");
        assertEquals("alpha", model.getValue());

        // overwrite with another value
        model.setValue("beta");
        assertEquals("beta", model.getValue());

        // set back to null
        model.setValue(null);
        assertNull(model.getValue());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        ParamModel original = new ParamModel();
        original.setName("orig");
        original.setValue("val");

        // protected method is accessible because the test resides in the same package
        ParamModel fresh = original.makeNewInstance();

        // the new instance must be a ParamModel and must not share state with the original
        assertNotSame(original, fresh);
        assertTrue(fresh instanceof ParamModel);
        assertNull(fresh.getName());
        assertNull(fresh.getValue());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getSubModels().isEmpty());
        assertTrue(fresh.getBodyText().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // source model with many fields set
        ParamModel source = createPopulatedModel("sourceName", "sourceTag", 42, "sourceValue");

        // target starts empty
        ParamModel target = new ParamModel();

        // perform the mirror operation
        target.mirror(source);

        // verify that fields defined in NamedModel are copied
        assertEquals("sourceName", target.getName());
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());

        // verify that ParamModel specific field is copied
        assertEquals("sourceValue", target.getValue());

        // verify that body text (Model state) is also mirrored
        assertEquals(source.getBodyText(), target.getBodyText());

        // the sub‑model list should be the same (empty in this case)
        assertEquals(source.getSubModels(), target.getSubModels());
    }

    @Test
    public void testEqualsReflexiveSymmetricAndNullHandling() {
        ParamModel a = createPopulatedModel("name", "tag", 1, "val");
        ParamModel b = createPopulatedModel("name", "tag", 1, "val");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // null handling
        assertFalse(a.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        ParamModel model = new ParamModel();
        assertFalse(model.equals("a string"));
    }

    @Test
    public void testEqualsDifferentName() {
        ParamModel a = createPopulatedModel("nameA", "tag", 1, "val");
        ParamModel b = createPopulatedModel("nameB", "tag", 1, "val");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentTag() {
        ParamModel a = createPopulatedModel("name", "tagA", 1, "val");
        ParamModel b = createPopulatedModel("name", "tagB", 1, "val");
        // Tag is part of Model state; equals in NamedModel delegates to Model.equals,
        // which includes tag, so they must not be equal.
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentLineNumber() {
        ParamModel a = createPopulatedModel("name", "tag", 10, "val");
        ParamModel b = createPopulatedModel("name", "tag", 20, "val");
        // Line number is part of Model state, thus affects equality.
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentValue() {
        ParamModel a = createPopulatedModel("name", "tag", 1, "valueA");
        ParamModel b = createPopulatedModel("name", "tag", 1, "valueB");
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothValuesNull() {
        ParamModel a = createPopulatedModel("name", "tag", 1, null);
        ParamModel b = createPopulatedModel("name", "tag", 1, null);
        assertTrue(a.equals(b));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        ParamModel x = createPopulatedModel("n", "t", 5, "v");
        ParamModel y = createPopulatedModel("n", "t", 5, "v");

        // objects are equal, therefore hash codes must be identical
        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());

        // change a field that participates in equals – hash code must change
        y.setValue("different");
        assertFalse(x.equals(y));
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    @Test
    public void testHashCodeWhenValueIsNull() {
        ParamModel a = createPopulatedModel("n", "t", 5, null);
        ParamModel b = createPopulatedModel("n", "t", 5, null);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testDuplicateViaModelUtilityCreatesEqualCopy() {
        ParamModel original = createPopulatedModel("dupName", "dupTag", 99, "dupValue");

        // Model.duplicate uses makeNewInstance + mirror internally.
        Model copy = Model.duplicate(original);

        // The returned object must be a ParamModel and equal to the original
        assertTrue(copy instanceof ParamModel);
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());

        // Ensure that modifying the copy does not affect the original (deep copy semantics)
        ParamModel copyParam = (ParamModel) copy;
        copyParam.setValue("changed");
        assertNotEquals(original.getValue(), copyParam.getValue());
    }
}
