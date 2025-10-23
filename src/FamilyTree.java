import java.util.*;
import java.util.stream.Collectors;

public class FamilyTree {
    private final Map<String, Person> people = new HashMap<>();
    private TraversalStrategy traversalStrategy = new DFSTraversal(); // default

    public void setTraversalStrategy(TraversalStrategy strategy) {
        this.traversalStrategy = Objects.requireNonNull(strategy);
    }

    // add person created by factory
    public Person addPerson(Person p) {
        if (p == null) throw new IllegalArgumentException("Person is null");
        if (people.containsKey(p.getId())) throw new IllegalArgumentException("Duplicate id: " + p.getId());
        people.put(p.getId(), p);
        return p;
    }

    public Person getPersonOrThrow(String id) {
        Person p = people.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown person id: " + id);
        return p;
    }

    public Collection<Person> allPeople() {
        return Collections.unmodifiableCollection(people.values());
    }

    // Link parent -> child
    public void linkParentChild(String parentId, String childId) {
        Person parent = getPersonOrThrow(parentId);
        Person child = getPersonOrThrow(childId);
        if (parent.equals(child)) throw new IllegalArgumentException("Person cannot be parent of themselves");
        if (child.getParents().size() >= 2 && !child.getParents().contains(parent)) {
            throw new IllegalArgumentException("Child already has two parents");
        }
        // prevent cycles: parent cannot be descendant of child
        if (isAncestor(childId, parentId)) {
            throw new IllegalArgumentException("Link would create cycle (parent is a descendant of child)");
        }
        // add links both sides
        parent.addChildInternal(child);
        child.addParentInternal(parent);
    }

    // marriage
    public void marry(String aId, String bId, int year) {
        Person a = getPersonOrThrow(aId);
        Person b = getPersonOrThrow(bId);
        if (a.getSpouseId() != null) throw new IllegalArgumentException(aId + " is already married to " + a.getSpouseId());
        if (b.getSpouseId() != null) throw new IllegalArgumentException(bId + " is already married to " + b.getSpouseId());
        // check years plausibility
        if (year < a.getBirthYear() || year < b.getBirthYear()) {
            throw new IllegalArgumentException("Marriage year before birth");
        }
        a.setSpouseInternal(bId, year);
        b.setSpouseInternal(aId, year);
    }

    public void divorce(String aId, String bId, int year) {
        Person a = getPersonOrThrow(aId);
        Person b = getPersonOrThrow(bId);
        if (!Objects.equals(a.getSpouseId(), bId) || !Objects.equals(b.getSpouseId(), aId)) {
            throw new IllegalArgumentException("They are not married to each other");
        }
        a.endMarriageInternal(year);
        b.endMarriageInternal(year);
    }

    // queries
    public List<Person> ancestorsOf(String personId, int generations) {
        if (generations < 0) throw new IllegalArgumentException("generations must be >= 0");
        return traversalStrategy.ancestors(this, personId, generations);
    }

    public List<Person> descendantsOf(String personId, int generations) {
        if (generations < 0) throw new IllegalArgumentException("generations must be >= 0");
        return traversalStrategy.descendants(this, personId, generations);
    }

    public List<Person> childrenOf(String personId) {
        Person p = getPersonOrThrow(personId);
        return new ArrayList<>(p.getChildren());
    }

    public Optional<Person> spouseOf(String personId) {
        Person p = getPersonOrThrow(personId);
        if (p.getSpouseId() == null) return Optional.empty();
        return Optional.ofNullable(people.get(p.getSpouseId()));
    }

    public List<Person> siblingsOf(String personId) {
        Person p = getPersonOrThrow(personId);
        Set<Person> sibs = new HashSet<>();
        for (Person parent : p.getParents()) {
            for (Person child : parent.getChildren()) {
                if (!child.getId().equals(personId)) sibs.add(child);
            }
        }
        return new ArrayList<>(sibs);
    }

    // optional cousins: first cousins (children of aunts/uncles)
    public List<Person> cousinsOf(String personId) {
        Person p = getPersonOrThrow(personId);
        Set<Person> cousins = new HashSet<>();
        for (Person parent : p.getParents()) {
            for (Person grandParent : parent.getParents()) {
                for (Person uncleOrAunt : grandParent.getChildren()) {
                    if (uncleOrAunt.equals(parent)) continue;
                    cousins.addAll(uncleOrAunt.getChildren());
                }
            }
        }
        return new ArrayList<>(cousins);
    }

    // helper: check if aId is ancestor of bId
    public boolean isAncestor(String ancestorId, String descendantId) {
        Person descendant = people.get(descendantId);
        Person ancestor = people.get(ancestorId);
        if (descendant == null || ancestor == null) return false;
        Set<String> visited = new HashSet<>();
        Deque<Person> stack = new ArrayDeque<>();
        stack.push(descendant);
        while (!stack.isEmpty()) {
            Person cur = stack.pop();
            if (!visited.add(cur.getId())) continue;
            for (Person parent : cur.getParents()) {
                if (parent.getId().equals(ancestorId)) return true;
                stack.push(parent);
            }
        }
        return false;
    }

    // pretty printers
    public void printAncestorsTree(String personId, int generations) {
        List<Person> list = ancestorsOf(personId, generations);
        // convert to tree-like print using DFS but grouping by levels
        printIndentedAncestors(personId, generations, 0, new HashSet<>());
    }

    private void printIndentedAncestors(String id, int maxGen, int curGen, Set<String> seen) {
        Person p = getPersonOrThrow(id);
        printIndent(curGen);
        System.out.println(formatNodeLine(p));
        if (curGen == maxGen) return;
        for (Person parent : p.getParents()) {
            if (seen.contains(parent.getId())) continue;
            seen.add(parent.getId());
            printIndentedAncestors(parent.getId(), maxGen, curGen + 1, seen);
        }
    }

    public void printDescendantsTree(String personId, int generations) {
        printIndentedDesc(personId, generations, 0, new HashSet<>());
    }

    private void printIndentedDesc(String id, int maxGen, int curGen, Set<String> seen) {
        Person p = getPersonOrThrow(id);
        printIndent(curGen);
        System.out.println(formatNodeLine(p));
        if (curGen == maxGen) return;
        for (Person child : p.getChildren()) {
            if (seen.contains(child.getId())) continue;
            seen.add(child.getId());
            printIndentedDesc(child.getId(), maxGen, curGen + 1, seen);
        }
    }

    private String formatNodeLine(Person p) {
        return String.format("- %s %s (b.%d%s)", p.getId(), p.getFullName(), p.getBirthYear(),
                p.getDeathYear() == null ? "" : ", d." + p.getDeathYear());
    }

    private void printIndent(int level) {
        for (int i = 0; i < level; i++) System.out.print("  ");
    }
}
