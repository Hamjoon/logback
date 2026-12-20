package ch.qos.logback.core.model;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ParamModelTest {

    private ParamModel emptyModel;          // a model with default (null) fields
    private ParamModel populatedModel;      // a model with name and value set

    @Before
    public void setUp() {
        emptyModel = new ParamModel();               // all fields are null
        populatedModel = new ParamModel();
        populatedModel.setName("paramName");
        populatedModel.setValue("paramValue");
    }

    /*** makeNewInstance ***/
    @Test
    public void makeNewInstance_shouldReturnFreshInstance() {
        ParamModel newInstance = emptyModel.makeNewInstance();

        // a new instance must not be the same reference
        assertNotSame(emptyModel, newInstance);

        // all fields (including those inherited) must be at their defaults (null)
        assertNull(newInstance.getName());
        assertNull(newInstance.getValue());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
    }

    /*** setValue / getValue ***/
    @Test
    public void setValue_thenGetValue_shouldReturnSameString() {
        String testValue = "someValue";
        emptyModel.setValue(testValue);
        assertEquals(testValue, emptyModel.getValue());
    }

    @Test
    public void setValue_withNull_thenGetValue_shouldReturnNull() {
        emptyModel.setValue(null);
        assertNull(emptyModel.getValue());
    }

    /*** mirror ***/
    @Test
    public void mirror_shouldCopyAllRelevantStateIncludingSuperState() {
        // source model has both name (super state) and value set
        ParamModel source = new ParamModel();
        source.setName("sourceName");
        source.setValue("sourceValue");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // target model starts empty
        ParamModel target = new ParamModel();

        // perform the mirroring
        target.mirror(source);

        // verify that super fields are mirrored (via NamedModel / Model behavior)
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        // verify that ParamModel specific field is mirrored
        assertEquals(source.getValue(), target.getValue());
    }

    /*** hashCode ***/
    @Test
    public void hashCode_consistencyWithEquals() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value");

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value");

        // equal objects must have identical hash codes
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_changesWhenValueChanges() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue("value1");

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("value2");

        // Different values should (very likely) produce different hash codes
        // (hashCode contract does not require difference, but we test the typical case)
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /*** equals ***/
    @Test
    public void equals_reflexive() {
        assertTrue(populatedModel.equals(populatedModel));
    }

    @Test
    public void equals_symmetric() {
        ParamModel copy = new ParamModel();
        copy.setName(populatedModel.getName());
        copy.setValue(populatedModel.getValue());

        assertTrue(populatedModel.equals(copy));
        assertTrue(copy.equals(populatedModel));
    }

    @Test
    public void equals_transitive() {
        ParamModel a = new ParamModel();
        a.setName("same");
        a.setValue("val");

        ParamModel b = new ParamModel();
        b.setName("same");
        b.setValue("val");

        ParamModel c = new ParamModel();
        c.setName("same");
        c.setValue("val");

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void equals_nullComparison() {
        assertFalse(populatedModel.equals(null));
    }

    @Test
    public void equals_differentClass() {
        Model other = new Model(); // plain Model, not a ParamModel
        assertFalse(populatedModel.equals(other));
    }

    @Test
    public void equals_differentName() {
        ParamModel other = new ParamModel();
        other.setName("differentName");
        other.setValue(populatedModel.getValue());

        assertFalse(populatedModel.equals(other));
    }

    @Test
    public void equals_differentValue() {
        ParamModel other = new ParamModel();
        other.setName(populatedModel.getName());
        other.setValue("differentValue");

        assertFalse(populatedModel.equals(other));
    }

    @Test
    public void equals_bothValuesNull() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue(null);

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue(null);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_oneValueNullOtherNot() {
        ParamModel a = new ParamModel();
        a.setName("name");
        a.setValue(null);

        ParamModel b = new ParamModel();
        b.setName("name");
        b.setValue("notNull");

        assertFalse(a.equals(b));
    }

    /*** integration test: duplicate + mirror + equals ***/
    @Test
    public void duplicate_thenMirror_shouldYieldEqualObjects() {
        // Use Model.duplicate (static) to create a shallow copy, then mirror to ensure deep copy
        Model duplicated = Model.duplicate(populatedModel);
        assertNotNull(duplicated);
        assertTrue(duplicated instanceof ParamModel);

        ParamModel copy = (ParamModel) duplicated;
        // At this point copy should have same state as original
        assertEquals(populatedModel, copy);
        assertEquals(populatedModel.hashCode(), copy.hashCode());

        // Change original's value and ensure equality breaks
        populatedModel.setValue("newValue");
        assertNotEquals(populatedModel, copy);
    }
}
