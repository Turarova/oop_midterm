import java.util.*;

public abstract class Person {
    private final String id;
    private String fullName;
    private final Gender gender;
    private int birthYear;
    private Integer deathYear; // nullable
    private final List<Person> children = new ArrayList<>();
    private final Set<Person> parents = new HashSet<>(2);
    // spouse info
    private String spouseId = null;
    private Integer marriageYear = null;
    private Integer divorceYear = null;

    protected Person(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        this.id = Objects.requireNonNull(id, "id");
        setFullName(fullName);
        this.gender = Objects.requireNonNull(gender, "gender");
        setBirthYear(birthYear);
        if (deathYear != null) {
            setDeathYear(deathYear);
        } else {
            this.deathYear = null;
        }
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public Gender getGender() { return gender; }
    public int getBirthYear() { return birthYear; }
    public Integer getDeathYear() { return deathYear; }
    public List<Person> getChildren() { return Collections.unmodifiableList(children); }
    public Set<Person> getParents() { return Collections.unmodifiableSet(parents); }
    public String getSpouseId() { return spouseId; }
    public Integer getMarriageYear() { return marriageYear; }
    public Integer getDivorceYear() { return divorceYear; }

    // validation setters
    public void setFullName(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name cannot be blank");
        }
        this.fullName = fullName.trim();
    }

    public void setBirthYear(int birthYear) {
        int curr = java.time.LocalDate.now().getYear() + 1; // tolerate +1
        if (birthYear < 1800 || birthYear > curr) {
            throw new IllegalArgumentException("Birth year seems implausible: " + birthYear);
        }
        this.birthYear = birthYear;
    }

    public void setDeathYear(Integer deathYear) {
        if (deathYear != null) {
            if (deathYear < birthYear) {
                throw new IllegalArgumentException("Death year cannot be before birth year");
            }
            int curr = java.time.LocalDate.now().getYear() + 1;
            if (deathYear > curr) {
                throw new IllegalArgumentException("Death year seems implausible: " + deathYear);
            }
        }
        this.deathYear = deathYear;
    }

    // composite-like child/parent operations (package-private to be used by FamilyTree)
    void addChildInternal(Person child) {
        if (!children.contains(child)) children.add(child);
    }

    void removeChildInternal(Person child) {
        children.remove(child);
    }

    void addParentInternal(Person parent) {
        parents.add(parent);
    }

    void removeParentInternal(Person parent) {
        parents.remove(parent);
    }

    public boolean isAlive() {
        return deathYear == null;
    }

    public int ageIn(int year) {
        if (year < birthYear) {
            throw new IllegalArgumentException("Year is before birth year");
        }
        int end = (deathYear == null || deathYear > year) ? year : deathYear;
        return end - birthYear;
    }

    // spouse operations (package-private)
    void setSpouseInternal(String spouseId, Integer marriageYear) {
        this.spouseId = spouseId;
        this.marriageYear = marriageYear;
        this.divorceYear = null;
    }

    void endMarriageInternal(Integer divorceYear) {
        this.divorceYear = divorceYear;
        this.spouseId = null;
        this.marriageYear = null;
    }

    public String shortSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append(" | ").append(fullName).append(" | ").append(gender)
                .append(" | b.").append(birthYear);
        if (deathYear != null) sb.append(" | d.").append(deathYear);
        sb.append(" | spouse=").append(spouseId == null ? "<none>" : spouseId)
                .append(" | children=").append(children.size())
                .append(" | parents=").append(parents.size());
        return sb.toString();
    }

    @Override
    public String toString() {
        return String.format("%s %s (b.%d%s)", id, fullName, birthYear,
                deathYear == null ? "" : ", d." + deathYear);
    }
}
