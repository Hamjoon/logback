package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /*** 1. List of public methods in ImportModel ***/
    // public String getClassName()
    // public void setClassName(String className)

    /*** Helper subclass to expose protected methods for testing ***/
    static class TestableImportModel extends ImportModel {
        @Override
        public ImportModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    /*** 2. Basic functionality tests ***/

    @Test
    public void testDefaultClassNameIsNull() {
        ImportModel model = new ImportModel();
        assertNull("className should be null by default", model.getClassName());
    }

    @Test
    public void testSetAndGetClassName() {
        ImportModel model = new ImportModel();
        String expected = "com.example.MyClass";
        model.setClassName(expected);
        assertEquals("className getter should return the value set by setter", expected, model.getClassName());
    }

    /*** 3. Edge‑case and exception handling tests ***/

    @Test
    public void testSetClassNameToNull() {
        ImportModel model = new ImportModel();
        model.setClassName(null);
        assertNull("className should be null after setting null", model.getClassName());
    }

    @Test
    public void testSetClassNameToEmptyString() {
        ImportModel model = new ImportModel();
        model.setClassName("");
        assertEquals("className should be empty string after setting empty string", "", model.getClassName());
    }

    @Test
    public void testSetClassNameToVeryLongString() {
        ImportModel model = new ImportModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        model.setClassName(longString);
        assertEquals("className should correctly store a very long string", longString, model.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesIndependentObject() {
        TestableImportModel model = new TestableImportModel();
        model.setClassName("original");
        ImportModel newInstance = model.makeNewInstance();

        // The new instance should be a different object and have default state (null className)
        assertNotSame("makeNewInstance should return a new object", model, newInstance);
        assertNull("new instance should have null className by default", newInstance.getClassName());
    }

    @Test
    public void testMirrorCopiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("sourceClass");

        TestableImportModel target = new TestableImportModel();
        // Ensure target starts with a different value
        target.setClassName("targetClass");

        // Invoke protected mirror via helper method
        target.invokeMirror(source);

        // After mirroring, target's className should match source's className
        assertEquals("mirror should copy className from source to target", source.getClassName(), target.getClassName());
    }

    /*** Additional sanity checks using Hamcrest matchers ***/
    @Test
    public void testClassNameMatcher() {
        ImportModel model = new ImportModel();
        model.setClassName("org.example.Test");
        assertThat("className should start with expected package", model.getClassName(), startsWith("org.example"));
        assertThat(model.getClassName(), containsString("Test"));
    }
}
