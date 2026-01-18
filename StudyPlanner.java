import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class StudyPlanner extends JFrame {
    private JTextField subjectField, topicField;
    private DefaultListModel<String> topicListModel;
    private JList<String> topicList;
    private ArrayList<String> topics;
    private File file = new File("studyplan.txt");

    public StudyPlanner() {
        setTitle("📚 Study Planner");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(20, 20));

        // === Background Panel ===
        JPanel bgPanel = new JPanel(new BorderLayout(20, 20));
        bgPanel.setBackground(new Color(240, 245, 255));
        add(bgPanel);

        // === Header ===
        JLabel title = new JLabel("📖 Study Planner", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 36));
        title.setForeground(new Color(44, 62, 80));
        bgPanel.add(title, BorderLayout.NORTH);

        // === Center Panel (Form + List) ===
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setOpaque(false);
        bgPanel.add(centerPanel, BorderLayout.CENTER);

        // === Input Panel ===
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel subjectLabel = new JLabel("Subject:");
        subjectLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(subjectLabel, gbc);

        subjectField = new JTextField();
        subjectField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1;
        inputPanel.add(subjectField, gbc);

        JLabel topicLabel = new JLabel("Topic:");
        topicLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        inputPanel.add(topicLabel, gbc);

        topicField = new JTextField();
        topicField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 1;
        inputPanel.add(topicField, gbc);

        JButton addButton = createStyledButton("➕ Add Topic", new Color(52, 152, 219));
        gbc.gridx = 1; gbc.gridy = 2; gbc.weightx = 0;
        inputPanel.add(addButton, gbc);

        centerPanel.add(inputPanel, BorderLayout.NORTH);

        // === List Panel ===
        topicListModel = new DefaultListModel<>();
        topicList = new JList<>(topicListModel);
        topicList.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        topicList.setBackground(Color.WHITE);
        topicList.setSelectionBackground(new Color(52, 152, 219));
        topicList.setSelectionForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(topicList);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Your Study Plan"));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        // === Button Panel ===
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setOpaque(false);

        JButton editButton = createStyledButton("✏️ Edit", new Color(243, 156, 18));
        JButton deleteButton = createStyledButton("🗑 Delete", new Color(231, 76, 60));
        JButton markButton = createStyledButton("✅ Mark Completed", new Color(39, 174, 96));
        JButton clearButton = createStyledButton("🧹 Clear All", new Color(155, 89, 182));

        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(markButton);
        buttonPanel.add(clearButton);
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        // === Data Handling ===
        topics = new ArrayList<>();
        loadTopics();

        // === Button Actions ===
        addButton.addActionListener(e -> addTopic());
        editButton.addActionListener(e -> editTopic());
        deleteButton.addActionListener(e -> deleteTopic());
        markButton.addActionListener(e -> markCompleted());
        clearButton.addActionListener(e -> clearAll());
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setBackground(bgColor);
        b.setForeground(Color.WHITE);
        b.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // === CRUD Operations ===
    private void addTopic() {
        String subject = subjectField.getText().trim();
        String topic = topicField.getText().trim();

        if (subject.isEmpty() || topic.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both subject and topic.", "Missing Info", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String entry = subject + " - " + topic;
        topicListModel.addElement(entry);
        topics.add(entry);

        subjectField.setText("");
        topicField.setText("");

        saveTopics();
    }

    private void editTopic() {
        int selectedIndex = topicList.getSelectedIndex();
        if (selectedIndex == -1) {
            JOptionPane.showMessageDialog(this, "Please select a topic to edit.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String oldEntry = topics.get(selectedIndex);
        String[] parts = oldEntry.split(" - ", 2);
        String oldSubject = parts.length > 0 ? parts[0] : "";
        String oldTopic = parts.length > 1 ? parts[1].replace("(Completed ✅)", "").trim() : "";

        JTextField subjectInput = new JTextField(oldSubject);
        JTextField topicInput = new JTextField(oldTopic);
        Object[] message = {
            "Subject:", subjectInput,
            "Topic:", topicInput
        };

        int option = JOptionPane.showConfirmDialog(this, message, "Edit Topic", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newSubject = subjectInput.getText().trim();
            String newTopic = topicInput.getText().trim();
            if (!newSubject.isEmpty() && !newTopic.isEmpty()) {
                String newEntry = newSubject + " - " + newTopic;
                topics.set(selectedIndex, newEntry);
                topicListModel.set(selectedIndex, newEntry);
                saveTopics();
            }
        }
    }

    private void deleteTopic() {
        int selectedIndex = topicList.getSelectedIndex();
        if (selectedIndex != -1) {
            topics.remove(selectedIndex);
            topicListModel.remove(selectedIndex);
            saveTopics();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a topic to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void markCompleted() {
        int selectedIndex = topicList.getSelectedIndex();
        if (selectedIndex != -1) {
            String current = topicListModel.get(selectedIndex);
            if (!current.endsWith("(Completed ✅)")) {
                current += " (Completed ✅)";
                topicListModel.set(selectedIndex, current);
                topics.set(selectedIndex, current);
                saveTopics();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a topic to mark as completed.", "No Selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear all topics?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            topics.clear();
            topicListModel.clear();
            saveTopics();
        }
    }

    // === File Operations ===
    private void saveTopics() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String t : topics) {
                bw.write(t);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadTopics() {
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    topics.add(line);
                    topicListModel.addElement(line);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // === Main ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudyPlanner sp = new StudyPlanner();
            sp.setVisible(true);
        });
    }
}
