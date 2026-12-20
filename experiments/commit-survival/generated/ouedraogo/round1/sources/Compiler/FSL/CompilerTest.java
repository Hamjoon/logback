package ch.qos.logback.core.pattern.parser;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CompilerTest {

    /** --------------------------------------------------------------------
     *  Helper classes used only by the test suite
     *  -------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that returns a {@link TestStatusManager}
     * so that we can later inspect the statuses added by {@link Compiler}.
     */
    static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public String getName() { return "test"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setName(String name) {}
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        // The remaining Context methods are irrelevant for the tests; they are left empty.
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public void addInstanceListener(Object listener, int level) {}
        @Override public void removeInstanceListener(Object listener, int level) {}
        @Override public void addInstanceListener(Object listener, String level) {}
        @Override public void removeInstanceListener(Object listener, String level) {}
        @Override public void addInstanceListener(Object listener, String level, int maxDepth) {}
        @Override public void removeInstanceListener(Object listener, String level, int maxDepth) {}
        @Override public void addInstanceListener(Object listener, String level, int maxDepth, boolean includeCurrent) {}
        @Override public void removeInstanceListener(Object listener, String level, int maxDepth, boolean includeCurrent) {}
    }

    /**
     * Simple {@link StatusManager} that records every {@link Status} that is added.
     */
    static class TestStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void add(Status status, int i, int i1) { statuses.add(status); }
        @Override public void add(Status status, int i, String s) { statuses.add(status); }
        @Override public void add(Status status, int i, String s, Throwable throwable) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        // The remaining methods are not needed for the tests.
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, int i, long l, String s) {}
        @Override public void add(Status status, int i, long l, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, int i1) {}
        @Override public void add(Status status, int i, String s, int i1, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, long l) {}
        @Override public void add(Status status, int i, String s, long l, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, String s1) {}
        @Override public void add(Status status, int i, String s, String s1, Throwable throwable) {}
    }

    /**
     * A dummy {@link DynamicConverter} that simply returns a constant string.
     */
    public static class DummyDynamicConverter<E> extends DynamicConverter<E> {
        @Override public String convert(E event) { return "DUMMY_DYNAMIC"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /**
     * A dummy {@link CompositeConverter} that forwards to its child converter.
     */
    public static class DummyCompositeConverter<E> extends CompositeConverter<E> {
        @Override public String convert(E event) {
            Converter<E> child = getChildConverter();
            return (child == null) ? "" : child.convert(event);
        }
        @Override protected String transform(E event, String in) { return in; }
    }

    /** --------------------------------------------------------------------
     *  Utility methods for building the node chain used by the tests
     *  -------------------------------------------------------------------- */

    /**
     * Creates a literal node (type {@link Node#LITERAL}) containing the supplied text.
     */
    private SimpleKeywordNode literalNode(String text) {
        return new SimpleKeywordNode(Node.LITERAL, text);
    }

    /**
     * Creates a simple‑keyword node (type {@link Node#SIMPLE_KEYWORD}) with the given
     * keyword and, optionally, a list of options.
     */
    private SimpleKeywordNode simpleKeywordNode(String keyword, List<String> options) {
        SimpleKeywordNode n = new SimpleKeywordNode(Node.SIMPLE_KEYWORD, keyword);
        if (options != null) {
            n.setOptions(options);
        }
        return n;
    }

    /**
     * Creates a composite node (type {@link Node#COMPOSITE_KEYWORD}) that has a
     * single child node.
     */
    private CompositeNode compositeNode(String keyword, Node child) {
        CompositeNode cn = new CompositeNode(Node.COMPOSITE_KEYWORD, keyword);
        cn.setChildNode(child);
        return cn;
    }

    /** --------------------------------------------------------------------
     *  Test cases
     *  -------------------------------------------------------------------- */

    @Test
    public void compile_shouldCreateLiteralConverterForLiteralNode() {
        // arrange
        Node lit = literalNode("Hello World");
        Compiler<Object> compiler = new Compiler<>(lit, Collections.emptyMap());
        compiler.setContext(new TestContext());

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("Hello World", head.convert(null));
        assertNull(head.getNext());
    }

    @Test
    public void compile_shouldCreateDynamicConverterWhenKeywordIsRegistered() {
        // arrange: a simple keyword node whose keyword maps to DummyDynamicConverter
        Node kw = simpleKeywordNode("dmy", Arrays.asList("opt1", "opt2"));
        Map<String, String> map = new HashMap<>();
        map.put("dmy", DummyDynamicConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(kw, map);
        compiler.setContext(new TestContext());

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof DummyDynamicConverter);
        // the converter should have received the option list we supplied
        DummyDynamicConverter<Object> d = (DummyDynamicConverter<Object>) head;
        assertEquals("opt1", d.getFirstOption());
        assertEquals(Arrays.asList("opt1", "opt2"), d.getOptionList());
        assertEquals("DUMMY_DYNAMIC", head.convert(null));
    }

    @Test
    public void compile_shouldInsertErrorLiteralWhenKeywordIsNotRegistered() {
        // arrange: a simple keyword node with an unknown keyword
        Node unknown = simpleKeywordNode("unknown", null);
        Compiler<Object> compiler = new Compiler<>(unknown, Collections.emptyMap());
        TestContext ctx = new TestContext();
        compiler.setContext(ctx);

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        // The literal should be the parser‑error placeholder
        assertEquals("%PARSER_ERROR[unknown]", head.convert(null));

        // a corresponding ErrorStatus must have been added to the context's status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("unknown"));
    }

    @Test
    public void compile_shouldCreateCompositeConverterWithChildConverter() {
        // arrange:
        //   composite node "comp" whose child is a literal node "inner"
        Node childLit = literalNode("inner");
        CompositeNode compNode = compositeNode("comp", childLit);

        Map<String, String> map = new HashMap<>();
        map.put("comp", DummyCompositeConverter.class.getName());

        Compiler<Object> compiler = new Compiler<>(compNode, map);
        compiler.setContext(new TestContext());

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof DummyCompositeConverter);
        DummyCompositeConverter<Object> comp = (DummyCompositeConverter<Object>) head;

        // the child converter of the composite must be a LiteralConverter with text "inner"
        Converter<Object> child = comp.getChildConverter();
        assertNotNull(child);
        assertTrue(child instanceof LiteralConverter);
        assertEquals("inner", child.convert(null));

        // invoking convert on the composite should forward to the child
        assertEquals("inner", comp.convert(null));
    }

    @Test
    public void compile_shouldInsertErrorLiteralWhenCompositeConverterInstantiationFails() {
        // arrange: composite node whose keyword points to a non‑existent class
        CompositeNode badComp = compositeNode("badComp", literalNode("x"));
        Map<String, String> map = new HashMap<>();
        map.put("badComp", "non.existing.ClassName"); // will cause instantiation failure

        Compiler<Object> compiler = new Compiler<>(badComp, map);
        TestContext ctx = new TestContext();
        compiler.setContext(ctx);

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        // parser error placeholder must be present
        assertEquals("%PARSER_ERROR[badComp]", head.convert(null));

        // an ErrorStatus must have been recorded
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("badComp"));
    }

    @Test
    public void createConverter_shouldReturnNullAndLogErrorWhenClassCannotBeInstantiated() {
        // arrange: a keyword that maps to a class which exists but does not extend DynamicConverter
        Map<String, String> map = new HashMap<>();
        map.put("notDynamic", LiteralConverter.class.getName()); // wrong type

        SimpleKeywordNode node = simpleKeywordNode("notDynamic", null);
        Compiler<Object> compiler = new Compiler<>(node, map);
        TestContext ctx = new TestContext();
        compiler.setContext(ctx);

        // act
        DynamicConverter<Object> result = compiler.createConverter(node);

        // assert
        assertNull(result);
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("notDynamic"));
    }

    @Test
    public void createCompositeConverter_shouldReturnNullAndLogErrorWhenKeywordIsMissing() {
        // arrange: empty map → keyword not registered
        Compiler<Object> compiler = new Compiler<>(null, Collections.emptyMap());
        compiler.setContext(new TestContext());

        CompositeNode node = compositeNode("missing", literalNode("y"));

        // act
        CompositeConverter<Object> result = compiler.createCompositeConverter(node);

        // assert
        assertNull(result);
        // error status should have been added
        List<Status> statuses = ((TestContext) compiler.getContext()).getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0) instanceof ErrorStatus);
        assertTrue(statuses.get(0).getMessage().contains("missing"));
    }

    @Test
    public void addToList_shouldBuildANonEmptyLinkedListOfConverters() {
        // arrange
        Node n1 = literalNode("first");
        Node n2 = literalNode("second");
        n1.setNext(n2);

        Compiler<Object> compiler = new Compiler<>(n1, Collections.emptyMap());
        compiler.setContext(new TestContext());

        // act
        Converter<Object> head = compiler.compile();

        // assert
        assertNotNull(head);
        assertTrue(head instanceof LiteralConverter);
        assertEquals("first", head.convert(null));

        Converter<Object> second = head.getNext();
        assertNotNull(second);
        assertTrue(second instanceof LiteralConverter);
        assertEquals("second", second.convert(null));

        assertNull(second.getNext());
    }
}
