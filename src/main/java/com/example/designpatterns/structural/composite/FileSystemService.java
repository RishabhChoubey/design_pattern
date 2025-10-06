package com.example.designpatterns.structural.composite;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;
import java.util.ArrayList;

/**
 * Composite Pattern Implementation
 * File system structure with files and directories
 */

// Component interface
interface FileSystemComponent {
    String getName();
    long getSize();
    void display(String indent);
    boolean add(FileSystemComponent component);
    boolean remove(FileSystemComponent component);
    List<FileSystemComponent> getChildren();
    String getPath();
    FileSystemComponent findByName(String name);
}

// Leaf - represents a file
@JsonIgnoreProperties(ignoreUnknown = true)
class File implements FileSystemComponent {
    private final String name;
    private final long size;
    private final String content;
    private final String parent;
    
    public File(String name, long size, String content, String parent) {
        this.name = name;
        this.size = size;
        this.content = content;
        this.parent = parent;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public long getSize() {
        return size;
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "📄 " + name + " (" + size + " bytes)");
    }
    
    @Override
    public boolean add(FileSystemComponent component) {
        System.out.println("Cannot add components to a file");
        return false;
    }
    
    @Override
    public boolean remove(FileSystemComponent component) {
        System.out.println("Cannot remove components from a file");
        return false;
    }
    
    @Override
    public List<FileSystemComponent> getChildren() {
        return new ArrayList<>(); // Files have no children
    }
    
    @Override
    public String getPath() {
        return parent + "/" + name;
    }
    
    @Override
    public FileSystemComponent findByName(String name) {
        return this.name.equals(name) ? this : null;
    }
    
    public String getContent() {
        return content;
    }
    
    @Override
    public String toString() {
        return "File{name='" + name + "', size=" + size + ", path='" + getPath() + "'}";
    }
}

// Composite - represents a directory
@JsonIgnoreProperties(ignoreUnknown = true)
class Directory implements FileSystemComponent {
    private final String name;
    private final List<FileSystemComponent> children;
    private final String parent;
    
    public Directory(String name, String parent) {
        this.name = name;
        this.children = new ArrayList<>();
        this.parent = parent;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public long getSize() {
        return children.stream()
                .mapToLong(FileSystemComponent::getSize)
                .sum();
    }
    
    @Override
    public void display(String indent) {
        System.out.println(indent + "📁 " + name + "/ (" + getSize() + " bytes total)");
        for (FileSystemComponent child : children) {
            child.display(indent + "  ");
        }
    }
    
    @Override
    public boolean add(FileSystemComponent component) {
        if (component != null && !children.contains(component)) {
            children.add(component);
            System.out.println("Added " + component.getName() + " to directory " + name);
            return true;
        }
        return false;
    }
    
    @Override
    public boolean remove(FileSystemComponent component) {
        boolean removed = children.remove(component);
        if (removed) {
            System.out.println("Removed " + component.getName() + " from directory " + name);
        }
        return removed;
    }
    
    @Override
    public List<FileSystemComponent> getChildren() {
        return new ArrayList<>(children);
    }
    
    @Override
    public String getPath() {
        return parent.isEmpty() ? "/" + name : parent + "/" + name;
    }
    
    @Override
    public FileSystemComponent findByName(String searchName) {
        if (this.name.equals(searchName)) {
            return this;
        }
        
        for (FileSystemComponent child : children) {
            FileSystemComponent found = child.findByName(searchName);
            if (found != null) {
                return found;
            }
        }
        return null;
    }
    
    public int getFileCount() {
        int count = 0;
        for (FileSystemComponent child : children) {
            if (child instanceof File) {
                count++;
            } else if (child instanceof Directory) {
                count += ((Directory) child).getFileCount();
            }
        }
        return count;
    }
    
    public int getDirectoryCount() {
        int count = 0;
        for (FileSystemComponent child : children) {
            if (child instanceof Directory) {
                count++;
                count += ((Directory) child).getDirectoryCount();
            }
        }
        return count;
    }
    
    @Override
    public String toString() {
        return "Directory{name='" + name + "', children=" + children.size() + ", path='" + getPath() + "'}";
    }
}

// Service to manage file system operations
@Component
public class FileSystemService {
    
    public FileSystemComponent createFileSystem() {
        // Create root directory
        Directory root = new Directory("root", "");
        
        // Create subdirectories
        Directory documents = new Directory("Documents", root.getPath());
        Directory pictures = new Directory("Pictures", root.getPath());
        Directory projects = new Directory("Projects", root.getPath());
        
        // Create files in Documents
        File resume = new File("resume.pdf", 250000, "Resume content", documents.getPath());
        File letter = new File("cover_letter.docx", 45000, "Cover letter content", documents.getPath());
        
        // Create files in Pictures
        File photo1 = new File("vacation.jpg", 2500000, "Photo data", pictures.getPath());
        File photo2 = new File("family.png", 1800000, "Photo data", pictures.getPath());
        
        // Create project structure
        Directory springProject = new Directory("spring-boot-app", projects.getPath());
        Directory src = new Directory("src", springProject.getPath());
        Directory main = new Directory("main", src.getPath());
        Directory java = new Directory("java", main.getPath());
        
        File application = new File("Application.java", 1500, "Spring Boot main class", java.getPath());
        File controller = new File("Controller.java", 2300, "REST controller", java.getPath());
        File service = new File("Service.java", 1800, "Business logic", java.getPath());
        File pom = new File("pom.xml", 3500, "Maven configuration", springProject.getPath());
        
        // Build the tree structure
        documents.add(resume);
        documents.add(letter);
        
        pictures.add(photo1);
        pictures.add(photo2);
        
        java.add(application);
        java.add(controller);
        java.add(service);
        
        main.add(java);
        src.add(main);
        
        springProject.add(src);
        springProject.add(pom);
        
        projects.add(springProject);
        
        root.add(documents);
        root.add(pictures);
        root.add(projects);
        
        return root;
    }
    
    public void displayFileSystem(FileSystemComponent root) {
        System.out.println("=== File System Structure ===");
        root.display("");
        System.out.println("=== End of Structure ===");
    }
    
    public void showStatistics(FileSystemComponent root) {
        System.out.println("=== File System Statistics ===");
        System.out.println("Total Size: " + root.getSize() + " bytes");
        
        if (root instanceof Directory) {
            Directory dir = (Directory) root;
            System.out.println("Total Files: " + dir.getFileCount());
            System.out.println("Total Directories: " + (dir.getDirectoryCount() + 1)); // +1 for root
        }
    }
    
    public FileSystemComponent findComponent(FileSystemComponent root, String name) {
        System.out.println("Searching for: " + name);
        FileSystemComponent found = root.findByName(name);
        if (found != null) {
            System.out.println("Found: " + found + " at path: " + found.getPath());
        } else {
            System.out.println("Not found: " + name);
        }
        return found;
    }
    
    public boolean addComponent(FileSystemComponent parent, FileSystemComponent child) {
        System.out.println("Adding " + child.getName() + " to " + parent.getName());
        return parent.add(child);
    }
    
    public boolean removeComponent(FileSystemComponent parent, FileSystemComponent child) {
        System.out.println("Removing " + child.getName() + " from " + parent.getName());
        return parent.remove(child);
    }
    
    public File createFile(String name, long size, String content, String parentPath) {
        return new File(name, size, content, parentPath);
    }
    
    public Directory createDirectory(String name, String parentPath) {
        return new Directory(name, parentPath);
    }
    
    public List<FileSystemComponent> listDirectory(FileSystemComponent component) {
        if (component instanceof Directory) {
            List<FileSystemComponent> children = component.getChildren();
            System.out.println("Contents of " + component.getName() + ":");
            for (FileSystemComponent child : children) {
                System.out.println("  - " + child.getName() + 
                    (child instanceof Directory ? "/" : " (" + child.getSize() + " bytes)"));
            }
            return children;
        } else {
            System.out.println(component.getName() + " is not a directory");
            return new ArrayList<>();
        }
    }
}