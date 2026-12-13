package fileControl;

import java.nio.file.Path;
import java.util.Scanner;

public class DeleteFile {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.print("File name to delete: ");
        String fileName = scanner.nextLine();
        System.out.print("Directory path: ");
        Path path = Path.of(scanner.nextLine()).resolve(fileName);
        System.out.println("First deletion: " + delete(path));
        System.out.println("Second deletion: " + delete(path));
    }

    public static boolean delete(Path path) {
        return path.toFile().delete();
    }
}
