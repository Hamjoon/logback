package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /* -------------------------------------------------------------
     *  Basic getter / setter behaviour
     * ------------------------------------------------------------- */

    @Test
    public void defaultClassNameIsNull() {
        ImportModel im = new ImportModel();
        assertNull("className should be null for a newly created instance", im.getClassName());
    }

    @Test
    public void setAndGetClassNameWorks() {
        ImportModel im = new ImportModel();
        String name = "com.example.MyClass";
        im.setClassName(name);
        assertEquals("Getter should return the value set by the setter", name, im.getClassName());
    }

    @Test
    public void setClassNameToEmptyString() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("Empty string should be stored unchanged", "", im.getClassName());
    }

    @Test
    public void setClassNameToVeryLongString() {
        ImportModel im = new ImportModel();
        // 10,000 'a' characters
        StringBuilder sb = new StringBuilder(10000);
        for (int i = 0; i < 10000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        im.setClassName(longName);
        assertEquals("The long class name must be stored without alteration", longName, im.getClassName());
    }

    /* -------------------------------------------------------------
     *  makeNewInstance – protected factory method
     * ------------------------------------------------------------- */

    @Test
    public void makeNewInstanceCreatesDistinctImportModel() {
        ImportModel original = new ImportModel();
        original.setClassName("original.Class");
        original.setTag("originalTag");
        original.setLineNumber(42);

        // protected method is visible because the test resides in the same package
        ImportModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance must return a new object", original, copy);
        assertTrue("Returned object must be an ImportModel", copy instanceof ImportModel);
        // default state – className not copied by makeNewInstance itself
        assertNull("className of the freshly created instance should be null", copy.getClassName());
        // other fields are also default (Model's defaults)
        assertNull("tag should be null on a fresh instance", copy.getTag());
        assertEquals("lineNumber should be 0 on a fresh instance", 0, copy.getLineNumber());
    }

    /* -------------------------------------------------------------
     *  mirror – copying state from another model
     * ------------------------------------------------------------- */

    @Test
    public void mirrorCopiesOwnAndSuperState() {
        ImportModel source = new ImportModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("some body text");
        source.addSubModel(new ImportModel()); // just to have a sub‑model

        ImportModel target = new ImportModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(0);
        target.addText("old text");

        // perform the copy
        target.mirror(source);

        // own field
        assertEquals("className must be copied", "source.Class", target.getClassName());

        // fields from Model (superclass)
        assertEquals("tag must be copied", "sourceTag", target.getTag());
        assertEquals("lineNumber must be copied", 123, target.getLineNumber());
        assertEquals("body text must be copied", "some body text", target.getBodyText());
        assertThat("sub‑models list must be equal in size and content",
                target.getSubModels(),
                containsInAnyOrder(source.getSubModels().toArray()));
    }

    @Test(expected = ClassCastException.class)
    public void mirrorWithWrongModelTypeThrowsClassCastException() {
        Model generic = new Model(); // plain Model, not an ImportModel
        ImportModel im = new ImportModel();
        // The overridden mirror casts the argument to ImportModel, so this must fail.
        im.mirror(generic);
    }

    /* -------------------------------------------------------------
     *  Model.duplicate – sanity check that the static helper works
     * ------------------------------------------------------------- */

    @Test
    public void duplicateCreatesEqualButSeparateInstance() {
        ImportModel original = new ImportModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("duplicate test");

        Model dupModel = Model.duplicate(original);
        assertTrue("duplicate should return an ImportModel", dupModel instanceof ImportModel);
        ImportModel dup = (ImportModel) dupModel;

        // Values must be equal
        assertEquals(original.getClassName(), dup.getClassName());
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // But they must be different objects
        assertNotSame("duplicate must be a different object", original, dup);
    }
}
