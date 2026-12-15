/* Glazed Lists                                                 (c) 2003-2006 */
/* http://publicobject.com/glazedlists/                      publicobject.com,*/
/*                                                     O'Dell Engineering Ltd.*/
package ca.odell.glazedlists;

import ca.odell.glazedlists.impl.testing.AtLeastMatcherEditor;
import ca.odell.glazedlists.impl.testing.GlazedListsTests;
import ca.odell.glazedlists.impl.testing.ListConsistencyListener;
import ca.odell.glazedlists.matchers.AbstractMatcherEditor;
import ca.odell.glazedlists.matchers.Matcher;
import ca.odell.glazedlists.matchers.MatcherEditor;
import ca.odell.glazedlists.matchers.Matchers;
import ca.odell.glazedlists.matchers.TextMatcherEditor;

import java.util.List;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests the generic FilterList class.
 */
public class FilterListTest {

    /**
     * This test ensures FilterList's generic arguments are correct.
     * Specifically, a FilterList<E> should be able to accept any Matcher<? super E>
     * and MatcherEditor<? super E>. In other words:
     *
     * <p>FilterList<Number> can accept a Matcher<Number> or Matcher<Object>, but not
     * a Matcher<Integer>.
     *
     * <p>FilterList<Number> can accept a MatcherEditor<Number> or MatcherEditor<Object>, but not
     * a MatcherEditor<Integer>.
     */
    @Test
    public void testGenericsCompile() {
        final Matcher<Number> numberMatcher = GlazedListsTests.matchAtLeast(0);
        final MatcherEditor<Number> numberMatcherEditor = new AtLeastMatcherEditor();

        // constructor should accept Matcher<Object>
        new FilterList<>(new BasicEventList<Number>(), Matchers.falseMatcher());
        // constructor should accept Matcher<Number>
        new FilterList<>(new BasicEventList<Number>(), numberMatcher);
        // constructor should accept MatcherEditor<Object>
        new FilterList<>(new BasicEventList<Number>(), new AllOrNothingMatcherEditor());
        // constructor should accept MatcherEditor<Number>
        new FilterList<>(new BasicEventList<Number>(), numberMatcherEditor);

        final FilterList<Number> filtered = new FilterList<>(new BasicEventList<Number>());
        // setMatcher should accept Matcher<Object>
        filtered.setMatcher(Matchers.falseMatcher());
        // setMatcher should accept Matcher<Number>
        filtered.setMatcher(numberMatcher);
        // setMatcher should accept MatcherEditor<Object>
        filtered.setMatcherEditor(new AllOrNothingMatcherEditor());
        // setMatcher should accept MatcherEditor<Number>
        filtered.setMatcherEditor(numberMatcherEditor);
    }

    @Test
    public void testRemovedValueInListEvent() {
        // construct a (contrived) list of initial values
        EventList<String> original = new BasicEventList<>();
        original.addAll(GlazedListsTests.stringToList("LIMPBIZKIT"));

        CollectionMatcherEditor<String> collectionMatcherEditor = new CollectionMatcherEditor<>();
        FilterList<String> filtered = new FilterList<>(original, collectionMatcherEditor);

        ListConsistencyListener<String> listConsistencyListener = ListConsistencyListener.install(filtered);
        listConsistencyListener.setPreviousElementTracked(true);

        original.removeAll(GlazedListsTests.stringToList("MI"));
        assertEquals(GlazedListsTests.stringToList("LPBZKT"), filtered);

        // constrained
        collectionMatcherEditor.setCollection(GlazedListsTests.stringToList("LPBZ"));
        assertEquals(GlazedListsTests.stringToList("LPBZ"), filtered);

        // changed
        collectionMatcherEditor.setCollection(GlazedListsTests.stringToList("PBZT"));
        assertEquals(GlazedListsTests.stringToList("PBZT"), filtered);

        // relaxed
        collectionMatcherEditor.setCollection(GlazedListsTests.stringToList("LPBZT"));
        assertEquals(GlazedListsTests.stringToList("LPBZT"), filtered);

        // match none
        collectionMatcherEditor.matchNone();
        assertEquals(GlazedListsTests.stringToList(""), filtered);

        // match all
        collectionMatcherEditor.matchAll();
        assertEquals(GlazedListsTests.stringToList("LPBZKT"), filtered);
    }


    @Test
    public void testReplacedValueInListEvent() {
        // construct a (contrived) list of initial values
        EventList<String> original = new BasicEventList<>();
        original.addAll(GlazedListsTests.stringToList("LIMPBIZKIT"));

        CollectionMatcherEditor<String> collectionMatcherEditor = new CollectionMatcherEditor<>();
        collectionMatcherEditor.setCollection(GlazedListsTests.stringToList("LIPBZ"));
        FilterList<String> filtered = new FilterList<>(original, collectionMatcherEditor);
        assertEquals(GlazedListsTests.stringToList("LIPBIZI"), filtered);

        ListConsistencyListener<String> listConsistencyListener = ListConsistencyListener.install(filtered);
        listConsistencyListener.setPreviousElementTracked(true);

        // updated with no change
        original.set(0, "Z");
        assertEquals(GlazedListsTests.stringToList("ZIPBIZI"), filtered);

        // updated out
        original.set(4, "E");
        assertEquals(GlazedListsTests.stringToList("ZIPIZI"), filtered);

        // updated in
        original.set(2, "Z");
        assertEquals(GlazedListsTests.stringToList("ZIZPIZI"), filtered);
    }

    /**
     * This test demonstrates Issue 213.
     */
    @Test
    public void testRelax() {
        // construct a (contrived) list of initial values
        EventList<Integer> original = new BasicEventList<>();
        List<Integer> values = GlazedListsTests.intArrayToIntegerCollection(new int [] { 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 10, 10, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 0, 10, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 10, 1 });
        original.addAll(values);

        // prepare a filter to filter our list
        AtLeastMatcherEditor editor = new AtLeastMatcherEditor();
        FilterList<Integer> myFilterList = new FilterList<>(original, editor);
        ListConsistencyListener<Integer> listConsistencyListener = ListConsistencyListener.install(myFilterList);
        listConsistencyListener.setPreviousElementTracked(true);


        // relax the list
        editor.setMinimum(11);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(10);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(0);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(10);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(11);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(0);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));

        // now try constrain
        values = GlazedListsTests.intArrayToIntegerCollection(new int[] { 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 10, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11, 11 });
        original.clear();
        original.addAll(values);

        // constrain the list
        editor.setMinimum(10);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(11);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(12);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(10);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));

        // now try more changes
        values = GlazedListsTests.intArrayToIntegerCollection(new int[] { 8, 6, 7, 5, 3, 0, 9 });
        original.clear();
        original.addAll(values);

        // constrain the list
        editor.setMinimum(5);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(10);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(1);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(0);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));
        editor.setMinimum(1);
        assertEquals(myFilterList, Matchers.select(original, editor.getMatcher()));

    }

	/**
	 * Test Matchers that fire matchAll() and matchNone() events.
	 */
	@Test
	public void testMatchAllOrNothing() {
		EventList<Integer> baseList = new BasicEventList<>();
		baseList.add(Integer.valueOf(1));
		baseList.add(Integer.valueOf(2));
		baseList.add(Integer.valueOf(3));
		baseList.add(Integer.valueOf(4));
		baseList.add(Integer.valueOf(5));

		AllOrNothingMatcherEditor matcher = new AllOrNothingMatcherEditor();
		FilterList<Integer> filterList = new FilterList<>(baseList,matcher);
        ListConsistencyListener<Integer> listConsistencyListener = ListConsistencyListener.install(filterList);
        listConsistencyListener.setPreviousElementTracked(true);

		// Test initial size
		assertEquals(5, filterList.size());

		// Clear it
		matcher.showAll(false);
		assertEquals(0, filterList.size());

		// Clear it again
		matcher.showAll(false);
		assertEquals(0, filterList.size());

		// Put it back
		matcher.showAll(true);
		assertEquals(5, filterList.size());

		// Put it back again
		matcher.showAll(true);
		assertEquals(5, filterList.size());
	}

    @Test
    public void testDispose() {
        EventList<String> baseList = GlazedLists.eventListOf("A", "B", "C", "C", "B", "A");
        FilterList<String> filterList = new FilterList<>(baseList);

        GlazedListsTests.ListEventCounter<String> counter = new GlazedListsTests.ListEventCounter<>();
        filterList.addListEventListener(counter);

        TextMatcherEditor<String> editor = new TextMatcherEditor<>(GlazedLists.toStringTextFilterator());
        filterList.setMatcherEditor(editor);

        assertEquals(0, counter.getCountAndReset());

        editor.setFilterText(new String[] {"B"});
        assertEquals(1, counter.getCountAndReset());

        // dispose() should not produce any ListEvents, and the MatcherEditor should be nulled out
        filterList.dispose();
        assertEquals(0, counter.getCountAndReset());

        // the editor should have been disconnected during dispose(), so this should produce no ListEvent
        editor.setFilterText(new String[] {"C"});
        assertEquals(0, counter.getCountAndReset());
    }

    @Test
    public void testInsertAfterMiddle() {
        EventList<Integer> original = new BasicEventList<>();
        original.addAll(List.of(20, 29, 30));
        FilterList<Integer> filtered = new FilterList<>(original, value -> value % 10 == 0);
        filtered.insertAfter(0, 21);
        assertEquals(List.of(20, 21, 29, 30), original);
    }

    @Test
    public void testInsertAfterEnd() {
        EventList<Integer> original = new BasicEventList<>();
        original.addAll(List.of(0, 1, 2, 3, 100, 101));
        FilterList<Integer> filtered = new FilterList<>(original, value -> value < 10);
        filtered.insertAfter(3, 4);
        assertEquals(List.of(0, 1, 2, 3, 4, 100, 101), original);
    }
}

/**
 * Matcher that allows testing matchAll() and matchNone().
 */
class AllOrNothingMatcherEditor extends AbstractMatcherEditor<Object> {
    /**
     * @param state True show everything, otherwise show nothing
     */
    public void showAll(boolean state) {
        if (state) {
            fireMatchAll();
        } else {
            fireMatchNone();
        }
    }
}
