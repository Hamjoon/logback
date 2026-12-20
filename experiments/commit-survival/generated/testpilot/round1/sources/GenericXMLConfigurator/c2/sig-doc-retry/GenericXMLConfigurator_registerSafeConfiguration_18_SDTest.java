package ch.qos.logback.core.joran;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link GenericXMLConfigurator#registerSafeConfiguration(Model)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>the methods {@code getModelInterpretationContext()} and {@code getInterpretationContext()}
 *       do not exist in the current Logback API;</li>
 *   <li>{@code GenericXMLConfigurator} is abstract and cannot be instantiated directly;</li>
 *   <li>{@code ModelInterpretationContext#registerSafeConfiguration(Model)} does not exist – the
 *       registration method lives on {@code SaxEventInterpretationContext}.</li>
 * </ul>
 *
 * <p>This version adapts to the real API:
 * <ul>
 *   <li>Mocks {@code SaxEventInterpreter} and its {@code SaxEventInterpretationContext}.</li>
 *   <li>Injects the mock interpreter via reflection.</li>
 *   <li>Verifies that {@code SaxEventInterpretationContext.registerSafeConfiguration(Model)} is
 *       invoked exactly once.</li>
 *   <li>Uses a concrete subclass of {@code GenericXMLConfigurator} because the class is abstract.</li>
 * </ul>
 */
public class GenericXMLConfigurator_registerSafeConfiguration_18_SDTest {

    /**
     * Minimal concrete subclass of {@link GenericXMLConfigurator} required for instantiation.
     * All abstract behaviour is irrelevant for this test, so the class is empty.
     */
    private static class TestConfigurator extends GenericXMLConfigurator {
        // No additional implementation needed for the test.
    }

    @Test
    public void testRegisterSafeConfiguration() throws Exception {
        // -------------------------------------------------------------
        // arrange – create the mock chain interpreter → interpretationContext
        // -------------------------------------------------------------
        SaxEventInterpretationContext mockInterpretationContext = mock(SaxEventInterpretationContext.class);
        SaxEventInterpreter mockInterpreter = mock(SaxEventInterpreter.class);
        when(mockInterpreter.getInterpretationContext()).thenReturn(mockInterpretationContext);

        // -------------------------------------------------------------
        // create a configurator instance and inject the mocked interpreter
        // -------------------------------------------------------------
        TestConfigurator configurator = new TestConfigurator();
        Field interpreterField = GenericXMLConfigurator.class.getDeclaredField("interpreter");
        interpreterField.setAccessible(true);
        interpreterField.set(configurator, mockInterpreter);

        // a simple (empty) model – its content is irrelevant for this test
        Model model = new Model();

        // -------------------------------------------------------------
        // act – invoke the method under test
        // -------------------------------------------------------------
        configurator.registerSafeConfiguration(model);

        // -------------------------------------------------------------
        // assert – verify the correct interaction with the interpretation context
        // -------------------------------------------------------------
        verify(mockInterpretationContext, times(1)).registerSafeConfiguration(model);
        verifyNoMoreInteractions(mockInterpretationContext, mockInterpreter);
    }
}
