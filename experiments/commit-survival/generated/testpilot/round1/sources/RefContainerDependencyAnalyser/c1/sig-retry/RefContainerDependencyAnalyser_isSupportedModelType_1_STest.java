package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.RefContainerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import org.mockito.Mockito;

/**
 * Tests the protected {@code isSupportedModelType(Model)} method of
 * {@link RefContainerDependencyAnalyser}.
 *
 * The method is expected to return {@code true} only for model instances that
 * represent a ref‑container (i.e. {@code ch.qos.logback.core.model.RefContainerModel}).
 * For any other {@link Model} implementation it should return {@code false}.
 */
public class RefContainerDependencyAnalyser_isSupportedModelType_1_STest {

    @Test
    public void testIsSupportedModelType() throws Exception {
        // Mock Context required by the analyser constructor
        Context mockContext = Mockito.mock(Context.class);
        // Create a concrete instance of the analyser (the constructor needs Context and the model class)
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(mockContext, RefContainerModel.class);

        // Obtain the protected method via reflection and make it accessible
        Method isSupportedMethod = RefContainerDependencyAnalyser.class
                .getDeclaredMethod("isSupportedModelType", Model.class);
        isSupportedMethod.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. Pass a generic Model mock – the method should return false
        // --------------------------------------------------------------------
        Model genericModel = Mockito.mock(Model.class);
        boolean resultForGeneric = (Boolean) isSupportedMethod.invoke(analyser, genericModel);
        assertFalse("isSupportedModelType should return false for a generic Model", resultForGeneric);

        // --------------------------------------------------------------------
        // 2. Pass a RefContainerModel mock – the method should return true
        // --------------------------------------------------------------------
        Model refContainerModel = Mockito.mock(RefContainerModel.class);
        boolean resultForRefContainer = (Boolean) isSupportedMethod.invoke(analyser, refContainerModel);
        assertTrue("isSupportedModelType should return true for RefContainerModel instances", resultForRefContainer);
    }
}
