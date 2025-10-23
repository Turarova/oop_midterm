import java.util.*;

public class DFSTraversal implements TraversalStrategy {

    private FamilyTree tree;
    private String personId;
    private int generations;

    @Override
    public List<Person> ancestors(FamilyTree tree, String personId, int generations) {
        this.tree = tree;
        this.personId = personId;
        this.generations = generations;
        Person start = tree.getPersonOrThrow(personId);
        List<Person> list = new ArrayList<>();
        dfsAncestors(start, 0, generations, list);
        return list;
    }

    private void dfsAncestors(Person p, int level, int max, List<Person> out) {
        if (level > max) return;
        out.add(p);
        if (level == max) return;
        for (Person parent : p.getParents()) {
            dfsAncestors(parent, level + 1, max, out);
        }
    }

    @Override
    public List<Person> descendants(FamilyTree tree, String personId, int generations) {
        Person start = tree.getPersonOrThrow(personId);
        List<Person> list = new ArrayList<>();
        dfsDesc(start, 0, generations, list);
        return list;
    }

    private void dfsDesc(Person p, int level, int max, List<Person> out) {
        if (level > max) return;
        out.add(p);
        if (level == max) return;
        for (Person c : p.getChildren()) {
            dfsDesc(c, level + 1, max, out);
        }
    }
}
