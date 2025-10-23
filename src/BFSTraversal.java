import java.util.*;

public class BFSTraversal implements TraversalStrategy {

    @Override
    public List<Person> ancestors(FamilyTree tree, String personId, int generations) {
        Person start = tree.getPersonOrThrow(personId);
        List<Person> out = new ArrayList<>();
        Queue<Pair> q = new LinkedList<>();
        q.add(new Pair(start, 0));
        while (!q.isEmpty()) {
            Pair p = q.poll();
            if (p.level > generations) continue;
            out.add(p.person);
            if (p.level == generations) continue;
            for (Person parent : p.person.getParents()) {
                q.add(new Pair(parent, p.level + 1));
            }
        }
        return out;
    }

    @Override
    public List<Person> descendants(FamilyTree tree, String personId, int generations) {
        Person start = tree.getPersonOrThrow(personId);
        List<Person> out = new ArrayList<>();
        Queue<Pair> q = new LinkedList<>();
        q.add(new Pair(start, 0));
        while (!q.isEmpty()) {
            Pair p = q.poll();
            if (p.level > generations) continue;
            out.add(p.person);
            if (p.level == generations) continue;
            for (Person c : p.person.getChildren()) {
                q.add(new Pair(c, p.level + 1));
            }
        }
        return out;
    }

    private static class Pair {
        Person person;
        int level;
        Pair(Person p, int l) { person = p; level = l; }
    }
}
