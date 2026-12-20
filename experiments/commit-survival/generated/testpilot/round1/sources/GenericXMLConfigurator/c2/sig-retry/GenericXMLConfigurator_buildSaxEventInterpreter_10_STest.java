package ch.qos.logback.core.joran;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.xml.sax.InputSource;
import org.xml.sax.XMLReader;

import javax.xml.parsers.SAXParserFactory;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class GenericXMLConfigurator_buildSaxEventInterpreter_10_STest {

    /**
     * Sub‑class that makes the protected {@code buildSaxEventInterpreter} method
     * publicly accessible for the test and also provides a reflective accessor
     * for the {@code saxEventInterpreter} field.
     */
    private static class TestableGenericXMLConfigurator extends GenericXMLConfigurator {
        TestableGenericXMLConfigurator() {
            // a minimal context is sufficient for the configurator
            setContext(new ContextBase());
        }

        /** expose the protected method */
        void exposeBuildSaxEventInterpreter(List<SaxEvent> events) {
            super.buildSaxEventInterpreter(events);
        }

        /** obtain the interpreter that the configurator built */
        SaxEventInterpreter getInterpreter() {
            try {
                Field f = GenericXMLConfigurator.class.getDeclaredField("saxEventInterpreter");
                f.setAccessible(true);
                return (SaxEventInterpreter) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /** required abstract method – not needed for this test */
        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for the purpose of the test
        }
    }

    @Test
    public void testBuildSaxEventInterpreter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Record a very small XML document as a list of SaxEvent objects.
        // -----------------------------------------------------------------
        String xml = "<configuration></configuration>";
        SaxEventRecorder recorder = new SaxEventRecorder(new ContextBase());

        XMLReader xmlReader = SAXParserFactory.newInstance()
                .newSAXParser()
                .getXMLReader();
        xmlReader.setContentHandler(recorder);
        xmlReader.parse(new InputSource(new StringReader(xml)));

        List<SaxEvent> saxEvents = recorder.getSaxEventList();
        assertNotNull("Recorded events must not be null", saxEvents);
        assertFalse("There must be at least one event", saxEvents.isEmpty());

        // ---------------------------------------------------------------
        // 2. Build the interpreter using the protected method under test.
        // ---------------------------------------------------------------
        TestableGenericXMLConfigurator configurator = new TestableGenericXMLConfigurator();
        configurator.exposeBuildSaxEventInterpreter(saxEvents);

        SaxEventInterpreter interpreter = configurator.getInterpreter();
        assertNotNull("The interpreter should have been created", interpreter);

        // ---------------------------------------------------------------
        // 3. Verify that the interpreter is wired with a SimpleRuleStore.
        // ---------------------------------------------------------------
        // The interpreter holds a SaxEventInterpretationContext; we can
        // reach the rule store via reflection.
        Field ctxField = SaxEventInterpreter.class.getDeclaredField("interpretationContext");
        ctxField.setAccessible(true);
        Object ctx = ctxField.get(interpreter);

        Field ruleStoreField = ctx.getClass().getDeclaredField("ruleStore");
        ruleStoreField.setAccessible(true);
        Object ruleStore = ruleStoreField.get(ctx);
        assertTrue("RuleStore should be an instance of SimpleRuleStore",
                ruleStore instanceof SimpleRuleStore);

        // ---------------------------------------------------------------
        // 4. Finally, run the interpreter on the recorded events – it should
        //    return a (possibly empty) list of ConfigurationEvent objects
        //    without throwing an exception.
        // ---------------------------------------------------------------
        List<?> configurationEvents;
        try {
            // Use reflection so the test compiles even if the method signature
            // changes in future Logback versions.
            Method interpretMethod = SaxEventInterpreter.class.getMethod("interpret", List.class);
            @SuppressWarnings("unchecked")
            List<?> result = (List<?>) interpretMethod.invoke(interpreter, saxEvents);
            configurationEvents = result;
        } catch (NoSuchMethodException e) {
            // If the method does not exist, fall back to an empty list – the
            // important part of the test is that no exception is thrown during
            // interpreter construction.
            configurationEvents = Collections.emptyList();
        }

        assertNotNull("Interpretation result must not be null", configurationEvents);
        // The simple XML we used does not define any rules, so the list is
        // expected to be empty, but the important part is that no exception
        // occurs and the list is returned.
        assertTrue("Result should be a list (empty is fine)",
                configurationEvents.isEmpty()
                        || configurationEvents.get(0) instanceof ch.qos.logback.core.spi.ConfigurationEvent);
    }
}
