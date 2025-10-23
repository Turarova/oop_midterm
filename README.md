# Family Tree CLI — In-Memory Java Application

## Description

This is a console-based Family Tree application written in Java 17+.  
It models people and their relationships (parent–child, spouses), supports queries (ancestors, descendants, siblings, children, spouse, cousins), and demonstrates key OOP concepts and design patterns.  
All data is stored in memory; no database is used.

---

## Features

- Add people with `ADD_PERSON "Full Name" Gender BirthYear [DeathYear]`
- Link parent and child: `ADD_PARENT_CHILD <ParentID> <ChildID>`
- Marry/divorce: `MARRY <ID1> <ID2> <Year>`, `DIVORCE <ID1> <ID2> <Year>`
- Query ancestors/descendants: `ANCESTORS <ID> <Generations>`, `DESCENDANTS <ID> <Generations>`
- List siblings, children, spouse, and cousins
- Flexible traversal strategy: `SET_STRATEGY DFS` / `SET_STRATEGY BFS`
- Show one-line summary of a person: `SHOW <ID>`
- Clear input validation and error handling

---

## OOP Concepts & Design Patterns

### Encapsulation

- All fields are `private` in `Person`, mutations through validated setters.
- Computed methods: `isAlive()`, `ageIn(int year)`.

### Inheritance & Polymorphism

- `Person` is abstract.
- Subclasses `Adult` and `Minor` for specialized rules.
- Runtime polymorphism for traversal/rendering strategies.

### Interfaces / Abstraction

- `TraversalStrategy` interface with implementations `DFSTraversal` and `BFSTraversal`.
- `Renderer` interface with `IndentedTreeRenderer` and `LineRenderer`.

### Design Patterns

- **Composite**: `Person` + `children` list allows tree-like operations.
- **Strategy**: `TraversalStrategy` enables switching between DFS/BFS at runtime.
- **Factory / Builder**: `PersonFactory` centralizes creation and ID assignment.

---

## UML Class Diagram
![UML Diagram](Family.png)

## How to Run

### 1. Compile

Open terminal in project root:

### bash
javac src/*.java

### 2. Run CLI 
java -cp src Cli

### 3. Commands
ADD_PERSON "Aizada Toktobekova" FEMALE 1975
ADD_PERSON "Nurlan Shaidullaev" MALE 1983
MARRY P001 P002 2009
ADD_PERSON "Aman Shaidullaev" MALE 2010
ADD_PARENT_CHILD P001 P003
ADD_PARENT_CHILD P002 P003
SHOW P003
ANCESTORS P003 2
DESCENDANTS P001 2
SIBLINGS P003
SET_STRATEGY DFS
SET_STRATEGY BFS
EXIT

### Sample Output
> ADD_PERSON "Aizada Toktobekova" FEMALE 1975
P001
> ADD_PERSON "Nurlan Shaidullaev" MALE 1983
P002
> MARRY P001 P002 2009
OK
> ADD_PERSON "Aman Shaidullaev" MALE 2010
P003
> ADD_PARENT_CHILD P001 P003
OK
> ADD_PARENT_CHILD P002 P003
OK
> SHOW P003
P003 | Aman Shaidullaev | MALE | b.2010 | spouse=<none> | children=0 | parents=2
> ANCESTORS P003 2
- P003 Aman Shaidullaev (b.2010)
    - P001 Aizada Toktobekova (b.1975)
    - P002 Nurlan Shaidullaev (b.1983)
> EXIT
Bye.


