package ch.qos.logback.core.sift;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.filter.FilterReply;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.spi.ModelInterpretationContext;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class AppenderFactoryUsingSiftModel_getSiftModel_3_STest {

    @Test
    public void testGetSiftModel() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the factory and inject the required configuration
        // -----------------------------------------------------------------
        // The real AppenderFactoryUsingSiftModel does not have a public no‑arg
        // constructor.  We therefore obtain the (package‑private) three‑arg
        // constructor via reflection and pass nulls for the arguments that are
        // not needed for this test.
        Constructor<AppenderFactoryUsingSiftModel> ctor =
                AppenderFactoryUsingSiftModel.class.getDeclaredConstructor(
                        ModelInterpretationContext.class, Model.class, String.class);
        ctor.setAccessible(true);
        AppenderFactoryUsingSiftModel factory = ctor.newInstance(null, null, null);

        // the fields are package‑private in the real Logback class – we set them via reflection
        setField(factory, "appenderClass", DummyAppender.class);
        setField(factory, "appenderName", "DUMMY");
        setField(factory, "discriminatorKey", "myKey");
        setField(factory, "discriminatorDefaultValue", "default");

        // -----------------------------------------------------------------
        // Act – obtain the model that the factory builds
        // -----------------------------------------------------------------
        Model model = factory.getSiftModel();

        // -----------------------------------------------------------------
        // Assert – the model must be a SiftModel containing the expected children
        // -----------------------------------------------------------------
        assertTrue("Returned model should be a SiftModel", model instanceof SiftModel);
        SiftModel siftModel = (SiftModel) model;

        List<Model> children = getChildren(siftModel);
        // at least one AppenderModel and at least one ParamModel must be present
        assertThat("SiftModel should contain an AppenderModel", children,
                Matchers.hasItem(Matchers.instanceOf(AppenderModel.class)));
        assertThat("SiftModel should contain a ParamModel for the discriminator key", children,
                Matchers.hasItem(Matchers.instanceOf(ParamModel.class)));

        // locate the AppenderModel and verify its class attribute
        AppenderModel appenderModel = null;
        for (Model child : children) {
            if (child instanceof AppenderModel) {
                appenderModel = (AppenderModel) child;
                break;
            }
        }
        assertNotNull("AppenderModel must be present", appenderModel);
        // In Logback the getter is called getClassName()
        assertEquals("Appender class name must match the injected class",
                DummyAppender.class.getName(), appenderModel.getClassName());

        // locate the ParamModel that carries the discriminator key
        ParamModel keyParam = null;
        ParamModel defaultParam = null;
        for (Model child : children) {
            if (child instanceof ParamModel) {
                ParamModel p = (ParamModel) child;
                if ("discriminatorKey".equals(p.getName())) {
                    keyParam = p;
                } else if ("defaultValue".equals(p.getName())) {
                    defaultParam = p;
                }
            }
        }
        assertNotNull("ParamModel for discriminatorKey must be present", keyParam);
        assertEquals("discriminatorKey value must match the injected key", "myKey", keyParam.getValue());

        assertNotNull("ParamModel for defaultValue must be present", defaultParam);
        assertEquals("defaultValue must match the injected default", "default", defaultParam.getValue());
    }

    // -----------------------------------------------------------------
    // Helper – set a (possibly private) field via reflection
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = AppenderFactoryUsingSiftModel.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    // -----------------------------------------------------------------
    // Helper – obtain the children list from a SiftModel via reflection
    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static List<Model> getChildren(SiftModel siftModel) throws Exception {
        Field f = SiftModel.class.getDeclaredField("children");
        f.setAccessible(true);
        return (List<Model>) f.get(siftModel);
    }

    // -----------------------------------------------------------------
    // Minimal dummy appender – only needed for the class reference
    // -----------------------------------------------------------------
    public static class DummyAppender implements Appender<Object> {

        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public void doAppend(Object eventObject) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // ----- FilterAttachable implementation -----
        @Override public void addFilter(Filter<Object> newFilter) {}
        @Override public void clearAllFilters() {}
        @Override public List<Filter<Object>> getCopyOfAttachedFiltersList() { return null; }
        @Override public FilterReply getFilterChainDecision(Object event) { return FilterReply.NEUTRAL; }
    }
}
