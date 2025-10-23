import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        FamilyTree tree = new FamilyTree();
        Cli cli = new Cli(tree, new Scanner(System.in));

        System.out.println("Добро пожаловать в Family Tree CLI!");
        System.out.println("Введите команду (например: ADD_PERSON, MARRY, SHOW, EXIT)");

        boolean running = true;
        while (running) {
            System.out.print("> ");
            String line = cli.getScanner().nextLine().trim();
            if (line.equalsIgnoreCase("EXIT")) {
                running = false;
                System.out.println("Выход из программы.");
            } else {
                try {
                    cli.handleCommand(line);
                } catch (IllegalArgumentException e) {
                    System.out.println("Ошибка: " + e.getMessage());
                }
            }
        }

        cli.getScanner().close();
    }
}
