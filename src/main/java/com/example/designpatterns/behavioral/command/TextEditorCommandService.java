package com.example.designpatterns.behavioral.command;

import org.springframework.stereotype.Component;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Stack;

/**
 * Command Pattern Implementation
 * Text editor with undo/redo functionality and macro commands
 */

// Command interface
interface Command {
    void execute();
    void undo();
    String getDescription();
    LocalDateTime getExecutionTime();
}

// Receiver - Text Document
@JsonIgnoreProperties(ignoreUnknown = true)
class TextDocument {
    private StringBuilder content;
    private int cursorPosition;
    private String title;
    
    public TextDocument(String title) {
        this.title = title;
        this.content = new StringBuilder();
        this.cursorPosition = 0;
    }
    
    public void insertText(String text, int position) {
        if (position >= 0 && position <= content.length()) {
            content.insert(position, text);
            cursorPosition = position + text.length();
            System.out.println("Inserted '" + text + "' at position " + position);
        }
    }
    
    public String deleteText(int startPosition, int length) {
        if (startPosition >= 0 && startPosition < content.length()) {
            int endPosition = Math.min(startPosition + length, content.length());
            String deletedText = content.substring(startPosition, endPosition);
            content.delete(startPosition, endPosition);
            cursorPosition = startPosition;
            System.out.println("Deleted '" + deletedText + "' from position " + startPosition);
            return deletedText;
        }
        return "";
    }
    
    public void replaceText(int startPosition, int length, String newText) {
        deleteText(startPosition, length);
        insertText(newText, startPosition);
    }
    
    public void setCursorPosition(int position) {
        if (position >= 0 && position <= content.length()) {
            this.cursorPosition = position;
            System.out.println("Cursor moved to position " + position);
        }
    }
    
    public String getContent() {
        return content.toString();
    }
    
    public int getCursorPosition() {
        return cursorPosition;
    }
    
    public int getLength() {
        return content.length();
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    @Override
    public String toString() {
        return "Document{title='" + title + "', length=" + content.length() + ", cursor=" + cursorPosition + "}";
    }
}

// Concrete Commands
class InsertTextCommand implements Command {
    private final TextDocument document;
    private final String text;
    private final int position;
    private final LocalDateTime executionTime;
    
    public InsertTextCommand(TextDocument document, String text, int position) {
        this.document = document;
        this.text = text;
        this.position = position;
        this.executionTime = LocalDateTime.now();
    }
    
    @Override
    public void execute() {
        document.insertText(text, position);
    }
    
    @Override
    public void undo() {
        document.deleteText(position, text.length());
    }
    
    @Override
    public String getDescription() {
        return "Insert '" + text + "' at position " + position;
    }
    
    @Override
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
}

class DeleteTextCommand implements Command {
    private final TextDocument document;
    private final int startPosition;
    private final int length;
    private String deletedText;
    private final LocalDateTime executionTime;
    
    public DeleteTextCommand(TextDocument document, int startPosition, int length) {
        this.document = document;
        this.startPosition = startPosition;
        this.length = length;
        this.executionTime = LocalDateTime.now();
    }
    
    @Override
    public void execute() {
        deletedText = document.deleteText(startPosition, length);
    }
    
    @Override
    public void undo() {
        if (deletedText != null) {
            document.insertText(deletedText, startPosition);
        }
    }
    
    @Override
    public String getDescription() {
        return "Delete " + length + " characters from position " + startPosition;
    }
    
    @Override
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
}

class ReplaceTextCommand implements Command {
    private final TextDocument document;
    private final int startPosition;
    private final int length;
    private final String newText;
    private String originalText;
    private final LocalDateTime executionTime;
    
    public ReplaceTextCommand(TextDocument document, int startPosition, int length, String newText) {
        this.document = document;
        this.startPosition = startPosition;
        this.length = length;
        this.newText = newText;
        this.executionTime = LocalDateTime.now();
    }
    
    @Override
    public void execute() {
        String content = document.getContent();
        if (startPosition >= 0 && startPosition < content.length()) {
            int endPosition = Math.min(startPosition + length, content.length());
            originalText = content.substring(startPosition, endPosition);
            document.replaceText(startPosition, length, newText);
        }
    }
    
    @Override
    public void undo() {
        if (originalText != null) {
            document.replaceText(startPosition, newText.length(), originalText);
        }
    }
    
    @Override
    public String getDescription() {
        return "Replace " + length + " characters with '" + newText + "' at position " + startPosition;
    }
    
    @Override
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
}

class MoveCursorCommand implements Command {
    private final TextDocument document;
    private final int newPosition;
    private int oldPosition;
    private final LocalDateTime executionTime;
    
    public MoveCursorCommand(TextDocument document, int newPosition) {
        this.document = document;
        this.newPosition = newPosition;
        this.executionTime = LocalDateTime.now();
    }
    
    @Override
    public void execute() {
        oldPosition = document.getCursorPosition();
        document.setCursorPosition(newPosition);
    }
    
    @Override
    public void undo() {
        document.setCursorPosition(oldPosition);
    }
    
    @Override
    public String getDescription() {
        return "Move cursor to position " + newPosition;
    }
    
    @Override
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
}

// Macro Command - Composite Command
class MacroCommand implements Command {
    private final List<Command> commands;
    private final String macroName;
    private final LocalDateTime executionTime;
    
    public MacroCommand(String macroName) {
        this.macroName = macroName;
        this.commands = new ArrayList<>();
        this.executionTime = LocalDateTime.now();
    }
    
    public void addCommand(Command command) {
        commands.add(command);
    }
    
    @Override
    public void execute() {
        System.out.println("Executing macro: " + macroName);
        for (Command command : commands) {
            command.execute();
        }
    }
    
    @Override
    public void undo() {
        System.out.println("Undoing macro: " + macroName);
        // Undo commands in reverse order
        for (int i = commands.size() - 1; i >= 0; i--) {
            commands.get(i).undo();
        }
    }
    
    @Override
    public String getDescription() {
        return "Macro '" + macroName + "' with " + commands.size() + " commands";
    }
    
    @Override
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
    
    public List<Command> getCommands() {
        return new ArrayList<>(commands);
    }
}

// Invoker - Text Editor
class TextEditor {
    private TextDocument document;
    private final Stack<Command> undoStack;
    private final Stack<Command> redoStack;
    private final List<Command> history;
    
    public TextEditor(TextDocument document) {
        this.document = document;
        this.undoStack = new Stack<>();
        this.redoStack = new Stack<>();
        this.history = new ArrayList<>();
    }
    
    public void executeCommand(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear(); // Clear redo stack when new command is executed
        history.add(command);
        
        System.out.println("Command executed: " + command.getDescription());
        System.out.println("Current content: \"" + document.getContent() + "\"");
    }
    
    public boolean undo() {
        if (!undoStack.isEmpty()) {
            Command command = undoStack.pop();
            command.undo();
            redoStack.push(command);
            
            System.out.println("Undid: " + command.getDescription());
            System.out.println("Current content: \"" + document.getContent() + "\"");
            return true;
        } else {
            System.out.println("Nothing to undo");
            return false;
        }
    }
    
    public boolean redo() {
        if (!redoStack.isEmpty()) {
            Command command = redoStack.pop();
            command.execute();
            undoStack.push(command);
            
            System.out.println("Redid: " + command.getDescription());
            System.out.println("Current content: \"" + document.getContent() + "\"");
            return true;
        } else {
            System.out.println("Nothing to redo");
            return false;
        }
    }
    
    public void showHistory() {
        System.out.println("=== Command History ===");
        for (int i = 0; i < history.size(); i++) {
            Command cmd = history.get(i);
            System.out.println((i + 1) + ". " + cmd.getDescription() + " at " + cmd.getExecutionTime());
        }
    }
    
    public void showCurrentState() {
        System.out.println("=== Editor State ===");
        System.out.println("Document: " + document);
        System.out.println("Content: \"" + document.getContent() + "\"");
        System.out.println("Undo stack size: " + undoStack.size());
        System.out.println("Redo stack size: " + redoStack.size());
    }
    
    public TextDocument getDocument() {
        return document;
    }
    
    public void setDocument(TextDocument document) {
        this.document = document;
        undoStack.clear();
        redoStack.clear();
        history.clear();
    }
    
    public List<Command> getHistory() {
        return new ArrayList<>(history);
    }
}

// Service to manage text editing operations
@Component
public class TextEditorCommandService {
    
    public TextEditor createEditor(String documentTitle) {
        TextDocument document = new TextDocument(documentTitle);
        return new TextEditor(document);
    }
    
    public Command createInsertCommand(TextDocument document, String text, int position) {
        return new InsertTextCommand(document, text, position);
    }
    
    public Command createDeleteCommand(TextDocument document, int startPosition, int length) {
        return new DeleteTextCommand(document, startPosition, length);
    }
    
    public Command createReplaceCommand(TextDocument document, int startPosition, int length, String newText) {
        return new ReplaceTextCommand(document, startPosition, length, newText);
    }
    
    public Command createMoveCursorCommand(TextDocument document, int position) {
        return new MoveCursorCommand(document, position);
    }
    
    public MacroCommand createHeaderMacro(TextDocument document, String title) {
        MacroCommand macro = new MacroCommand("Add Header");
        
        // Add title
        macro.addCommand(new InsertTextCommand(document, "=".repeat(50), 0));
        macro.addCommand(new InsertTextCommand(document, "\n", 50));
        macro.addCommand(new InsertTextCommand(document, title.toUpperCase(), 51));
        macro.addCommand(new InsertTextCommand(document, "\n", 51 + title.length()));
        macro.addCommand(new InsertTextCommand(document, "=".repeat(50), 52 + title.length()));
        macro.addCommand(new InsertTextCommand(document, "\n\n", 102 + title.length()));
        
        return macro;
    }
    
    public MacroCommand createFormatParagraphMacro(TextDocument document, int startPos, String text) {
        MacroCommand macro = new MacroCommand("Format Paragraph");
        
        // Add paragraph with formatting
        macro.addCommand(new InsertTextCommand(document, "• ", startPos));
        macro.addCommand(new InsertTextCommand(document, text, startPos + 2));
        macro.addCommand(new InsertTextCommand(document, "\n", startPos + 2 + text.length()));
        
        return macro;
    }
    
    public void demonstrateCommandPattern() {
        System.out.println("\n📝 === TEXT EDITOR COMMAND PATTERN DEMO ===");
        
        // Create editor and document
        TextEditor editor = createEditor("Demo Document");
        TextDocument document = editor.getDocument();
        
        System.out.println("\n--- Basic Text Operations ---");
        
        // Execute basic commands
        editor.executeCommand(createInsertCommand(document, "Hello", 0));
        editor.executeCommand(createInsertCommand(document, " World", 5));
        editor.executeCommand(createInsertCommand(document, "!", 11));
        
        // Show current state
        editor.showCurrentState();
        
        System.out.println("\n--- Testing Undo/Redo ---");
        
        // Test undo
        editor.undo();
        editor.undo();
        
        // Test redo
        editor.redo();
        
        System.out.println("\n--- Macro Commands ---");
        
        // Create and execute macro
        MacroCommand headerMacro = createHeaderMacro(document, "Chapter 1");
        editor.executeCommand(headerMacro);
        
        // Add some content
        editor.executeCommand(createInsertCommand(document, "This is the beginning of our story.", 
                             document.getLength()));
        
        // Create paragraph formatting macro
        MacroCommand paragraphMacro = createFormatParagraphMacro(document, 
                                     document.getLength(), "This is a formatted paragraph.");
        editor.executeCommand(paragraphMacro);
        
        System.out.println("\n--- Final State ---");
        editor.showCurrentState();
        
        System.out.println("\n--- Command History ---");
        editor.showHistory();
        
        System.out.println("\n--- Testing Macro Undo ---");
        editor.undo(); // Undo paragraph macro
        editor.showCurrentState();
        
        System.out.println("\n📝 === DEMO COMPLETED ===");
    }
}