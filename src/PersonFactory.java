import java.time.LocalDate;

public final class PersonFactory {
    private PersonFactory() {}

    public static Person createPerson(String fullName, Gender gender, int birthYear, Integer deathYear) {
        String id = IdGenerator.nextId();
        int currentYear = LocalDate.now().getYear();
        int age = (deathYear != null ? Math.min(deathYear, currentYear) : currentYear) - birthYear;
        // Decide Minor vs Adult by 18-year rule at creation time
        if (age >= 18) {
            return new Adult(id, fullName, gender, birthYear, deathYear);
        } else {
            return new Minor(id, fullName, gender, birthYear, deathYear);
        }
    }
}
