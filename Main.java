package Folder_Managing;
import java.util.*;
import java.io.*;
 
abstract class Node implements Serializable{
    private String Name;
    public Node(String name){
        this.Name = name;
    }
    public abstract boolean isDirectory();
    public String getName(){return this.Name;}
}


class Folder extends Node{
    private ArrayList<Node> children;
    public Folder(String name){
        super(name);
        this.children = new ArrayList<>();
    }
    public void addChild(Node child){
        for(Node c : children){
            if(c.getName().equalsIgnoreCase(child.getName())){
                System.out.println("Error: A file/folder with the name \""+child.getName()+"\" already exits");
                return;
            }
        }
        this.children.add(child);
    }
    public boolean isDirectory(){
        return true;
    }
    public ArrayList<Node> getChildren(){
        return children;
    }
    public void removeChild(String remove){
        children.removeIf(c -> c.getName().equalsIgnoreCase(remove));
    }
}


class File extends Node{
    public File(String name){
        super(name);
    }
    public boolean isDirectory(){
        return false;
    }
}


public class Main {

    static Scanner sc = new Scanner(System.in);
    static ArrayList<Folder> roots = new ArrayList<>();

    public static void main(String[] args) {
        loadData();
        while (true) {
            System.out.println("\n--- File System Menu ---");
            System.out.println("1. Create Root Folder");
            System.out.println("2. Available Root Folders");
            System.out.println("3. Select Root Folder and Manage");
            System.out.println("4. Delete Root Folder");
            System.out.println("5. Clear All Root Folders");
            System.out.println("6. Exit");
            System.out.print("Enter choice: ");
            int choice = sc.nextInt();
            sc.nextLine();
            System.out.println();
            switch (choice) {
                case 1:
                    createRoot();
                    saveData();
                    break;
                case 2:
                    rootsAvailable();
                    break;
                case 3:
                    manageRoot();
                    saveData();
                    break;
                case 4:
                    deleteRoot();
                    saveData();
                    break;
                case 5:
                    deleteAll();
                    saveData();
                    break;
                case 6:
                    System.out.println("Exiting...");
                    saveData();
                    return;
                default:
                    System.out.println("Invalid Input\n");
                    break;
            }
        }
    }

    public static void createRoot() {
        System.out.print("Enter the Name of the Root Folder: ");
        String root = sc.nextLine();
        if(roots.contains(new Folder(root))){
            System.out.println("Error: Root Folder with Same alreay exist");
            return;
        }
        roots.add(new Folder(root));
        System.out.println("\nRoot Created Successfully\n");
    }

    public static void rootsAvailable() {
        if (roots.isEmpty()) {
            System.out.println("No Roots are Available. Kindly create a Root Folder\n");
            return;
        }
        int i = 1;
        System.out.println("||___Available Root Folders___||");
        for (Folder f : roots) {
            System.out.println((i++) + ". " + f.getName());
        }
        System.out.println();
    }

    public static void deleteAll() {
        rootsAvailable();
        System.out.print("Are you sure about clearing all Root Folders? (yes/no): ");
        String choice = sc.nextLine();
        if (choice.trim().equalsIgnoreCase("yes")) {
            roots.clear();
            System.out.println("All Root Folders cleared successfully\n");
        } else {
            System.out.println("Operation cancelled\n");
        }
    }

    public static void deleteRoot() {
        rootsAvailable();
        System.out.print("Enter the Root Folder Number to Delete: ");
        int num = sc.nextInt() - 1;
        sc.nextLine();
        if (num < 0 || num >= roots.size()) {
            System.out.println("Invalid Input\n");
            return;
        }
        System.out.print("Are you sure you want to delete the Root? (yes/no): ");
        String choice = sc.nextLine();
        if (choice.trim().equalsIgnoreCase("yes")) {
            System.out.println("Root " + roots.get(num).getName() + " deleted successfully\n");
            roots.remove(num);
        } else {
            System.out.println("Deletion cancelled\n");
        }
    }

    public static void manageRoot() {
        if (roots.isEmpty()) {
            System.out.println("No Roots are Available. Kindly create a Root Folder\n");
            return;
        }
        rootsAvailable();
        System.out.print("Select the Root Folder Number: ");
        int rootNum = sc.nextInt() - 1;
        sc.nextLine();
        if (rootNum >= 0 && rootNum < roots.size()) {
            Folder tempRoot = roots.get(rootNum);
            while (true) {
                System.out.println("||____Managing " + tempRoot.getName() + "____||");
                System.out.println("1. Add Folder");
                System.out.println("2. Add File");
                System.out.println("3. Remove File/Folder");
                System.out.println("4. Print Structure");
                System.out.println("5. Search");
                System.out.println("6. Back to Main Menu");
                System.out.print("Enter choice: ");
                int choice = sc.nextInt();
                sc.nextLine();
                System.out.println();
                switch (choice) {
                    case 1:
                        addFolder(tempRoot);
                        break;
                    case 2:
                        addFile(tempRoot);
                        break;
                    case 3:
                        removeFolderOrFile(tempRoot);
                        break;
                    case 4:
                        printStructure(tempRoot);
                        break;
                    case 5:
                        searchItem(tempRoot);
                        break;
                    case 6:
                        System.out.println();
                        return;
                    default:
                        System.out.println("Invalid choice\n");
                }
            }
        } else {
            System.out.println("Invalid Root Number\n");
        }
    }

    public static void addFolder(Folder root) {
        System.out.print("Enter Parent Folder Name: ");
        String parent = sc.nextLine();
        Folder p = findFolder(root, parent);
        if (p != null) {
            System.out.print("Enter the new Folder Name: ");
            String folder = sc.nextLine();
            p.addChild(new Folder(folder));
            System.out.println("Folder Added Successfully\n");
        } else {
            System.out.println("Parent Folder not found\n");
        }
    }

    public static void addFile(Folder root) {
        System.out.print("Enter Parent Folder Name: ");
        String parent = sc.nextLine();
        Folder p = findFolder(root, parent);
        if (p != null) {
            System.out.print("Enter the new File Name: ");
            String file = sc.nextLine();
            p.addChild(new File(file));
            System.out.println("File Added Successfully\n");
        } else {
            System.out.println("Parent Folder not found\n");
        }
    }

    public static void removeFolderOrFile(Folder root) {
        System.out.print("Enter the Folder where Item Exists: ");
        String folder = sc.nextLine();
        Folder p = findFolder(root, folder);
        if (p != null) {
            System.out.print("Enter name of Folder/File to delete: ");
            String remove = sc.nextLine();
            p.removeChild(remove);
            System.out.println("Item Removed Successfully\n");
        } else {
            System.out.println("Parent Folder not found\n");
        }
    }

    public static void printStructure(Folder root) {
        System.out.println("||____File System Structure____||");
        printTree(root, "");
        System.out.println();
    }

    public static Folder findFolder(Node root, String target) {
        if (root.isDirectory() && root.getName().equalsIgnoreCase(target)) {
            return (Folder) root;
        }
        if (root.isDirectory()) {
            for (Node child : ((Folder) root).getChildren()) {
                Folder result = findFolder(child, target);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public static void printTree(Node node, String indent) {
        System.out.println(indent + (node.isDirectory() ? "📂 " : "📄 ") + node.getName());
        if (node.isDirectory()) {
            for (Node child : ((Folder) node).getChildren()) {
                printTree(child, indent + "   ");
            }
        }
    }

    public static void searchItem(Folder root) {
        System.out.print("Enter the Item Name to search: ");
        String item = sc.nextLine();
        String path = search(root, item, root.getName());
        if (path != null) {
            System.out.println("Found: " + path + "\n");
        } else {
            System.out.println(item + " Not Found\n");
        }
    }

    public static String search(Node node, String target, String path) {
        if (node.getName().equalsIgnoreCase(target)) {
            return path;
        }
        if (node.isDirectory()) {
            for (Node child : ((Folder) node).getChildren()) {
                String result = search(child, target, path + "/" + child.getName());
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    public static void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("FileSystem.dat"))) {
            out.writeObject(roots);
        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public static void loadData() {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("FileSystem.dat"))) {
            roots = (ArrayList<Folder>) in.readObject();
            System.out.println("Data loaded Successfully\n");
        } catch (FileNotFoundException e) {
            System.out.println("No previous data found. Starting fresh.\n");
        } catch (Exception e) {
            System.out.println("Error loading data: " + e.getMessage() + "\n");
        }
    }
}
