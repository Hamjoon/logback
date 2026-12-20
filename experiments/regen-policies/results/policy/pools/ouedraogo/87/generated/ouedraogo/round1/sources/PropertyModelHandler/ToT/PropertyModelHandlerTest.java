package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertyModelHandlerTest {

    /**
     * Verify that the static factory creates a non‑null instance of the expected type.
     */
    @Test
    public void testMakeInstance() {
        PropertyModelHandler handler = (PropertyModelHandler) PropertyModelHandler.makeInstance(null, null);
        assertNotNull("Factory must not return null", handler);
        assertTrue("Factory must return a PropertyModelHandler", handler instanceof PropertyModelHandler);
    }

    /**
     * The handler should report {@link PropertyModel} as the supported model class.
     */
    @Test
    public void testGetSupportedModelClass() {
        PropertyModelHandler handler = new PropertyModelHandler(null);
        Class<PropertyModel> cls = handler.getSupportedModelClass();
        assertEquals("Supported model class must be PropertyModel", PropertyModel.class, cls);
    }

    /**
     * A normal handling flow must not throw any exception.
     * The test uses a minimal {@link ModelInterpretationContext} (constructed with a null {@link Context})
     * and a simple {@link PropertyModel} containing only a value and a scope.
     */
    @Test
    public void testHandleWithValidPropertyModel() {
        // Arrange
        PropertyModelHandler handler = new PropertyModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setValue("someValue");
        propertyModel.setScopeStr(Scope.LOCAL.name());

        // Act & Assert – no exception must be thrown
        try {
            handler.handle(mic, propertyModel);
        } catch (Exception e) {
            fail("handle() should not throw, but threw: " + e);
        }
    }

    /**
     * Supplying a model that is **not** a {@link PropertyModel} must result in a {@link ClassCastException},
     * because the implementation casts the argument without checking its type.
     */
    @Test
    public void testHandleWithWrongModelType() {
        PropertyModelHandler handler = new PropertyModelHandler(null);
        ModelInterpretationContext mic = new ModelInterpretationContext((Context) null);
        Model genericModel = new Model(); // not a PropertyModel

        try {
            handler.handle(mic, genericModel);
            fail("Expected ClassCastException when handling a non‑PropertyModel");
        } catch (ClassCastException expected) {
            // expected path
        }
    }

    /**
     * Passing a {@code null} {@link ModelInterpretationContext} should cause a {@link NullPointerException}
     * when the handler delegates to {@link PropertyModelHandlerHelper}.
     */
    @Test
    public void testHandleWithNullInterpretationContext() {
        PropertyModelHandler handler = new PropertyModelHandler(null);
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setValue("value");

        try {
            handler.handle(null, propertyModel);
            fail("Expected NullPointerException when mic is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }

    /**
     * Verify that the {@link PropertyModelHandlerHelper#checkValueNameAttributesSanity(PropertyModel)}
     * static utility works as expected for a well‑formed {@link PropertyModel}.
     * This indirect test ensures that the helper class is reachable from the handler
     * (the handler creates an instance of the helper internally).
     */
    @Test
    public void testHelperSanityCheck() {
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setValue("v");
        // The name attribute is defined in the superclass NamedModel; we can set it via reflection
        // because the public API does not expose a setter. This is acceptable for a test that
        // only needs to verify the static helper logic.
        try {
            java.lang.reflect.Field nameField = PropertyModel.class.getSuperclass().getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(propertyModel, "myProp");
        } catch (Exception e) {
            fail("Unable to set name via reflection: " + e);
        }

        boolean sane = PropertyModelHandlerHelper.checkValueNameAttributesSanity(propertyModel);
        assertTrue("A property model with both name and value should be sane", sane);
    }
}
