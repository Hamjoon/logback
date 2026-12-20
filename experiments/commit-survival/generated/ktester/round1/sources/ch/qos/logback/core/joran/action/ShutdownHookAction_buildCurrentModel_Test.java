package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ShutdownHookAction_buildCurrentModel_Test {

    /**
     * Instance of the class under test – a thin subclass that makes the protected method public.
     */
    private TestableShutdownHookAction action;

    @Mock
    private SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    private Attributes mockAttributes;

    /**
     * A tiny subclass that simply exposes the {@code buildCurrentModel} method
     * as {@code public} so the test can invoke it without using reflection.
     */
    private static class TestableShutdownHookAction extends ShutdownHookAction {

        public Model buildCurrentModelPublic(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        action = new TestableShutdownHookAction();
    }

    private static Stream<Arguments> provideAttributeValues() {
        return Stream.of(// attribute missing → null className
        Arguments.of(null, null), // empty string should be kept as is
        Arguments.of("", ""), // whitespace string should be kept as is
        Arguments.of("   ", "   "));
    }

    @Test
    void buildCurrentModelCreatesShutdownHookModelWithClassName() {
        // GIVEN
        final String expectedClassName = "com.example.MyShutdownHook";
        // The attribute name used by the action is "class".  Using the literal keeps the test
        // independent of the visibility of the constant defined in the production code.
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // WHEN
        Model model = action.buildCurrentModelPublic(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "The returned model must not be null");
        assertTrue(model instanceof ShutdownHookModel, "The returned model should be an instance of ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals(expectedClassName, shutdownHookModel.getClassName(), "The class name stored in the model must match the attribute value");
    }

    /**
     * Parameterized test covering the three edge‑cases where the attribute value is
     * null, empty string, or a whitespace‑only string.
     *
     * The method should still create a {@link ShutdownHookModel} and store the
     * exact value it receives (including null).
     */
    @ParameterizedTest(name = "[{index}] attribute value = \"{0}\" → expected className = \"{1}\"")
    @MethodSource("provideAttributeValues")
    void buildCurrentModelHandlesVariousAttributeValues(String attributeValue, String expectedClassName) {
        // GIVEN
        when(mockAttributes.getValue("class")).thenReturn(attributeValue);
        // WHEN
        Model model = action.buildCurrentModelPublic(mockInterpretationContext, "shutdownHook", mockAttributes);
        // THEN
        assertNotNull(model, "Model must not be null");
        assertTrue(model instanceof ShutdownHookModel, "Model should be a ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals(expectedClassName, shutdownHookModel.getClassName(), "Stored className must match the attribute value (including null)");
    }

    /**
     * When the {@code Attributes} argument itself is {@code null}, the method
     * dereferences it and a {@link NullPointerException} is expected.
     */
    @Test
    void buildCurrentModelThrowsNPEWhenAttributesIsNull() {
        // GIVEN
        Attributes nullAttributes = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> action.buildCurrentModelPublic(mockInterpretationContext, "shutdownHook", nullAttributes), "Calling the method with a null Attributes should raise NPE");
    }

    /**
     * If the {@code Attributes} implementation throws a {@link RuntimeException}
     * during {@code getValue}, the exception must propagate unchanged.
     */
    @Test
    void buildCurrentModelPropagatesRuntimeExceptionFromAttributes() {
        // GIVEN
        RuntimeException runtimeException = new RuntimeException("boom");
        doThrow(runtimeException).when(mockAttributes).getValue("class");
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> action.buildCurrentModelPublic(mockInterpretationContext, "shutdownHook", mockAttributes), "The RuntimeException from Attributes#getValue should propagate");
        assertSame(runtimeException, thrown, "The thrown exception should be the exact one produced by the mock");
    }
}
