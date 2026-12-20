package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEventInterpreter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class GenericXMLConfigurator_addModelHandlerAssociations_18_SBTest {

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        /* -------------------------------------------------------------
         * 1. Create a DefaultProcessor instance via reflection.
         * ------------------------------------------------------------- */
        Class<?> dpClass = Class.forName("ch.qos.logback.core.joran.spi.DefaultProcessor");
        Object processor = dpClass.getDeclaredConstructor().newInstance();

        // set a fresh ContextBase on the processor
        Method setContext = dpClass.getMethod("setContext", ch.qos.logback.core.Context.class);
        setContext.invoke(processor, new ContextBase());

        /* -------------------------------------------------------------
         * 2. Obtain the internal map that holds model‑class → handler
         *    associations.
         * ------------------------------------------------------------- */
        Field mapField = dpClass.getDeclaredField("modelHandlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> handlerMap = (Map<Class<?>, Object>) mapField.get(processor);

        int sizeBefore = handlerMap.size();

        /* -------------------------------------------------------------
         * 3. Create a concrete GenericXMLConfigurator (it is abstract) and
         *    invoke the protected addModelHandlerAssociations method via
         *    reflection.
         * ------------------------------------------------------------- */
        GenericXMLConfigurator configurator = new GenericXMLConfigurator() {
            @Override
            protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
                // No‑op for the purpose of this test
            }
        };
        configurator.setContext(new ContextBase());

        Method addAssoc = GenericXMLConfigurator.class
                .getDeclaredMethod("addModelHandlerAssociations", dpClass);
        addAssoc.setAccessible(true);
        addAssoc.invoke(configurator, processor);

        int sizeAfter = handlerMap.size();

        /* -------------------------------------------------------------
         * 4. Assertions
         * ------------------------------------------------------------- */
        assertThat("Handler map should grow after adding associations",
                sizeAfter, greaterThan(sizeBefore));

        // Verify that a handler for ModelInterpretationContext has been registered
        Class<?> micClass = Class.forName("ch.qos.logback.core.joran.spi.ModelInterpretationContext");
        assertThat("Handler map should contain ModelInterpretationContext key",
                handlerMap.keySet(), hasItem(micClass));
    }
}
