package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link ImportModel}
     * visible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        public ImportModel callMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void callMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMakeNewInstanceCreatesNewImportModel() {
        TestableImportModel original = new TestableImportModel();
        original.setClassName("originalClass");
        ImportModel created = original.callMakeNewInstance();

        // The created instance must be a different object and of the correct type
        assertNotSame("makeNewInstance should return a new instance", original, created);
        assertTrue("Returned instance should be ImportModel", created instanceof ImportModel);

        // New instance should have default (null) values for its own fields
        assertNull("className of new instance should be null", created.getClassName());
    }

    @Test
    public void testGetSetClassName() {
        ImportModel model = new ImportModel();
        assertNull("Initial className should be null", model.getClassName());

        String expected = "com.example.MyClass";
        model.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, model.getClassName());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        // ----- source model setup -----
        ImportModel source = new ImportModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(123);
        source.addText("some body text");

        Model subModel = new Model();
        subModel.setTag("subTag");
        source.addSubModel(subModel);

        // ----- target model (empty) -----
        TestableImportModel target = new TestableImportModel();

        // Perform the mirror operation
        target.callMirror(source);

        // ----- assertions on copied state -----
        // className is specific to ImportModel
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());

        // properties defined in the superclass Model
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored", source.getBodyText(), target.getBodyText());

        // sub‑models list should be mirrored (same reference because Model.mirror likely copies the list)
        assertNotNull("subModels list should not be null after mirroring", target.getSubModels());
        assertEquals("subModels size should be mirrored", source.getSubModels().size(), target.getSubModels().size());
        assertSame("subModel reference should be the same after mirroring",
                source.getSubModels().get(0), target.getSubModels().get(0));
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithIncompatibleModelThrowsException() {
        // ImportModel expects the argument to be an ImportModel; passing a plain Model should fail
        ImportModel source = new ImportModel();
        Model incompatible = new Model(); // not an ImportModel
        TestableImportModel target = new TestableImportModel();

        // This should throw a ClassCastException because ImportModel.mirror casts the argument
        target.callMirror(incompatible);
    }

    @Test
    public void testMirrorDoesNotAlterSource() {
        // Ensure that mirroring does not modify the source object's state
        ImportModel source = new ImportModel();
        source.setClassName("originalClass");
        source.setTag("originalTag");
        source.setLineNumber(10);
        source.addText("original text");

        Model sub = new Model();
        sub.setTag("subTag");
        source.addSubModel(sub);

        // Clone source via duplicate (static method from Model) to have a baseline
        Model duplicateBefore = Model.duplicate(source);

        TestableImportModel target = new TestableImportModel();
        target.callMirror(source);

        // After mirroring, the source should remain equal to its duplicate taken before mirroring
        assertEquals("Source model should remain unchanged after mirror", duplicateBefore, source);
    }
}
