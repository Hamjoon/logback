package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class CompilerTest {

    /* -------------------------------------------------------------
     * Helper classes – tiny concrete implementations of the abstract
     * converters used by the Compiler.  They are deliberately simple;
     * they only need to be instantiable and to expose their class type.
     * ----------------------------------------------------------- */
    static class SimpleDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return "dyn";
        }
    }

    static class SimpleCompositeConverter extends CompositeConverter<Object> {
        @Override
        public String convert(Object event) {
            // use the child converter if present
            Converter<Object> child = getChildConverter();
            return (child == null) ? "comp" : child.convert(event);
        }

        @Override
        protected String transform(Object event, String in) {
            return "[" + in + "]";
        }
    }

    /* -------------------------------------------------------------
     * Very small StatusManager implementation that records the
     * statuses added via add(Status).  This allows the tests to
     * assert that error statuses are produced when expected.
     * ----------------------------------------------------------- */
    static class RecordingStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of StatusManager are not used by the
        // Compiler – they can be left as no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public void add(Status s) {}
        @Override public void add(Status s, int i) {}
        @Override public void addAll(List<Status> statusList) {}
    }

    /* -------------------------------------------------------------
     * Minimal Context implementation – only getStatusManager() is
     * required for the Compiler to forward error statuses.
     * ----------------------------------------------------------- */
    static class DummyContext implements Context {
        private final StatusManager statusManager;

        DummyContext(StatusManager sm) {
            this.statusManager = sm;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }

        // All other Context methods are irrelevant for these tests.
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setName(String name) {}
        @Override public String getName() { return "dummy"; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void setTurboFilterList(List<ch.qos.logback.core.turbo.TurboFilter> list) {}
        @Override public List<ch.qos.logback.core.turbo.TurboFilter> getTurboFilterList() { return Collections.emptyList(); }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public void setObject(Object o) {}
        @Override public Object getObject() { return null; }
        @Override public void setProperty(String key, String value) {}
        @Override public String getProperty(String key) { return null; }
    }

    /* -------------------------------------------------------------
     * Utility method to build a simple literal node.
     * ----------------------------------------------------------- */
    private Node literalNode(String literal) {
        Node n = new Node();
        // The real Node class defines static constants for the types.
        // They are public, so we can refer to them directly.
        try {
            java.lang.reflect.Field f = Node.class.getField("LITERAL");
            int type = f.getInt(null);
            java.lang.reflect.Method setType = Node.class.getMethod("setType", int.class);
            setType.invoke(n, type);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try {
            java.lang.reflect.Method setValue = Node.class.getMethod("setValue", Object.class);
            setValue.invoke(n, literal);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return n;
    }

    /* -------------------------------------------------------------
     * Utility method to build a simple keyword node.
     * ----------------------------------------------------------- */
    private SimpleKeywordNode simpleKeywordNode(String keyword) {
        // Node.SIMPLE_KEYWORD is a public static int field.
        int type;
        try {
            java.lang.reflect.Field f = Node.class.getField("SIMPLE_KEYWORD");
            type = f.getInt(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return new SimpleKeywordNode(type, keyword);
    }

    /* -------------------------------------------------------------
     * Utility method to build a composite keyword node.
     * ----------------------------------------------------------- */
    private CompositeNode compositeNode(String keyword, Node child) {
        int type;
        try {
            java.lang.reflect.Field f = Node.class.getField("COMPOSITE_KEYWORD");
            type = f.getInt(null);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        CompositeNode cn = new CompositeNode(type, keyword);
        cn.setChildNode(child);
        return cn;
    }

    /* -------------------------------------------------------------
     * Test 1 – a single literal node produces a LiteralConverter.
     * ----------------------------------------------------------- */
    @Test
    public void compile_singleLiteral_returnsLiteralConverter() {
        Node literal = literalNode("hello");
        Compiler<Object> compiler = new Compiler<>(literal, Collections.emptyMap());

        Converter<Object> head = compiler.compile();
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("hello", ((LiteralConverter<Object>) head).convert(null));
        assertNull(head.getNext());
    }

    /* -------------------------------------------------------------
     * Test 2 – a simple keyword node with a registered converter
     *           yields the supplied DynamicConverter.
     * ----------------------------------------------------------- */
    @Test
    public void compile_simpleKeyword_withRegisteredConverter() {
        SimpleKeywordNode skn = simpleKeywordNode("msg");
        Node top = skn; // single node chain

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("msg", SimpleDynamicConverter::new);

        Compiler<Object> compiler = new Compiler<>(top, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof SimpleDynamicConverter);
        assertEquals("dyn", head.convert(null));
        assertNull(head.getNext());
    }

    /* -------------------------------------------------------------
     * Test 3 – a simple keyword without a registered converter results
     *           in a LiteralConverter containing %PARSER_ERROR[…] and an
     *           ErrorStatus is added to the status manager.
     * ----------------------------------------------------------- */
    @Test
    public void compile_simpleKeyword_missingConverter_producesErrorLiteral() {
        SimpleKeywordNode skn = simpleKeywordNode("unknown");
        Node top = skn;

        RecordingStatusManager sm = new RecordingStatusManager();
        DummyContext ctx = new DummyContext(sm);
        Compiler<Object> compiler = new Compiler<>(top, Collections.emptyMap());
        compiler.setContext(ctx); // make the compiler aware of the status manager

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[unknown]", ((LiteralConverter<Object>) head).convert(null));

        // Verify that exactly one ErrorStatus has been recorded and that it
        // mentions the missing conversion word.
        assertEquals(1, sm.statuses.size());
        Status s = sm.statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertTrue(s.getMessage().contains("[unknown] is not a valid conversion word"));
    }

    /* -------------------------------------------------------------
     * Test 4 – a composite keyword with a proper CompositeConverter
     *           and a child literal node builds a nested converter tree.
     * ----------------------------------------------------------- */
    @Test
    public void compile_compositeKeyword_withValidCompositeConverter() {
        // child literal node that will become the child of the composite
        Node childLiteral = literalNode("inner");
        CompositeNode cn = compositeNode("color", childLiteral);
        Node top = cn;

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("color", SimpleCompositeConverter::new);

        Compiler<Object> compiler = new Compiler<>(top, map);
        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof SimpleCompositeConverter);
        // The composite should have a child converter that is a LiteralConverter
        SimpleCompositeConverter comp = (SimpleCompositeConverter) head;
        Converter<Object> child = comp.getChildConverter();
        assertNotNull(child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("inner", child.convert(null));

        // The composite's own conversion should delegate to its child
        assertEquals("inner", comp.convert(null));
    }

    /* -------------------------------------------------------------
     * Test 5 – a composite keyword whose supplier returns a non‑composite
     *           converter triggers a ClassCastException, an error is
     *           logged and a literal error converter is placed into the list.
     * ----------------------------------------------------------- */
    @Test
    public void compile_compositeKeyword_withWrongConverterType() {
        Node childLiteral = literalNode("leaf");
        CompositeNode cn = compositeNode("badComposite", childLiteral);
        Node top = cn;

        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        // Supplier returns a SimpleDynamicConverter (not a CompositeConverter)
        map.put("badComposite", SimpleDynamicConverter::new);

        RecordingStatusManager sm = new RecordingStatusManager();
        DummyContext ctx = new DummyContext(sm);
        Compiler<Object> compiler = new Compiler<>(top, map);
        compiler.setContext(ctx);

        Converter<Object> head = compiler.compile();

        // Because the composite could not be created, the compiler should
        // fall back to a LiteralConverter containing the parser error.
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[badComposite]", ((LiteralConverter<Object>) head).convert(null));

        // An error status must have been recorded.
        assertEquals(1, sm.statuses.size());
        Status s = sm.statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertTrue(s.getMessage().contains("Failed to cast as CompositeConverter"));
    }

    /* -------------------------------------------------------------
     * Test 6 – a composite keyword without any registered converter
     *           results in a literal parser‑error converter and a status.
     * ----------------------------------------------------------- */
    @Test
    public void compile_compositeKeyword_missingConverter() {
        Node childLiteral = literalNode("x");
        CompositeNode cn = compositeNode("missingComp", childLiteral);
        Node top = cn;

        RecordingStatusManager sm = new RecordingStatusManager();
        DummyContext ctx = new DummyContext(sm);
        Compiler<Object> compiler = new Compiler<>(top, Collections.emptyMap());
        compiler.setContext(ctx);

        Converter<Object> head = compiler.compile();

        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("%PARSER_ERROR[missingComp]", ((LiteralConverter<Object>) head).convert(null));

        assertEquals(1, sm.statuses.size());
        Status s = sm.statuses.get(0);
        assertTrue(s instanceof ErrorStatus);
        assertTrue(s.getMessage().contains("There is no conversion class registered for composite conversion word"));
    }

    /* -------------------------------------------------------------
     * Test 7 – compile a mixed list (literal → simple → composite) and
     *           verify the ordering of the resulting converter chain.
     * ----------------------------------------------------------- */
    @Test
    public void compile_mixedNodeChain_preservesOrder() {
        // literal node
        Node lit = literalNode("first");

        // simple keyword node
        SimpleKeywordNode skn = simpleKeywordNode("msg");
        lit.setNext(skn);

        // composite node with a child literal
        Node childLit = literalNode("inner");
        CompositeNode cn = compositeNode("color", childLit);
        skn.setNext(cn);

        // map supplies both a DynamicConverter and a CompositeConverter
        Map<String, Supplier<DynamicConverter>> map = new HashMap<>();
        map.put("msg", SimpleDynamicConverter::new);
        map.put("color", SimpleCompositeConverter::new);

        Compiler<Object> compiler = new Compiler<>(lit, map);
        Converter<Object> head = compiler.compile();

        // verify chain length = 3
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("first", ((LiteralConverter<Object>) head).convert(null));

        Converter<Object> second = head.getNext();
        assertNotNull(second);
        assertTrue(second instanceof SimpleDynamicConverter);
        assertEquals("dyn", second.convert(null));

        Converter<Object> third = second.getNext();
        assertNotNull(third);
        assertTrue(third instanceof SimpleCompositeConverter);
        SimpleCompositeConverter comp = (SimpleCompositeConverter) third;
        assertNotNull(comp.getChildConverter());
        assertTrue(comp.getChildConverter() instanceof LiteralConverter);
        assertEquals("inner", comp.getChildConverter().convert(null));

        // there should be no further converters
        assertNull(comp.getNext());
    }
}
