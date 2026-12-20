package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class Compiler_createCompositeConverter_3_SBDTest {

    /**
     * Simple {@link CompositeConverter} implementation used only for the test.
     */
    public static class TestCompositeConverter extends CompositeConverter<ILoggingEvent> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public String convert(ILoggingEvent event) {
            return "";
        }

        @Override
        public String transform(ILoggingEvent event, String in) {
            // no‑op transformation – just return the input unchanged
            return in;
        }
    }

    @Test
    public void testCreateCompositeConverter() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a Compiler instance and inject a custom converterMap
        // -----------------------------------------------------------------
        Compiler<ILoggingEvent> compiler = new Compiler<>();
        // mock Context – required by OptionHelper.instantiateByClassName
        Context mockContext = Mockito.mock(Context.class);
        // provide a real StatusManager so that statuses can be inspected later
        StatusManager statusManager = new SimpleStatusManager();
        Mockito.when(mockContext.getStatusManager()).thenReturn(statusManager);
        compiler.setContext(mockContext);

        // use reflection to set the (normally protected) converterMap field
        Field mapField = Compiler.class.getDeclaredField("converterMap");
        mapField.setAccessible(true);
        Map<String, String> converterMap = new HashMap<>();
        converterMap.put("test", TestCompositeConverter.class.getName()); // known keyword
        mapField.set(compiler, converterMap);

        // -----------------------------------------------------------------
        // Act – invoke the package‑private createCompositeConverter method
        // -----------------------------------------------------------------
        Method createMethod = Compiler.class.getDeclaredMethod(
                "createCompositeConverter", CompositeNode.class);
        createMethod.setAccessible(true);

        // positive case: keyword present in the map
        CompositeNode knownNode = new CompositeNode("test");
        @SuppressWarnings("unchecked")
        CompositeConverter<ILoggingEvent> knownConverter =
                (CompositeConverter<ILoggingEvent>) createMethod.invoke(compiler, knownNode);

        // -----------------------------------------------------------------
        // Assert – verify a proper instance is returned
        // -----------------------------------------------------------------
        assertNotNull("Converter should not be null for a known keyword", knownConverter);
        assertTrue("Returned converter should be an instance of TestCompositeConverter",
                knownConverter instanceof TestCompositeConverter);

        // -----------------------------------------------------------------
        // Act – request a converter for an unknown keyword
        // -----------------------------------------------------------------
        CompositeNode unknownNode = new CompositeNode("unknown");
        @SuppressWarnings("unchecked")
        CompositeConverter<ILoggingEvent> unknownConverter =
                (CompositeConverter<ILoggingEvent>) createMethod.invoke(compiler, unknownNode);

        // -----------------------------------------------------------------
        // Assert – verify null is returned and an ErrorStatus is recorded
        // -----------------------------------------------------------------
        assertNull("Converter should be null for an unknown keyword", unknownConverter);

        List<Status> statusList = compiler.getStatusManager().getCopyOfStatusList();
        boolean errorFound = false;
        for (Status s : statusList) {
            if (s instanceof ErrorStatus &&
                s.getMessage().contains(
                        "There is no conversion class registered for composite conversion word [unknown]")) {
                errorFound = true;
                break;
            }
        }
        assertTrue("An ErrorStatus should be added for the unknown keyword", errorFound);
    }
}
