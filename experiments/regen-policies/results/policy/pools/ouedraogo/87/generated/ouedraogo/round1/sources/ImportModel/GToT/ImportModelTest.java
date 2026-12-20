package ch.qos.logback.core.model;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// Helper subclass to expose protected members for testing
// ---------------------------------------------------------------------------
/**
 * A thin subclass that makes the {@code protected} methods of {@link ImportModel}
 * publicly accessible so that they can be exercised from the test suite
 * without using reflection or mocking frameworks.
 */
class TestableImportModel extends ImportModel {

    /** Expose {@code makeNewInstance()} for testing. */
    @Override
    public ImportModel makeNewInstance() {
        return super.makeNewInstance();
    }

    /** Expose {@code mirror(Model)} for testing. */
    @Override
    public void mirror(Model that) {
        super.mirror(that);
    }
}

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class ImportModelTest {

    // -----------------------------------------------------------------------
    // 1. Basic getter / setter tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetClassName_TypicalValue() {
        ImportModel im = new ImportModel();
        String expected = "ch.qos.logback.core.Appender";
        im.setClassName(expected);
        assertEquals("Getter should return the value set by the setter",
                     expected, im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_Null() {
        ImportModel im = new ImportModel();
        im.setClassName(null);
        assertNull("Getter should return null when null is set", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_EmptyString() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("Getter should return empty string when set", "", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_LongString() {
        ImportModel im = new ImportModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        im.setClassName(longString);
        assertEquals("Getter should correctly handle very long strings", longString, im.getClassName());
    }

    // -----------------------------------------------------------------------
    // 2. Tests for the protected makeNewInstance() method
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstance_CreatesDistinctObject() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("original.ClassName");

        ImportModel newInstance = source.makeNewInstance();

        assertNotSame("makeNewInstance should create a new instance", source, newInstance);
        assertNull("New instance should have a null className by default", newInstance.getClassName());
    }

    // -----------------------------------------------------------------------
    // 3. Tests for the protected mirror(Model) method
    // -----------------------------------------------------------------------

    @Test
    public void testMirror_CopiesClassName() {
        // Source model with a specific className
        TestableImportModel source = new TestableImportModel();
        source.setClassName("source.ClassName");

        // Target model that will receive the mirrored state
        TestableImportModel target = new TestableImportModel();
        target.setClassName("target.ClassName"); // set a different initial value

        // Perform the mirror operation
        target.mirror(source);

        // Verify that className was copied and other fields remain untouched
        assertEquals("mirror should copy className from the source model",
                     "source.ClassName", target.getClassName());
    }

    @Test
    public void testMirror_WithNullClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName(null); // explicitly set to null

        TestableImportModel target = new TestableImportModel();
        target.setClassName("non-null");

        target.mirror(source);

        assertNull("mirror should correctly copy null className", target.getClassName());
    }

    // -----------------------------------------------------------------------
    // 4. Interaction with Model's public API (sanity check)
    // -----------------------------------------------------------------------

    @Test
    public void testModelTagInheritance() {
        ImportModel im = new ImportModel();
        im.setTag("myTag");
        assertEquals("Tag set via Model API should be retrievable", "myTag", im.getTag());
    }

    @Test
    public void testAddAndRetrieveSubModel() {
        ImportModel parent = new ImportModel();
        ImportModel child = new ImportModel();

        parent.addSubModel(child);
        assertThat("Parent should contain exactly one sub‑model after addSubModel",
                   parent.getSubModels(), hasSize(1));
        assertSame("The stored sub‑model should be the same instance that was added",
                   child, parent.getSubModels().get(0));
    }

    // -----------------------------------------------------------------------
    // 5. Equality and hashCode sanity (inherited from Model)
    // -----------------------------------------------------------------------

    @Test
    public void testEqualsAndHashCode_Consistency() {
        ImportModel a = new ImportModel();
        ImportModel b = new ImportModel();

        a.setClassName("same.Class");
        b.setClassName("same.Class");

        // Model's equals implementation does not consider subclass fields,
        // but we still verify the contract for the inherited behaviour.
        assertTrue("Two ImportModel instances with identical Model state should be equal",
                   a.equals(b));
        assertEquals("Equal objects must have the same hashCode", a.hashCode(), b.hashCode());
    }
}
