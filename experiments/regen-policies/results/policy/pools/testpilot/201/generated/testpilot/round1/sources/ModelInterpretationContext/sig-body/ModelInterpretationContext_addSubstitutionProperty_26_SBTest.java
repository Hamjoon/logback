package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@code addSubstitutionProperty(String, String)} method of
 * {@link ModelInterpretationContext}. The method should delegate to the
 * {@link VariableSubstitutionsHelper#addSubstitutionProperty(String, String)} method.
 */
public class ModelInterpretationContext_addSubstitutionProperty_26_SBTest {

    @Test
    public void testAddSubstitutionProperty() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext and replace its
        // internal VariableSubstitutionsHelper with a Mockito mock.
        // -----------------------------------------------------------------
        // The real class may have a constructor that requires a Context.
        // If such a constructor exists we use a mock Context; otherwise we
        // fall back to the no‑arg constructor.
        ModelInterpretationContext mic;
        try {
            Context mockContext = Mockito.mock(Context.class);
            mic = new ModelInterpretationContext(mockContext);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            mic = new ModelInterpretationContext();
        }

        VariableSubstitutionsHelper mockHelper = Mockito.mock(VariableSubstitutionsHelper.class);

        // Inject the mock into the private field `variableSubstitutionsHelper`.
        Field helperField = ModelInterpretationContext.class
                .getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(mic, mockHelper);

        String testKey = "sampleKey";
        String testValue = "sampleValue";

        // -----------------------------------------------------------------
        // Act – call the method under test.
        // -----------------------------------------------------------------
        mic.addSubstitutionProperty(testKey, testValue);

        // -----------------------------------------------------------------
        // Assert – verify that the helper received the same call.
        // -----------------------------------------------------------------
        Mockito.verify(mockHelper).addSubstitutionProperty(testKey, testValue);
    }
}
