//import java.util.*;
//import java.util.regex.Matcher;
//import java.util.regex.Pattern;
//
//public class Cli {
//    private final FamilyTree tree = new FamilyTree();
//    private final Scanner scanner = new Scanner(System.in);
//
//    public static void main(String[] args) {
//        new Cli().run();
//    }
//
//    public void run() {
//        printWelcome();
//        while (true) {
//            System.out.print("> ");
//            if (!scanner.hasNextLine()) break;
//            String line = scanner.nextLine().trim();
//            if (line.isEmpty()) continue;
//            if (line.equalsIgnoreCase("EXIT") || line.equalsIgnoreCase("QUIT")) break;
//            try {
//                handle(line);
//            } catch (Exception ex) {
//                System.out.println("ERROR: " + ex.getMessage());
//            }
//        }
//        System.out.println("Bye.");
//    }
//
//    private void printWelcome() {
//        System.out.println("FamilyTree CLI — simple in-memory family tree");
//        System.out.println("Commands: ADD_PERSON, ADD_PARENT_CHILD, MARRY, DIVORCE, ANCESTORS, DESCENDANTS, SIBLINGS, CHILDREN, SPOUSE, SHOW, COUSINS, SET_STRATEGY, HELP, EXIT");
//    }
//
//    private void handle(String line) {
//        String cmd = line.split("\\s+", 2)[0].toUpperCase();
//        String rest = line.length() > cmd.length() ? line.substring(cmd.length()).trim() : "";
//        switch (cmd) {
//            case "ADD_PERSON":
//                cmdAddPerson(rest);
//                break;
//            case "ADD_PARENT_CHILD":
//                cmdAddParentChild(rest);
//                break;
//            case "MARRY":
//                cmdMarry(rest);
//                break;
//            case "DIVORCE":
//                cmdDivorce(rest);
//                break;
//            case "ANCESTORS":
//                cmdAncestors(rest);
//                break;
//            case "DESCENDANTS":
//                cmdDescendants(rest);
//                break;
//            case "SIBLINGS":
//                cmdSiblings(rest);
//                break;
//            case "CHILDREN":
//                cmdChildren(rest);
//                break;
//            case "SPOUSE":
//                cmdSpouse(rest);
//                break;
//            case "SHOW":
//                cmdShow(rest);
//                break;
//            case "COUSINS":
//                cmdCousins(rest);
//                break;
//            case "SET_STRATEGY":
//                cmdSetStrategy(rest);
//                break;
//            case "HELP":
//                printHelp();
//                break;
//            default:
//                System.out.println("Unknown command. Type HELP.");
//        }
//    }
//
//    private void printHelp() {
//        System.out.println("Usage examples:");
//        System.out.println("ADD_PERSON \"Full Name\" FEMALE 1975 [1980]");
//        System.out.println("ADD_PARENT_CHILD <parentId> <childId>");
//        System.out.println("MARRY P001 P002 2009");
//        System.out.println("DIVORCE P001 P002 2015");
//        System.out.println("ANCESTORS P003 2");
//        System.out.println("SET_STRATEGY DFS|BFS");
//    }
//
//    private void cmdAddPerson(String args) {
//        // parse: "Name in quotes" GENDER birth [death]
//        Pattern p = Pattern.compile("^\"([^\"]+)\"\\s+(MALE|FEMALE|OTHER)\\s+(\\d{3,4})(?:\\s+(\\d{3,4}))?$", Pattern.CASE_INSENSITIVE);
//        Matcher m = p.matcher(args);
//        if (!m.matches()) {
//            throw new IllegalArgumentException("Invalid ADD_PERSON syntax");
//        }
//        String name = m.group(1);
//        Gender g = Gender.valueOf(m.group(2).toUpperCase());
//        int birth = Integer.parseInt(m.group(3));
//        Integer death = m.group(4) != null ? Integer.parseInt(m.group(4)) : null;
//        Person pObj = PersonFactory.createPerson(name, g, birth, death);
//        tree.addPerson(pObj);
//        System.out.println(pObj.getId());
//    }
//
//    private void cmdAddParentChild(String args) {
//        String[] toks = args.split("\\s+");
//        if (toks.length != 2) throw new IllegalArgumentException("ADD_PARENT_CHILD requires 2 ids");
//        tree.linkParentChild(toks[0], toks[1]);
//        System.out.println("OK");
//    }
//
//    private void cmdMarry(String args) {
//        String[] toks = args.split("\\s+");
//        if (toks.length != 3) throw new IllegalArgumentException("MARRY requires two ids and year");
//        tree.marry(toks[0], toks[1], Integer.parseInt(toks[2]));
//        System.out.println("OK");
//    }
//
//    private void cmdDivorce(String args) {
//        String[] toks = args.split("\\s+");
//        if (toks.length != 3) throw new IllegalArgumentException("DIVORCE requires two ids and year");
//        tree.divorce(toks[0], toks[1], Integer.parseInt(toks[2]));
//        System.out.println("OK");
//    }
//
//    private void cmdAncestors(String args) {
//        String[] toks = args.split("\\s+");
//        if (toks.length != 2) throw new IllegalArgumentException("ANCESTORS requires id and generations");
//        String id = toks[0]; int gen = Integer.parseInt(toks[1]);
//        tree.printAncestorsTree(id, gen);
//    }
//
//    private void cmdDescendants(String args) {
//        String[] toks = args.split("\\s+");
//        if (toks.length != 2) throw new IllegalArgumentException("DESCENDANTS requires id and generations");
//        String id = toks[0]; int gen = Integer.parseInt(toks[1]);
//        tree.printDescendantsTree(id, gen);
//    }
//
//    private void cmdSiblings(String args) {
//        String id = args.trim();
//        List<Person> sibs = tree.siblingsOf(id);
//        if (sibs.isEmpty()) System.out.println("<none>");
//        else sibs.forEach(s -> System.out.println(s.shortSummary()));
//    }
//
//    private void cmdChildren(String args) {
//        String id = args.trim();
//        List<Person> kids = tree.childrenOf(id);
//        if (kids.isEmpty()) System.out.println("<none>");
//        else kids.forEach(k -> System.out.println(k.shortSummary()));
//    }
//
//    private void cmdSpouse(String args) {
//        String id = args.trim();
//        Optional<Person> spouse = tree.spouseOf(id);
//        spouse.ifPresentOrElse(s -> System.out.println(s.shortSummary()), () -> System.out.println("<none>"));
//    }
//
//    private void cmdShow(String args) {
//        String id = args.trim();
//        Person p = tree.getPersonOrThrow(id);
//        System.out.println(p.shortSummary());
//    }
//
//    private void cmdCousins(String args) {
//        String id = args.trim();
//        List<Person> cousins = tree.cousinsOf(id);
//        if (cousins.isEmpty()) System.out.println("<none>");
//        else cousins.forEach(c -> System.out.println(c.shortSummary()));
//    }
//
//    private void cmdSetStrategy(String args) {
//        String s = args.trim().toUpperCase();
//        if (s.equals("DFS")) tree.setTraversalStrategy(new DFSTraversal());
//        else if (s.equals("BFS")) tree.setTraversalStrategy(new BFSTraversal());
//        else throw new IllegalArgumentException("Unknown strategy. Use DFS or BFS.");
//        System.out.println("Strategy set to " + s);
//    }
//}
