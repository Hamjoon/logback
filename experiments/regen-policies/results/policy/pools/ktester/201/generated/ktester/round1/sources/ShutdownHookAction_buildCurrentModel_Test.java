package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShutdownHookAction_buildCurrentModel_Test {

    private ShutdownHookAction action;

    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Context mockContext;

    @Mock
    private SaxEventInterpreter mockInterpreter;

    @Mock
    private Attributes mockAttributes;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test and its required context
        action = new ShutdownHookAction();
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    void buildCurrentModel_ShouldCreateShutdownHookModel_WithClassNameFromAttributes() {
        // given
        final String expectedClassName = "com.example.MyShutdownHook";
        // The attribute name used by BaseModelAction for the class is "class"
        when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes);
        // then
        assertTrue(model instanceof ShutdownHookModel, "Returned model should be a ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertEquals(expectedClassName, shutdownHookModel.getClassName(), "ShutdownHookModel should contain the class name supplied via attributes");
    }

    @Test
    void buildCurrentModel_ShouldCreateShutdownHookModel_WithNullClassNameWhenAttributeMissing() {
        // given
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes);
        // then
        assertTrue(model instanceof ShutdownHookModel, "Returned model should be a ShutdownHookModel");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        assertNull(shutdownHookModel.getClassName(), "ShutdownHookModel className should be null when the attribute is absent");
    }

    /**
     * When the {@code class} attribute is missing, {@link ShutdownHookModel#setClassName}
     * is expected to reject the {@code null} value and throw {@link IllegalArgumentException}.
     */
    @Test
    void buildCurrentModel_ShouldThrowIllegalArgumentException_WhenClassAttributeMissing() {
        // given
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes), "Expected IllegalArgumentException when class attribute is missing (null)");
        assertNotNull(thrown.getMessage());
    }

    /**
     * When the {@code class} attribute is present but empty, the model should consider this
     * invalid and {@link ShutdownHookModel#setClassName} should throw {@link IllegalArgumentException}.
     */
    @Test
    void buildCurrentModel_ShouldThrowIllegalArgumentException_WhenClassAttributeEmpty() {
        // given
        when(mockAttributes.getValue("class")).thenReturn("");
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes), "Expected IllegalArgumentException when class attribute is empty");
        assertNotNull(thrown.getMessage());
    }

    /**
     * Passing a {@code null} {@link Attributes} reference must result in a
     * {@link NullPointerException} because the method dereferences the argument.
     */
    @Test
    void buildCurrentModel_ShouldThrowNullPointerException_WhenAttributesIsNull() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", nullAttributes), "Expected NullPointerException when Attributes argument is null");
    }

    /**
     * Additional regression test: when the {@code class} attribute is present but the
     * underlying {@link ShutdownHookModel#setClassName} silently accepts {@code null},
     * the model's {@code className} will be {@code null}. This test documents the current
     * behaviour and will fail if the implementation changes to enforce validation.
     */
    @Test
    void buildCurrentModel_ShouldCreateShutdownHookModel_WithNullClassNameWhenAttributeMissing_ButNoException() {
        // given
        when(mockAttributes.getValue("class")).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes);
        // then
        assertTrue(model instanceof ShutdownHookModel, "Returned model should still be a ShutdownHookModel even if class attribute is null");
        ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
        // The expected behaviour depends on ShutdownHookModel implementation.
        // If it throws, the previous test will capture it; otherwise we assert null.
        assertNull(shutdownHookModel.getClassName(), "If no validation is performed, className should be null");
    }
}
