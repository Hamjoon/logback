package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DefinePropertyAction_buildCurrentModel_Test {

    @Mock
    private SaxEventInterpretationContext interpretationContext;

    @Mock
    private Attributes attributes;

    private DefinePropertyAction action;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        action = new DefinePropertyAction();
    }

    @Test
    void buildCurrentModelCreatesDefineModelWithAllAttributes() {
        // given
        when(attributes.getValue("class")).thenReturn("com.example.MyClass");
        when(attributes.getValue("name")).thenReturn("myProperty");
        when(attributes.getValue("scope")).thenReturn("context");
        // when
        Model model = action.buildCurrentModel(interpretationContext, "anyElement", attributes);
        // then
        assertTrue(model instanceof DefineModel, "Returned model should be an instance of DefineModel");
        DefineModel defineModel = (DefineModel) model;
        assertEquals("com.example.MyClass", defineModel.getClassName(), "Class name should be set from attribute");
        assertEquals("myProperty", defineModel.getName(), "Name should be set from attribute");
        assertEquals("context", defineModel.getScopeStr(), "Scope should be set from attribute");
    }

    @Test
    void buildCurrentModelHandlesMissingAttributesGracefully() {
        // given – all attribute look‑ups return null
        when(attributes.getValue("class")).thenReturn(null);
        when(attributes.getValue("name")).thenReturn(null);
        when(attributes.getValue("scope")).thenReturn(null);
        // when
        Model model = action.buildCurrentModel(interpretationContext, "anyElement", attributes);
        // then
        assertTrue(model instanceof DefineModel, "Returned model should still be a DefineModel even when attributes are missing");
        DefineModel defineModel = (DefineModel) model;
        assertNull(defineModel.getClassName(), "Class name should be null when attribute is missing");
        assertNull(defineModel.getName(), "Name should be null when attribute is missing");
        assertNull(defineModel.getScopeStr(), "Scope should be null when attribute is missing");
    }

    /**
     * The implementation directly dereferences {@code attributes}. Therefore,
     * passing {@code null} must result in a {@link NullPointerException}.
     */
    @Test
    void buildCurrentModelThrowsWhenAttributesIsNull() {
        // given
        Attributes nullAttributes = null;
        // when / then
        assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "property", nullAttributes), "Calling buildCurrentModel with a null Attributes argument should throw NullPointerException");
    }
}
