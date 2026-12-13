package fileControl;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

public class CreateFile {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        System.out.print("File name to create: ");
        String fileName = scanner.nextLine();
        System.out.print("Directory path: ");
        Path path = Path.of(scanner.nextLine()).resolve(fileName);
        System.out.println(create(path) ? "Created at: " + path.toAbsolutePath()
                : "File already exists: " + path.toAbsolutePath());
    }

    public static boolean create(Path path) throws IOException {
        File file = path.toFile();
        return file.createNewFile();
    }
}
