import javax.swing.*;
import java.awt.event.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.*;

public class Notepad extends JFrame implements ActionListener{
    JTextArea textArea;
    JScrollPane scrollPane;
    JFileChooser fileChooser;
    File currentFile = null;
    boolean isWordWrapOn = false;
    
    JMenuItem newFile, openFile, saveFile, saveAsFile, exit;
    JMenuItem cut, copy, paste, selectAll;
    JMenuItem wordWrap, fontItem;

    String temp;

    Notepad(){
        setTitle("Simple Notepad");
        setSize(800,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        textArea=new JTextArea();
        scrollPane = new JScrollPane(textArea);
        add(scrollPane);

        fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("Text Documents (*.txt)", "txt"));

        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        newFile = new JMenuItem("New");
        openFile = new JMenuItem("Open");
        saveFile = new JMenuItem("Save");
        saveAsFile = new JMenuItem("Save As");
        exit = new JMenuItem("Exit");

        fileMenu.add(newFile);
        fileMenu.add(openFile);
        fileMenu.add(saveFile);
        fileMenu.add(saveAsFile);
        fileMenu.addSeparator();
        fileMenu.add(exit);

        JMenu editMenu = new JMenu("Edit");
        cut = new JMenuItem("Cut");
        copy = new JMenuItem("Copy");
        paste = new JMenuItem("Paste");
        selectAll = new JMenuItem("Select All");

        editMenu.add(cut);
        editMenu.add(copy);
        editMenu.add(paste);
        editMenu.add(selectAll);
        
        JMenu formatMenu = new JMenu("Format");
        wordWrap = new JMenuItem("Toggle Word Wrap");

        formatMenu.add(wordWrap);

        menuBar.add(fileMenu);
        menuBar.add(editMenu);
        menuBar.add(formatMenu);

        setJMenuBar(menuBar);

        newFile.addActionListener(this);
        openFile.addActionListener(this);
        saveFile.addActionListener(this);
        saveAsFile.addActionListener(this);
        exit.addActionListener(this);

        cut.addActionListener(this);
        copy.addActionListener(this);
        paste.addActionListener(this);
        selectAll.addActionListener(this);

        wordWrap.addActionListener(this);
    }

    private void saveFile(){
        try {
            if (currentFile == null) {
                saveAs();
            } else {
                FileWriter fw = new FileWriter(currentFile);
                fw.write(textArea.getText());
                fw.close();
                temp=textArea.getText();
                setTitle("Notepad - " + currentFile.getName());
            }
        } catch (IOException e) {
            showError("Error saving file!");
        }
    }

    private void saveAs(){
        int option = fileChooser.showSaveDialog(this);
        if (option == JFileChooser.APPROVE_OPTION) {
            currentFile = fileChooser.getSelectedFile();
            String fileName = currentFile.getName();
            if (!fileName.contains(".")) {
                currentFile = new File(currentFile.getAbsolutePath() + ".txt");
            }
            saveFile();
        }
    }

    private void openFile(){
        int option = fileChooser.showOpenDialog(this);//0 for open,1 for cancel,-1 for error
        if (option == JFileChooser.APPROVE_OPTION) {
            if (!textArea.getText().strip().equals(temp)){
                int choice=JOptionPane.showConfirmDialog(this,"Do you want to save changes before continuing?","Unsaved Changes",JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice==JOptionPane.YES_OPTION){
                    saveFile();
                }
                else if (choice==JOptionPane.CANCEL_OPTION||choice==JOptionPane.CLOSED_OPTION){
                    return;
                }
            }
            currentFile = fileChooser.getSelectedFile();//current file is full path
            try {
                FileReader file = new FileReader(currentFile);//read character by character
                BufferedReader br = new BufferedReader(file);//used to read in chunk i.e. efficient read
                textArea.setText("");
                String line;
                line = br.readLine();
                while ( line != null) {
                    textArea.append(line + "\n");
                    line = br.readLine();
                }
                br.close();
                temp = textArea.getText();
                setTitle("Notepad - " + currentFile.getName());
            } catch (IOException e) {
                showError("Error opening file!");
            }
        }
    }

    private void toggleWordWrap(){
        if (isWordWrapOn){
            isWordWrapOn=false;
        }
        else{
            isWordWrapOn=true;
        }
        textArea.setLineWrap(isWordWrapOn); // wrap lines in next line
        textArea.setWrapStyleWord(isWordWrapOn);// if true then wrapping happens at spaces else can be in middle of word
    }

    private void showError(String message){
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == newFile) {
            if (!textArea.getText().strip().equals(temp)){
                int choice=JOptionPane.showConfirmDialog(this,"Do you want to save changes before continuing?","Unsaved Changes",JOptionPane.YES_NO_CANCEL_OPTION);
                if (choice==JOptionPane.YES_OPTION){
                    saveFile();
                }
                else if (choice==JOptionPane.CANCEL_OPTION||choice==JOptionPane.CLOSED_OPTION){
                    return;
                }
            }
            temp = "";
            textArea.setText("");
            currentFile = null;
            setTitle("Notepad - New");
        }else if (src == openFile) {
            openFile();
        } else if (src == saveFile) {
            saveFile();
        } else if (src == saveAsFile) {
            saveAs();
        } else if (src == exit) {
            System.exit(0);
        } else if (src == cut) {
            textArea.cut();
        } else if (src == copy) {
            textArea.copy();
        } else if (src == paste) {
            textArea.paste();
        } else if (src == selectAll) {
            textArea.selectAll();
        } else if (src == wordWrap) {
            toggleWordWrap();
        }
    }
    public static void main(String[] args){
        Notepad n=new Notepad();
        n.setVisible(true);
    }
}