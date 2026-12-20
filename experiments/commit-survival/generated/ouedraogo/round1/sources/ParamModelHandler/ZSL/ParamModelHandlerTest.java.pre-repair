package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The tests use only the public constructors and methods that are part of the
 * supplied API signatures. No external mocking frameworks are used; all
 * required objects are created with real implementations (or {@code null}
 * where a concrete implementation is not required for the exercised code path).
 */
public class ParamModelHandlerTest {

    /**
     * Simple bean used as the target of {@link PropertySetter}.
     * It follows the JavaBeans convention so that {@code PropertySetter}
     * can locate the setter method via reflection.
     */
    public static class SimpleBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    /**
     * Helper that creates a {@link ParamModelHandler} with a {@code null}
     * {@link Context}. The handler does not depend on the context for the
     * behaviour under test, therefore a {@code null} value is sufficient.
     */
    private ParamModelHandler createHandler() {
        // Context is an interface; a real implementation is not required for
        // the code paths exercised in these tests.
        Context nullContext = null;
        BeanDescriptionCache cache = new BeanDescriptionCache(nullContext);
        return new ParamModelHandler(nullContext, cache);
    }

    /**
     * Verifies that {@code makeInstance} returns a concrete {@link ParamModelHandler}
     * and that the internal {@code beanDescriptionCache} field references the cache
     * obtained from the supplied {@link ModelInterpretationContext}.
     */
    @Test
    public void testMakeInstanceReturnsParamModelHandlerWithCorrectCache() throws Exception {
        Context nullContext = null;
        ModelInterpretationContext mic = new ModelInterpretationContext(nullContext);
        BeanDescriptionCache expectedCache = mic.getBeanDescriptionCache();

        ModelHandlerBase handlerBase = ParamModelHandler.makeInstance(nullContext, mic);
        assertTrue("Factory should return a ParamModelHandler instance",
                handlerBase instanceof ParamModelHandler);
        ParamModelHandler handler = (ParamModelHandler) handlerBase;

        // Access the private final field 'beanDescriptionCache' via reflection
        Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        BeanDescriptionCache actualCache = (BeanDescriptionCache) cacheField.get(handler);
        assertSame("Handler must keep the same BeanDescriptionCache as the MIC",
                expectedCache, actualCache);
    }

    /**
     * Tests the protected {@code getSupportedModelClass} method via reflection.
     * The method must return {@link ParamModel}.class.
     */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        ParamModelHandler handler = createHandler();

        // Use reflection to invoke the protected method
        java.lang.reflect.Method m = ModelHandlerBase.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ParamModel> supported = (Class<ParamModel>) m.invoke(handler);
        assertEquals("Supported model class must be ParamModel",
                ParamModel.class, supported);
    }

    /**
     * Normal execution path: a bean is on the MIC object stack, the
     * {@code ParamModel} provides a plain name/value pair and the handler
     * must set the bean property accordingly.
     */
    @Test
    public void testHandleSetsSimpleProperty() throws Exception {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean); // make bean the current object

        ParamModel param = new ParamModel();
        param.setName("foo");          // property name
        param.setValue("bar");         // property value

        ParamModelHandler handler = createHandler();

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("Property 'foo' must be set to 'bar'",
                "bar", bean.getFoo());
    }

    /**
     * Verifies that variable substitution works for both the property name
     * and the property value.
     */
    @Test
    public void testHandleWithSubstitution() throws Exception {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        // Define substitution variables
        mic.addSubstitutionProperty("propName", "foo");
        mic.addSubstitutionProperty("propValue", "baz");

        ParamModel param = new ParamModel();
        param.setName("${propName}");   // will become "foo"
        param.setValue("${propValue}"); // will become "baz"

        ParamModelHandler handler = createHandler();

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("Substituted property must be set correctly",
                "baz", bean.getFoo());
    }

    /**
     * When the object stack of the {@link ModelInterpretationContext} is empty,
     * {@code peekObject()} returns {@code null}. The handler should then fail
     * with a {@link NullPointerException} (the library’s original behaviour).
     * The test confirms that the exception propagates.
     */
    @Test(expected = NullPointerException.class)
    public void testHandleWithoutObjectOnStackThrowsException() throws Exception {
        // Arrange
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        // Do NOT push any object onto the stack

        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("bar");

        ParamModelHandler handler = createHandler();

        // Act – should throw NullPointerException because PropertySetter receives a null target
        handler.handle(mic, param);
    }
}
