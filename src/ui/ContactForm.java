package ui;

import dao.ContactDAO;
import model.Contact;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ContactForm extends JFrame {
    private JTextField txtName, txtPhone, txtSearch;
    private JComboBox<String> cbCategory;
    private JTable table;
    private DefaultTableModel model;
    private ContactDAO dao = new ContactDAO();

    public ContactForm() {
        setTitle("Aplikasi Pengelolaan Kontak");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadContacts();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));

        formPanel.add(new JLabel("Nama:"));
        txtName = new JTextField();
        formPanel.add(txtName);

        formPanel.add(new JLabel("Telepon:"));
        txtPhone = new JTextField();
        formPanel.add(txtPhone);

        formPanel.add(new JLabel("Kategori:"));
        cbCategory = new JComboBox<>(new String[]{"Keluarga", "Teman", "Kerja"});
        formPanel.add(cbCategory);
        
        JPanel filterPanel = new JPanel();
        JComboBox<String> cbFilter = new JComboBox<>(new String[]{"Semua", "Keluarga", "Teman", "Kerja"});
        filterPanel.add(new JLabel("Filter kategori:"));
        filterPanel.add(cbFilter);
        panel.add(filterPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel();
        JButton btnAdd = new JButton("Tambah");
        JButton btnEdit = new JButton("Edit");
        JButton btnDelete = new JButton("Hapus");
        JButton btnSearch = new JButton("Cari");
        JButton btnExport = new JButton("Export CSV");
        JButton btnImport = new JButton("Import CSV");
        txtSearch = new JTextField(10);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnDelete);
        buttonPanel.add(new JLabel("Cari:"));
        buttonPanel.add(txtSearch);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnExport);
        buttonPanel.add(btnImport);

        model = new DefaultTableModel(new String[]{"ID", "Nama", "Telepon", "Kategori"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        add(panel);

        btnAdd.addActionListener(e -> addContact());
        btnEdit.addActionListener(e -> editContact());
        btnDelete.addActionListener(e -> deleteContact());
        btnSearch.addActionListener(e -> searchContact());
        
        btnExport.addActionListener(e -> {
    try {
        CSVHelper.exportToCSV(dao.getAllContacts(), "contacts.csv");
        JOptionPane.showMessageDialog(this, "Data kontak diekspor ke contacts.csv");
    } catch (Exception ex) {
        ex.printStackTrace();
    }
});

        btnImport.addActionListener(e -> {
    try {
        List<Contact> list = util.CSVHelper.importFromCSV("contacts.csv");
        for (Contact c : list) {
            dao.addContact(c);
        }
        loadContacts();
        JOptionPane.showMessageDialog(this, "Data kontak berhasil diimpor!");
    } catch (Exception ex) {
        ex.printStackTrace();
    }
});
        
        cbFilter.addItemListener(e -> {
    if (e.getStateChange() == ItemEvent.SELECTED) {
        String selected = cbFilter.getSelectedItem().toString();
        model.setRowCount(0);
        List<Contact> list = dao.getAllContacts();
        for (Contact c : list) {
            if (selected.equals("Semua") || c.getCategory().equals(selected)) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getCategory()});
            }
        }
    }
});

    }

    private void loadContacts() {
        model.setRowCount(0);
        for (Contact c : dao.getAllContacts()) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getCategory()});
        }
    }

    private void addContact() {
        String name = txtName.getText();
        String phone = txtPhone.getText();
        String category = cbCategory.getSelectedItem().toString();

        if (!phone.matches("\\d{10,13}")) {
            JOptionPane.showMessageDialog(this, "Nomor telepon harus angka 10-13 digit!");
            return;
        }

        dao.addContact(new Contact(name, phone, category));
        loadContacts();
        JOptionPane.showMessageDialog(this, "Kontak ditambahkan!");
    }

    private void editContact() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        String name = txtName.getText();
        String phone = txtPhone.getText();
        String category = cbCategory.getSelectedItem().toString();

        dao.updateContact(new Contact(id, name, phone, category));
        loadContacts();
        JOptionPane.showMessageDialog(this, "Kontak diperbarui!");
    }

    private void deleteContact() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) model.getValueAt(row, 0);
        dao.deleteContact(id);
        loadContacts();
        JOptionPane.showMessageDialog(this, "Kontak dihapus!");
    }

    private void searchContact() {
        String keyword = txtSearch.getText();
        model.setRowCount(0);
        List<Contact> list = dao.searchContacts(keyword);
        for (Contact c : list) {
            model.addRow(new Object[]{c.getId(), c.getName(), c.getPhone(), c.getCategory()});
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ContactForm().setVisible(true));
    }
}
