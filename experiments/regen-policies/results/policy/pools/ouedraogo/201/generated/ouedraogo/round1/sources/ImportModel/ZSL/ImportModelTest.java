package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Unit tests for {@link ImportModel}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code className}</li>
 *   <li>Protected {@code makeNewInstance()} behavior via a test subclass</li>
 *   <li>{@code mirror(Model)} – both the ImportModel‑specific field and the
 *       generic {@link Model} fields</li>
 *   <li>{@link Model#duplicate(Model)} – ensures a deep copy is produced</li>
 * </ul>
 */
public class ImportModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link ImportModel}
     * so they can be exercised from the test code.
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
    public void testDefaultClassNameIsNull() {
        ImportModel im = new ImportModel();
        assertNull("className should be null when not set", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName() {
        ImportModel im = new ImportModel();
        String expected = "com.example.MyClass";
        im.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, im.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyImportModel() {
        TestableImportModel im = new TestableImportModel();
        ImportModel newInstance = im.callMakeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned instance should be of type ImportModel", newInstance instanceof ImportModel);
        // New instance must not carry over any state from the original
        assertNull("className of a fresh instance should be null", newInstance.getClassName());
        assertNull("tag of a fresh instance should be null", newInstance.getTag());
        assertEquals("lineNumber of a fresh instance should be default 0", 0, newInstance.getLineNumber());
        assertTrue("subModels list of a fresh instance should be empty", newInstance.getSubModels().isEmpty());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // --- source model ----------------------------------------------------
        TestableImportModel source = new TestableImportModel();
        source.setClassName("org.sample.SourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // add a dummy sub‑model to verify that the list is copied
        Model sub = new Model() {
            // anonymous concrete Model – no extra behaviour needed
        };
        sub.setTag("subTag");
        source.addSubModel(sub);

        // --- target model ----------------------------------------------------
        TestableImportModel target = new TestableImportModel();
        // Ensure the target starts with different values
        target.setClassName("different");
        target.setTag("differentTag");
        target.setLineNumber(0);
        target.addSubModel(new Model() {});

        // Perform the mirror operation
        target.callMirror(source);

        // --- assertions -------------------------------------------------------
        // ImportModel‑specific field
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());

        // Fields defined in Model (mirrored via super.mirror)
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());

        // Sub‑model list should contain the same element (reference equality is acceptable)
        List<Model> targetSubs = target.getSubModels();
        assertThat("target should contain exactly one sub‑model after mirroring",
                targetSubs, hasSize(1));
        assertSame("sub‑model reference should be the same as in source", sub, targetSubs.get(0));
    }

    @Test
    public void testDuplicateCreatesIndependentCopy() {
        // Prepare original ImportModel
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Original");
        original.setTag("originalTag");
        original.setLineNumber(7);
        Model sub = new Model() {};
        sub.setTag("child");
        original.addSubModel(sub);

        // Duplicate using the static method from Model
        Model duplicate = Model.duplicate(original);

        // Verify the duplicate is an ImportModel
        assertTrue("Duplicate should be an instance of ImportModel", duplicate instanceof ImportModel);
        ImportModel dupImport = (ImportModel) duplicate;

        // Verify that all fields are equal but not the same object where appropriate
        assertEquals("className should be copied", original.getClassName(), dupImport.getClassName());
        assertEquals("tag should be copied", original.getTag(), dupImport.getTag());
        assertEquals("lineNumber should be copied", original.getLineNumber(), dupImport.getLineNumber());

        // Sub‑model list – the list itself should be a new list, but it may contain the same sub‑model
        assertNotSame("sub‑model list should be a different list instance",
                original.getSubModels(), dupImport.getSubModels());
        assertThat("duplicate should contain the same number of sub‑models",
                dupImport.getSubModels(), hasSize(original.getSubModels().size()));
        assertSame("sub‑model element can be the same reference (shallow copy is acceptable)",
                sub, dupImport.getSubModels().get(0));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImportModel a = new ImportModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(1);

        ImportModel b = new ImportModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(1);

        // According to Model's contract, equals should consider the fields set above.
        // We test the basic contract: reflexive, symmetric, transitive and hashCode consistency.
        assertTrue("Object should be equal to itself", a.equals(a));
        assertTrue("Objects with same state should be equal", a.equals(b));
        assertTrue("Symmetry", b.equals(a));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a field and verify inequality
        b.setClassName("Different");
        assertFalse("Objects with different className should not be equal", a.equals(b));
    }
}
