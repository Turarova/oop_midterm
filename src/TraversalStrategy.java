import java.util.List;

public interface TraversalStrategy {
    // ancestors: returns list from self (generation 0) outward in some order, up to generations
    List<Person> ancestors(FamilyTree tree, String personId, int generations);

    List<Person> descendants(FamilyTree tree, String personId, int generations);
}
