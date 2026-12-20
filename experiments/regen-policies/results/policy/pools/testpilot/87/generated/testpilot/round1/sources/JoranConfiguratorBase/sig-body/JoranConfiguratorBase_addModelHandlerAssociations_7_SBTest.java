package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConfiguratorBase;
import ch.qos.logback.core.joran.sanity.SanityChecker;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Tests the protected {@code addModelHandlerAssociations} method of
 * {@link JoranConfiguratorBase}. The test creates a concrete subclass that
 * exposes the method, invokes it on a fresh {@link DefaultProcessor} and then
 * verifies that the expected model‑handler associations have been registered.
 */
public class JoranConfiguratorBase_addModelHandlerAssociations_7_SBTest {

    /**
     * Minimal concrete subclass that simply forwards the protected method so
     * that the test can call it.
     */
    private static class TestConfigurator extends JoranConfiguratorBase {

        // JoranConfiguratorBase is abstract; we provide no‑op implementations
        // for the required abstract methods.
        @Override
        public void setContext(Context context) {
            // no‑op for the test
        }

        @Override
        public Context getContext() {
            return null; // not needed for this test
        }

        @Override
        protected void addInstanceRules(RuleStore ruleStore) {
            // no‑op – not exercised here
        }

        @Override
        protected void addImplicitRules(RuleStore ruleStore) {
            // no‑op – not exercised here
        }

        @Override
        protected void addInstanceRules(SaxEventInterpreter interpreter) {
            // no‑op – not exercised here
        }

        @Override
        protected void addImplicitRules(SaxEventInterpreter interpreter) {
            // no‑op – not exercised here
        }

        @Override
        protected void addInstanceRules(SaxEventInterpretationContext ic) {
            // no‑op – not exercised here
        }

        @Override
        protected void addImplicitRules(SaxEventInterpretationContext ic) {
            // no‑op – not exercised here
        }

        @Override
        protected void addInstanceRules(ElementSelector selector) {
            // no‑op – not exercised here
        }

        @Override
        protected void addImplicitRules(ElementSelector selector) {
            // no‑op – not exercised here
        }

        @Override
        protected void addInstanceRules(SanityChecker sanityChecker) {
            // no‑op – not exercised here
        }

        @Override
        protected void addImplicitRules(SanityChecker sanityChecker) {
            // no‑op – not exercised here
        }

        // Expose the protected method for the test.
        public void exposeAddModelHandlerAssociations(DefaultProcessor processor) {
            addModelHandlerAssociations(processor);
        }
    }

    @Test
    public void testAddModelHandlerAssociations() throws Exception {
        // Arrange
        TestConfigurator configurator = new TestConfigurator();
        DefaultProcessor processor = new DefaultProcessor();

        // Act – invoke the protected method via the public wrapper.
        configurator.exposeAddModelHandlerAssociations(processor);

        // Assert – verify that the expected handlers are present.
        // Helper that tries a public getter first, then falls back to reflection.
        java.util.function.BiFunction<DefaultProcessor, Class<?>, Object> getHandler = (proc, modelClass) -> {
            try {
                Method m = proc.getClass().getMethod("getModelHandler", Class.class);
                return m.invoke(proc, modelClass);
            } catch (NoSuchMethodException e) {
                // No public accessor – inspect the internal map.
                try {
                    Field f = proc.getClass().getDeclaredField("modelHandlerMap");
                    f.setAccessible(true);
                    @SuppressWarnings("unchecked")
                    Map<Class<?>, Object> map = (Map<Class<?>, Object>) f.get(proc);
                    return map.get(modelClass);
                } catch (Exception ex) {
                    throw new RuntimeException("Unable to retrieve model handler map", ex);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        };

        // IfModel → IfModelHandler
        Object ifHandler = getHandler.apply(processor, IfModel.class);
        assertNotNull("IfModel handler should be registered", ifHandler);
        assertThat(ifHandler, Matchers.instanceOf(IfModelHandler.class));

        // ThenModel → ThenModelHandler
        Object thenHandler = getHandler.apply(processor, ThenModel.class);
        assertNotNull("ThenModel handler should be registered", thenHandler);
        assertThat(thenHandler, Matchers.instanceOf(ThenModelHandler.class));

        // ElseModel → ElseModelHandler
        Object elseHandler = getHandler.apply(processor, ElseModel.class);
        assertNotNull("ElseModel handler should be registered", elseHandler);
        assertThat(elseHandler, Matchers.instanceOf(ElseModelHandler.class));

        // SiftModel (represented by the generic SiftModelHandler) – the model class
        // for sift is not a concrete class in the core model hierarchy, but the
        // configurator registers a handler for the element name "sift".  The
        // DefaultProcessor stores it under the class name of the model that the
        // SiftAction creates (which is {@code ch.qos.logback.core.sift.SiftingAppender}).
        // For the purpose of this test we simply verify that a SiftModelHandler
        // instance is present in the internal map (key may be null for the generic
        // case).  We therefore look for any entry whose value is a SiftModelHandler.
        boolean siftFound = false;
        try {
            Field f = processor.getClass().getDeclaredField("modelHandlerMap");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Object> map = (Map<Class<?>, Object>) f.get(processor);
            for (Object handler : map.values()) {
                if (handler instanceof SiftModelHandler) {
                    siftFound = true;
                    break;
                }
            }
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist, the test will simply skip this check.
        }
        assertTrue("SiftModelHandler should be registered", siftFound);
    }
}
