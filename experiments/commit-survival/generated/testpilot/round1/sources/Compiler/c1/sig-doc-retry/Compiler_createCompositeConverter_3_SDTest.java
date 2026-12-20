package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_createCompositeConverter_3_SDTest {

    /**
     * Verifies that {@link Compiler#createCompositeConverter(CompositeNode)} creates
     * a registered {@link CompositeConverter} instance and that it reports an error
     * when the requested converter name is unknown.
     */
    @Test
    public void testCreateCompositeConverter() {
        // --------------------------------------------------------------------
        // 1. Set‑up a Compiler with a dummy CompositeConverter registration
        // --------------------------------------------------------------------
        // a map that mimics the rule registry used by Compiler
        Map<String, String> ruleRegistry = new HashMap<>();
        ruleRegistry.put("dummy", DummyCompositeConverter.class.getName());

        // a minimal root node – the actual content of the tree is irrelevant for this test
        CompositeNode<Object> rootNode = new CompositeNode<>("root");

        // create the compiler with the dummy rule registry
        Compiler<Object> compiler = new Compiler<>(rootNode, ruleRegistry);
        compiler.setContext(new ContextBase());

        // --------------------------------------------------------------------
        // 2. Successful creation path
        // --------------------------------------------------------------------
        // a CompositeNode whose name matches the registered dummy converter
        CompositeNode<Object> knownNode = new CompositeNode<>("dummy");

        CompositeConverter<Object> created = compiler.createCompositeConverter(knownNode);

        // the returned converter must be an instance of our dummy class
        assertNotNull("Converter should be created for a known name", created);
        assertThat(created, instanceOf(DummyCompositeConverter.class));

        // the dummy converter's start() method should have been invoked
        DummyCompositeConverter dummy = (DummyCompositeConverter) created;
        assertTrue("DummyCompositeConverter.start() should have been called", dummy.started);

        // --------------------------------------------------------------------
        // 3. Failure path – unknown converter name
        // --------------------------------------------------------------------
        CompositeNode<Object> unknownNode = new CompositeNode<>("unknown");

        CompositeConverter<Object> notCreated = compiler.createCompositeConverter(unknownNode);
        assertNull("Converter should be null for an unknown name", notCreated);

        // Verify that an ErrorStatus was added to the context's status manager
        List<Status> statusList = compiler.getContext().getStatusManager().getCopyOfStatusList();
        assertThat("At least one status should have been recorded", statusList, not(empty()));

        // Find an ErrorStatus that mentions the missing converter name
        boolean found = statusList.stream()
                .filter(s -> s instanceof ErrorStatus)
                .anyMatch(s -> s.getMessage().contains("No composite converter named [unknown]"));
        assertTrue("An ErrorStatus about the missing converter should be present", found);
    }

    /**
     * Simple dummy CompositeConverter used for the success scenario.
     */
    public static class DummyCompositeConverter extends CompositeConverter<Object> {
        boolean started = false;

        @Override
        public void start() {
            started = true;
            super.start();
        }

        @Override
        protected String transform(Object event, String in) {
            // No transformation – just return the input unchanged
            return in;
        }
    }
}
