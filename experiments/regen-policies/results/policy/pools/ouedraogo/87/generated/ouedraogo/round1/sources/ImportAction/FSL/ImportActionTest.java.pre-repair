package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImportAction}.
 * <p>
 * The tests focus on the two protected methods that contain the
 * business logic of the class:
 * <ul>
 *   <li>{@link ImportAction#validPreconditions(SaxEventInterpretationContext, String, Attributes)}</li>
 *   <li>{@link ImportAction#buildCurrentModel(SaxEventInterpretationContext, String, Attributes)}</li>
 * </ul>
 * Because the methods are {@code protected}, the test class lives in the same
 * package ({@code ch.qos.logback.core.joran.action}) which allows direct
 * invocation without the need for reflection or subclassing.
 * </p>
 */
public class ImportActionTest {

    /**
     * Minimal {@link Attributes} implementation that stores attribute values
     * in a {@link Map}. Only the methods required for the tests are implemented;
     * all others throw {@link UnsupportedOperationException}.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void setValue(String qName, String value) {
            map.put(qName, value);
        }

        @Override
        public int getLength() {
            return map.size();
        }

        @Override
        public String getURI(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getLocalName(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getQName(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getType(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getValue(int index) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getIndex(String uri, String localName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int getIndex(String qName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getType(String uri, String localName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getType(String qName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getValue(String uri, String localName) {
            throw new UnsupportedOperationException();
        }

        @Override
        public String getValue(String qName) {
            return map.get(qName);
        }
    }

    /**
     * Helper method to create a {@link SaxEventInterpretationContext}
     * with {@code null} context and interpreter – the {@code ImportAction}
     * does not use these objects for the logic under test.
     */
    private SaxEventInterpretationContext newInterpretationContext() {
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /* --------------------------------------------------------------------- */
    /*                         validPreconditions tests                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void validPreconditionsShouldReturnTrueWhenClassAttributeIsPresent() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "com.example.MyClass");

        // Act
        boolean result = action.validPreconditions(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertTrue("Preconditions must be valid when CLASS attribute is supplied", result);
    }

    @Test
    public void validPreconditionsShouldReturnFalseWhenClassAttributeIsMissing() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS attribute

        // Act
        boolean result = action.validPreconditions(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertFalse("Preconditions must be invalid when CLASS attribute is missing", result);
    }

    @Test
    public void validPreconditionsShouldReturnFalseWhenClassAttributeIsEmpty() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "   "); // whitespace only

        // Act
        boolean result = action.validPreconditions(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertFalse("Preconditions must be invalid when CLASS attribute is empty or whitespace", result);
    }

    /* --------------------------------------------------------------------- */
    /*                         buildCurrentModel tests                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void buildCurrentModelShouldCreateImportModelWithClassName() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes();
        String expectedClass = "org.example.SomeConfig";
        attrs.setValue(Action.CLASS_ATTRIBUTE, expectedClass);

        // Act
        Model model = action.buildCurrentModel(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertEquals("Class name must be set on ImportModel", expectedClass, importModel.getClassName());
    }

    @Test
    public void buildCurrentModelShouldCreateImportModelWithNullClassNameWhenAttributeMissing() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes(); // no CLASS attribute

        // Act
        Model model = action.buildCurrentModel(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertNotNull("Model should not be null even when CLASS attribute is missing", model);
        assertTrue("Model should be an instance of ImportModel", model instanceof ImportModel);
        ImportModel importModel = (ImportModel) model;
        assertNull("Class name should be null when CLASS attribute is absent", importModel.getClassName());
    }

    @Test
    public void buildCurrentModelShouldNeverReturnNullAndShouldAlwaysBeImportModel() {
        // Arrange
        ImportAction action = new ImportAction();
        SimpleAttributes attrs = new SimpleAttributes();
        attrs.setValue(Action.CLASS_ATTRIBUTE, "my.Class");

        // Act
        Model model = action.buildCurrentModel(
                newInterpretationContext(),
                "import",
                attrs);

        // Assert
        assertNotNull("buildCurrentModel must never return null", model);
        assertEquals("Returned model must be exactly an ImportModel", ImportModel.class, model.getClass());
    }
}
