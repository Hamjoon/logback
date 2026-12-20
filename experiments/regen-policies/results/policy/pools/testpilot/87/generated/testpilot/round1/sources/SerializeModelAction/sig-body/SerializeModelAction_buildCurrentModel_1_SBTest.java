package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code buildCurrentModel} method of {@link SerializeModelAction}.
 */
public class SerializeModelAction_buildCurrentModel_1_SBTest {

    /**
     * Subclass that exposes the protected {@code buildCurrentModel} method as public for testing.
     */
    private static class TestableSerializeModelAction extends SerializeModelAction {
        public Model invokeBuildCurrentModel(SaxEventInterpretationContext ctx,
                                             String name,
                                             Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @Test
    public void testBuildCurrentModel() {
        // Arrange
        SaxEventInterpretationContext mockContext = Mockito.mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        String expectedFile = "test-output.xml";

        // The SerializeModelAction defines a constant FILE_ATTRIBUTE; use it to stub the attribute lookup.
        Mockito.when(mockAttributes.getValue(SerializeModelAction.FILE_ATTRIBUTE))
               .thenReturn(expectedFile);

        TestableSerializeModelAction action = new TestableSerializeModelAction();

        // Act
        Model result = action.invokeBuildCurrentModel(mockContext, "anyName", mockAttributes);

        // Assert
        assertNotNull("Resulting model should not be null", result);
        assertThat("Result should be an instance of SerializeModelModel",
                result, instanceOf(SerializeModelModel.class));

        SerializeModelModel serializeModel = (SerializeModelModel) result;
        assertEquals("File attribute should be set on the model",
                expectedFile, serializeModel.getFile());
    }
}
