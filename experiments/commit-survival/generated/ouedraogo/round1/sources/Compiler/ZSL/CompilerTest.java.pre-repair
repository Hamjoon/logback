package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class CompilerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations for Context and StatusManager so that the
     *  Compiler can operate without pulling in the whole Logback runtime.
     * -------------------------------------------------------------------- */
    private static class StubContext implements Context {
        private final StatusManager statusManager = new StubStatusManager();

        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void register(Object o) {}
        @Override public void deregister(Object o) {}
    }

    private static class StubStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(StatusManager sm) {}
        @Override public void addAll(List<Status> statusList) {}
        @Override public void addAll(StatusManager sm) {}
        @Override public void clear() { statuses.clear(); }
    }

    /** --------------------------------------------------------------------
     *  Dummy converters used by the tests.  They are deliberately simple
     *  and return deterministic strings so that the behaviour of the
     *  Compiler can be verified without needing the full Logback
     *  implementation.
     * -------------------------------------------------------------------- */
    public static class DummyDynamicConverter extends DynamicConverter<Object> {
        @Override public String convert(Object event) { return "DUMMY"; }
    }

    public static class DummyCompositeConverter extends CompositeConverter<Object> {
        @Override public String convert(Object event) {
            // The default implementation in CompositeConverter calls
            // getChildConverter().convert(event) and then transform(...).
            // We mimic that behaviour here to keep the test independent
            // from the library's internal implementation.
            String childResult = "";
            if (getChildConverter() != null) {
                childResult = getChildConverter().convert(event);
            }
            return transform(event, childResult);
        }

        @Override protected String transform(Object event, String in) {
            return "COMPOSITE:" + in;
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a Node instance and set its package‑private fields
     *  via reflection.  The Compiler accesses the fields directly (type,
     *  value, next) so we must initialise them.
     * -------------------------------------------------------------------- */
    private static Node makeNode(int type, Object value, Node next) throws Exception {
        Node node = new Node(); // default constructor is available
        Field typeField = Node.class.getDeclaredField("type");
        Field valueField = Node.class.getDeclaredField("value");
        Field nextField = Node.class.getDeclaredField("next");
        typeField.setAccessible(true);
        valueField.setAccessible(true);
        nextField.setAccessible(true);
        typeField.setInt(node, type);
        valueField.set(node, value);
        nextField.set(node, next);
        return node;
    }

    /** --------------------------------------------------------------------
     *  1. Literal node – the simplest case.  The compiler must produce a
     *  LiteralConverter that returns exactly the supplied literal.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileLiteralNode() throws Exception {
        int LITERAL = Node.class.getField("LITERAL").getInt(null);
        Node literalNode = makeNode(LITERAL, "hello‑world", null);

        Compiler<Object> compiler = new Compiler<>(literalNode, Collections.emptyMap());
        compiler.setContext(new StubContext());

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("hello‑world", head.convert(null));
        assertNull(head.getNext()); // only one node
    }

    /** --------------------------------------------------------------------
     *  2. Simple keyword node with a *valid* converter mapping.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordValid() throws Exception {
        // prepare a SimpleKeywordNode (type = Node.SIMPLE_KEYWORD)
        int SIMPLE = Node.class.getField("SIMPLE_KEYWORD").getInt(null);
        SimpleKeywordNode skNode = new SimpleKeywordNode(SIMPLE, "dummy");
        skNode.setOptions(Collections.emptyList());

        // map the keyword "dummy" to our DummyDynamicConverter
        Map<String, String> map = new HashMap<>();
        map.put("dummy", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(skNode, map);
        compiler.setContext(new StubContext());

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof DummyDynamicConverter);
        assertEquals("DUMMY", head.convert(null));
        assertNull(head.getNext());
    }

    /** --------------------------------------------------------------------
     *  3. Simple keyword node with *no* converter mapping – the compiler
     *     should replace it with a LiteralConverter containing an error
     *     marker and record an ErrorStatus.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileSimpleKeywordInvalid() throws Exception {
        int SIMPLE = Node.class.getField("SIMPLE_KEYWORD").getInt(null);
        SimpleKeywordNode skNode = new SimpleKeywordNode(SIMPLE, "unknown");
        skNode.setOptions(Collections.emptyList());

        Compiler<Object> compiler = new Compiler<>(skNode, Collections.emptyMap());
        StubContext ctx = new StubContext();
        compiler.setContext(ctx);

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));

        // verify that an ErrorStatus was added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("unknown"));
    }

    /** --------------------------------------------------------------------
     *  4. Composite keyword node with a valid composite converter and a
     *     valid child converter.  The resulting chain should be:
     *     Composite -> Dynamic (child).  The composite's convert() method
     *     should combine the child result with its own transform logic.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordValid() throws Exception {
        int COMPOSITE = Node.class.getField("COMPOSITE_KEYWORD").getInt(null);
        int SIMPLE = Node.class.getField("SIMPLE_KEYWORD").getInt(null);

        // child simple keyword node ("inner")
        SimpleKeywordNode childSimple = new SimpleKeywordNode(SIMPLE, "inner");
        childSimple.setOptions(Collections.emptyList());

        // composite node ("comp") whose child is the simple node above
        CompositeNode compNode = new CompositeNode(COMPOSITE, "comp");
        compNode.setOptions(Collections.emptyList());
        compNode.setChildNode(childSimple);

        // map both keywords
        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());
        map.put("inner", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        compiler.setContext(new StubContext());

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof DummyCompositeConverter);

        // the composite should have a child converter of type DummyDynamicConverter
        CompositeConverter<Object> compConv = (CompositeConverter<Object>) head;
        assertNotNull(compConv.getChildConverter());
        assertTrue(compConv.getChildConverter() instanceof DummyDynamicConverter);

        // verify the combined conversion result
        assertEquals("COMPOSITE:DUMMY", compConv.convert(null));
    }

    /** --------------------------------------------------------------------
     *  5. Composite keyword node with *no* converter mapping – the compiler
     *     must emit a literal error converter and record an ErrorStatus.
     * -------------------------------------------------------------------- */
    @Test
    public void testCompileCompositeKeywordInvalid() throws Exception {
        int COMPOSITE = Node.class.getField("COMPOSITE_KEYWORD").getInt(null);
        CompositeNode compNode = new CompositeNode(COMPOSITE, "missing");
        compNode.setOptions(Collections.emptyList());
        compNode.setChildNode(null); // no child needed for this failure case

        Compiler<Object> compiler = new Compiler<>(compNode, Collections.emptyMap());
        StubContext ctx = new StubContext();
        compiler.setContext(ctx);

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[missing]", head.convert(null));

        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("missing"));
    }

    /** --------------------------------------------------------------------
     *  6. Directly test the package‑private createConverter() method for both
     *     success and failure paths.
     * -------------------------------------------------------------------- */
    @Test
    public void testCreateConverterDirect() throws Exception {
        int SIMPLE = Node.class.getField("SIMPLE_KEYWORD").getInt(null);
        SimpleKeywordNode node = new SimpleKeywordNode(SIMPLE, "dummy");
        node.setOptions(Collections.emptyList());

        Map<String, String> map = new HashMap<>();
        map.put("dummy", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(node, map);
        compiler.setContext(new StubContext());

        DynamicConverter<Object> conv = compiler.createConverter(node);
        assertNotNull(conv);
        assertTrue(conv instanceof DummyDynamicConverter);

        // failure – keyword not present
        SimpleKeywordNode badNode = new SimpleKeywordNode(SIMPLE, "unknown");
        badNode.setOptions(Collections.emptyList());
        DynamicConverter<Object> badConv = compiler.createConverter(badNode);
        assertNull(badConv);
    }

    /** --------------------------------------------------------------------
     *  7. Directly test the package‑private createCompositeConverter()
     *     method for both success and failure.
     * -------------------------------------------------------------------- */
    @Test
    public void testCreateCompositeConverterDirect() throws Exception {
        int COMPOSITE = Node.class.getField("COMPOSITE_KEYWORD").getInt(null);
        CompositeNode node = new CompositeNode(COMPOSITE, "comp");
        node.setOptions(Collections.emptyList());

        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(node, map);
        compiler.setContext(new StubContext());

        CompositeConverter<Object> conv = compiler.createCompositeConverter(node);
        assertNotNull(conv);
        assertTrue(conv instanceof DummyCompositeConverter);

        // failure – keyword not present
        CompositeNode badNode = new CompositeNode(COMPOSITE, "missing");
        CompositeConverter<Object> badConv = compiler.createCompositeConverter(badNode);
        assertNull(badConv);
    }
}
